package com.populaire.projetguerrefroide.loader;

import com.github.tommyettinger.ds.IntObjectMap;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.json.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.event.*;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.populaire.projetguerrefroide.simulation.Constants.EVENT_MONTH_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.PERMANENT_EVENT_MODIFIER;

public class EventLoader {
    private final World ecsWorld;
    private final EcsConstants ecsConstants;
    private final WorldLoadingContext context;
    private final EventRegistry registry;
    private EventCompiler compiler;

    public EventLoader(WorldLoadingContext context, EventRegistry registry) {
        this.ecsWorld = context.ecsWorld();
        this.ecsConstants = context.ecsConstants();
        this.context = context;
        this.registry = registry;
    }

    public void loadEvents(Map<String, EventFileJson> files, Set<String> organisations, Map<String, Reinforcement> reinforcements) {
        long settingsId = this.ecsWorld.entity(EcsConstants.EVENT_SETTINGS);
        this.ecsWorld.obtainEntity(settingsId).set(new EventSettings(0L, EventPreference.HISTORICAL.ordinal(), 0, 0L, 0, 0L, 0L));
        IntObjectMap<EventDefinition> eventsById = new IntObjectMap<>();
        List<EventJson> eventJsons = new ObjectList<>();
        List<DecisionJson> decisionJsons = new ObjectList<>();
        List<DecisionDefinition> decisions = new ObjectList<>();
        for (Map.Entry<String, EventFileJson> file : files.entrySet()) {
            String theme = file.getKey();
            List<Integer> ids = file.getValue().events().keySet().stream().map(Integer::valueOf).sorted().toList();
            for (int id : ids) {
                EventJson json = file.getValue().events().get(String.valueOf(id));
                if (eventsById.containsKey(id)) {
                    throw new IllegalArgumentException("Événement " + id + " défini deux fois");
                }
                long entityId = this.ecsWorld.entity("event_" + id);
                this.ecsWorld.obtainEntity(entityId).set(new EventType(this.registry.events().size()));
                double meanTimeDays = 0d;
                if (json.meanTimeToHappen() != null) {
                    EventMeanTimeJson meanTime = json.meanTimeToHappen();
                    meanTimeDays = meanTime.days() != null ? meanTime.days() : meanTime.months() * (double) EVENT_MONTH_DAYS;
                }
                EventDefinition event = new EventDefinition(this.registry.events().size(), id, entityId, theme, json.title(), json.desc(), json.picture(),
                    json.triggeredOnly(), json.major(), json.fireOnlyOnce(), this.earliest(json.window()), this.latest(json.window()), meanTimeDays);
                this.registry.addEvent(event);
                eventsById.put(id, event);
                eventJsons.add(json);
            }
            for (Map.Entry<String, DecisionJson> decisionEntry : file.getValue().decisions().entrySet()) {
                DecisionJson json = decisionEntry.getValue();
                long entityId = this.ecsWorld.entity("decision_" + decisionEntry.getKey());
                this.ecsWorld.obtainEntity(entityId).set(new DecisionType(this.registry.decisions().size()));
                DecisionDefinition decision = new DecisionDefinition(this.registry.decisions().size(), decisionEntry.getKey(), entityId, theme,
                    json.category(), json.picture(), this.earliest(json.window()), this.latest(json.window()), this.requiresAi(json.potential()));
                this.registry.addDecision(decision);
                decisions.add(decision);
                decisionJsons.add(json);
            }
        }
        this.compiler = new EventCompiler(this.ecsWorld, this.ecsConstants, this.registry, eventsById, organisations, reinforcements);
        for (int e = 0; e < eventJsons.size(); e++) {
            this.define(this.registry.events().get(e), eventJsons.get(e));
        }
        for (int d = 0; d < decisionJsons.size(); d++) {
            this.define(decisions.get(d), decisionJsons.get(d));
        }
    }

    public void loadModifiers(Map<String, Map<String, Double>> modifiers) {
        for (Map.Entry<String, Map<String, Double>> entry : modifiers.entrySet()) {
            Map<String, Double> effects = entry.getValue();
            this.ecsWorld.obtainEntity(this.compiler.countryModifier(entry.getKey())).set(new EventModifierType(
                effects.getOrDefault("organisation", 0d).floatValue(),
                effects.getOrDefault("exhaustion_militancy", 0d).floatValue(),
                effects.getOrDefault("fade_days", 0d).intValue()));
        }
    }

    public void loadHistory(Map<String, CountryHistoryJson> countriesHistory) {
        for (Map.Entry<String, CountryHistoryJson> entry : countriesHistory.entrySet()) {
            CountryHistoryJson history = entry.getValue();
            EntityView country = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(entry.getKey()));
            for (Object flag : this.items(history.countryFlags())) {
                country.add(this.ecsConstants.countryFlag(), this.compiler.countryFlag((String) flag));
            }
            for (Object item : this.items(history.countryModifiers())) {
                Map<?, ?> modifier = (Map<?, ?>) item;
                int duration = ((Number) modifier.get("duration")).intValue();
                int endDay = duration == PERMANENT_EVENT_MODIFIER ? Integer.MAX_VALUE : this.startDay() + duration;
                country.set(new EventModifier(endDay), this.compiler.countryModifier((String) modifier.get("name")));
            }
        }
    }

    private void define(EventDefinition event, EventJson json) {
        this.compiler.where(event.theme() + "/" + event.id());
        Condition trigger = this.compiler.condition(json.trigger(), EventCompiler.Scope.COUNTRY);
        Weight meanTime = json.meanTimeToHappen() != null ? this.compiler.weight(1d, json.meanTimeToHappen().modifiers()) : Weight.ONE;
        Effect immediate = this.compiler.effects(json.immediate(), EventCompiler.Scope.COUNTRY);
        EventOption[] options = new EventOption[json.options().size()];
        for (int o = 0; o < options.length; o++) {
            EventOptionJson option = json.options().get(o);
            this.compiler.resetPendingEffects();
            Effect effects = this.compiler.effects(option.effects(), EventCompiler.Scope.COUNTRY);
            options[o] = new EventOption(option.name(), option.historical(), effects, this.compiler.weight(option.aiChance()), this.compiler.pendingEffects());
        }
        event.define(trigger, meanTime, immediate, options);
    }

    private void define(DecisionDefinition decision, DecisionJson json) {
        this.compiler.where(decision.theme() + "/" + decision.name());
        Condition potential = this.compiler.condition(json.potential(), EventCompiler.Scope.COUNTRY);
        Condition allow = this.compiler.condition(json.allow(), EventCompiler.Scope.COUNTRY);
        this.compiler.resetPendingEffects();
        Effect effect = this.compiler.effects(json.effect(), EventCompiler.Scope.COUNTRY);
        decision.define(potential, allow, effect, this.compiler.weight(json.aiWillDo()), this.compiler.pendingEffects());
    }

    private boolean requiresAi(Object condition) {
        if (condition instanceof Map<?, ?> map) {
            if (Boolean.TRUE.equals(map.get("ai"))) {
                return true;
            }
            Object all = map.get("all");
            return all != null && this.requiresAi(all);
        }
        if (condition instanceof List<?> list) {
            for (Object item : list) {
                if (this.requiresAi(item)) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<?> items(Object value) {
        if (value == null) {
            return List.of();
        }
        return value instanceof List<?> list ? list : List.of(value);
    }

    private int earliest(EventWindowJson window) {
        return window == null || window.earliest() == null ? Integer.MIN_VALUE : this.day(window.earliest());
    }

    private int latest(EventWindowJson window) {
        return window == null || window.latest() == null ? Integer.MAX_VALUE : this.day(window.latest());
    }

    private int day(String date) {
        return (int) LocalDate.parse(date, this.context.dateFormatter()).toEpochDay();
    }

    private int startDay() {
        return this.ecsWorld.obtainEntityView(this.ecsWorld.lookup("economy_calendar"))
            .<EconomyCalendarView>getView(EconomyCalendar.class).startEpochDay();
    }
}
