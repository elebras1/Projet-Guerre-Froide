package com.populaire.projetguerrefroide.system.event;

import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerView;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import java.util.Arrays;
import java.util.List;

import static com.populaire.projetguerrefroide.simulation.Constants.EVENT_DECISION_DAYS;

public final class EventEngine {
    public static final int DECISION_HIDDEN = 0;
    public static final int DECISION_VISIBLE = 1;
    public static final int DECISION_POSSIBLE = 2;
    private static final long FIRE_STREAM = 1;
    private static final long CHOICE_STREAM = 2;
    private final World world;
    private final EcsConstants ecsConstants;
    private final EventRegistry registry;
    private final EventContext context;
    private final FlecsSystem pendingSystem;
    private long[] pendingIds = new long[64];
    private long[] pendingCountries = new long[64];
    private long[] pendingEvents = new long[64];
    private long[] pendingFroms = new long[64];
    private int[] pendingDeadlines = new int[64];
    private int[] pendingDefaults = new int[64];
    private boolean[] pendingWaiting = new boolean[64];
    private boolean[] pendingResolved = new boolean[64];
    private int pendingCount;
    private int ownershipChanges;
    private int controlChanges;
    private double[] weights = new double[8];

    public EventEngine(World world, EcsConstants ecsConstants, EventRegistry registry) {
        this.world = world;
        this.ecsConstants = ecsConstants;
        this.registry = registry;
        this.context = new EventContext(world, ecsConstants, registry);
        this.pendingSystem = world.system()
            .kind(0)
            .with(PendingEvent.class)
            .iter(this::collect);
    }

    public EventRegistry registry() {
        return this.registry;
    }

    public void seed(long seed) {
        this.world.obtainEntityView(this.ecsConstants.eventSettings()).<EventSettingsMutView>getMutView(EventSettings.class).seed(seed);
    }

    private void refreshOwnership() {
        WarLedgerView ledger = this.world.obtainEntityView(this.ecsConstants.warLedger()).getView(WarLedger.class);
        int ownershipChanges = ledger.ownershipChanges();
        int controlChanges = ledger.controlChanges();
        if (ownershipChanges != this.ownershipChanges || (controlChanges != this.controlChanges && PoliticsUtils.isPoliticsDay(this.world, this.ecsConstants))) {
            this.ownershipChanges = ownershipChanges;
            this.controlChanges = controlChanges;
            this.registry.buildTables(this.world);
        }
    }

    public void runDay() {
        this.refreshOwnership();
        int preference = this.prepareDay();
        if (PoliticsUtils.isPoliticsDay(this.world, this.ecsConstants)) {
            this.sweepModifiers();
        }
        this.collectPending();
        for (int p = 0; p < this.pendingCount; p++) {
            if (this.pendingWaiting[p] && this.context.today < this.pendingDeadlines[p]) {
                continue;
            }
            this.world.obtainEntity(this.pendingIds[p]).destruct();
            EventDefinition event = this.registry.eventOf(this.pendingEvents[p]);
            if (!this.pendingWaiting[p]) {
                this.fire(this.pendingCountries[p], event, this.pendingFroms[p], preference);
            } else if (!this.pendingResolved[p]) {
                this.applyOption(this.pendingCountries[p], event, this.pendingFroms[p], this.pendingDefaults[p]);
            }
        }
        List<EventDefinition> roots = this.registry.rootEvents();
        List<DecisionDefinition> decisions = this.registry.decisions();
        for (int c = 0; c < this.registry.countryCount(); c++) {
            long countryId = this.registry.countryId(c);
            if (!this.registry.exists(countryId)) {
                continue;
            }
            boolean player = this.isPlayer(countryId);
            for (int e = 0; e < roots.size(); e++) {
                this.tryRoot(c, countryId, roots.get(e), player, preference);
            }
            if (player) {
                continue;
            }
            for (int d = 0; d < decisions.size(); d++) {
                this.tryDecision(c, countryId, decisions.get(d));
            }
        }
    }

    public boolean choose(long countryId, long pendingId, int option) {
        if (pendingId == 0 || !this.world.isAlive(pendingId) || !this.world.obtainEntityView(pendingId).has(PendingEvent.class)) {
            return false;
        }
        PendingEventView pending = this.world.obtainEntityView(pendingId).getView(PendingEvent.class);
        if (!pending.waiting() || pending.countryId() != countryId) {
            return false;
        }
        EventDefinition event = this.registry.eventOf(pending.eventId());
        if (option < 0 || option >= event.options().length) {
            return false;
        }
        long from = pending.fromCountryId();
        boolean resolved = pending.resolved();
        this.world.obtainEntity(pendingId).destruct();
        if (!resolved) {
            this.prepareDay();
            this.applyOption(countryId, event, from, option);
        }
        return true;
    }

    private void applyOption(long countryId, EventDefinition event, long from, int option) {
        this.context.begin(countryId, from, this.streamKey(event.id(), countryId, CHOICE_STREAM));
        event.options()[option].effects().apply(this.context);
        this.registry.recordFiring(this.context.today, countryId, event, option, event.options()[option].pendingEffects());
    }

    public int decisionState(long countryId, DecisionDefinition decision) {
        this.prepareDay();
        if (!this.registry.exists(countryId) || !decision.inWindow(this.context.today)) {
            return DECISION_HIDDEN;
        }
        this.context.begin(countryId, 0, this.streamKey(decision.randomKey(), countryId, 0));
        if (decision.potential().test(this.context) != Condition.TRUE) {
            return DECISION_HIDDEN;
        }
        return decision.allow().test(this.context) == Condition.TRUE ? DECISION_POSSIBLE : DECISION_VISIBLE;
    }

    public boolean takeDecision(long countryId, DecisionDefinition decision) {
        if (this.decisionState(countryId, decision) != DECISION_POSSIBLE) {
            return false;
        }
        decision.effect().apply(this.context);
        this.registry.recordDecision(this.context.today, countryId, decision);
        return true;
    }

    public int conditionValue(long countryId, Condition condition) {
        this.prepareDay();
        this.context.begin(countryId, 0, 0);
        return condition.test(this.context);
    }

    private int prepareDay() {
        EventSettingsView settings = this.world.obtainEntityView(this.ecsConstants.eventSettings()).getView(EventSettings.class);
        long seed = settings.seed();
        int preference = settings.preference();
        this.context.day(PoliticsUtils.today(this.world, this.ecsConstants), seed);
        return preference;
    }

    private void tryRoot(int countryIndex, long countryId, EventDefinition event, boolean player, int preference) {
        if ((event.subjectId() != 0 && event.subjectId() != countryId) || !event.inWindow(this.context.today) || (event.fireOnlyOnce() && this.world.obtainEntityView(event.entityId()).has(this.ecsConstants.eventFired()))) {
            return;
        }
        if (player && this.waiting(countryId, event.entityId())) {
            return;
        }
        this.context.begin(countryId, 0, EventRandom.key(event.id(), this.registry.countryKey(countryIndex)));
        if (event.trigger().test(this.context) != Condition.TRUE) {
            return;
        }
        if (event.meanTimeDays() > 0d) {
            double days = event.meanTimeDays() * event.meanTime().value(this.context);
            double chance = days <= 0d ? 1d : 1d - Math.pow(2d, -1d / days);
            if (this.context.draw() >= chance) {
                return;
            }
        }
        this.fire(countryId, event, 0, preference);
    }

    private void fire(long countryId, EventDefinition event, long from, int preference) {
        if (!this.registry.exists(countryId)) {
            return;
        }
        this.context.begin(countryId, from, this.streamKey(event.id(), countryId, FIRE_STREAM));
        if (event.fireOnlyOnce()) {
            this.world.obtainEntity(event.entityId()).add(this.ecsConstants.eventFired());
        }
        event.immediate().apply(this.context);
        if (this.isPlayer(countryId)) {
            int defaultOption = this.chooseOption(event, preference);
            boolean informational = event.options().length == 1;
            if (informational) {
                event.options()[0].effects().apply(this.context);
                this.registry.recordFiring(this.context.today, countryId, event, 0, event.options()[0].pendingEffects());
            }
            long pendingId = this.world.entity();
            this.world.obtainEntity(pendingId).set(new PendingEvent(countryId, event.entityId(), from, this.context.today,
                this.context.today + EVENT_DECISION_DAYS, defaultOption, true, informational));
            EventSettingsMutView settings = this.world.obtainEntityView(this.ecsConstants.eventSettings()).getMutView(EventSettings.class);
            settings.playerEventCount(settings.playerEventCount() + 1);
            settings.lastPlayerEventId(pendingId);
            return;
        }
        if (event.major()) {
            EventSettingsMutView settings = this.world.obtainEntityView(this.ecsConstants.eventSettings()).getMutView(EventSettings.class);
            settings.newsCount(settings.newsCount() + 1);
            settings.lastNewsEventId(event.entityId());
            settings.lastNewsCountryId(countryId);
        }
        int option = this.chooseOption(event, preference);
        EventOption chosen = event.options()[option];
        chosen.effects().apply(this.context);
        this.registry.recordFiring(this.context.today, countryId, event, option, chosen.pendingEffects());
    }

    private int chooseOption(EventDefinition event, int preference) {
        EventOption[] options = event.options();
        if (options.length == 1) {
            return 0;
        }
        EventPreference mode = EventPreference.of(preference);
        if (mode == EventPreference.HISTORICAL) {
            for (int o = 0; o < options.length; o++) {
                if (options[o].historical()) {
                    return o;
                }
            }
        }
        if (mode == EventPreference.FREE) {
            return (int) (this.context.draw() * options.length);
        }
        if (this.weights.length < options.length) {
            this.weights = new double[options.length];
        }
        double total = 0d;
        for (int o = 0; o < options.length; o++) {
            this.weights[o] = Math.max(0d, options[o].aiChance().value(this.context));
            total += this.weights[o];
        }
        if (total <= 0d) {
            return 0;
        }
        double draw = this.context.draw() * total;
        for (int o = 0; o < options.length; o++) {
            draw -= this.weights[o];
            if (draw < 0d) {
                return o;
            }
        }
        return options.length - 1;
    }

    private void tryDecision(int countryIndex, long countryId, DecisionDefinition decision) {
        if ((decision.subjectId() != 0 && decision.subjectId() != countryId) || decision.aiBehaviour() || !decision.inWindow(this.context.today)) {
            return;
        }
        this.context.begin(countryId, 0, EventRandom.key(decision.randomKey(), this.registry.countryKey(countryIndex)));
        if (decision.potential().test(this.context) != Condition.TRUE || decision.allow().test(this.context) != Condition.TRUE
            || decision.aiWillDo().value(this.context) <= 0d) {
            return;
        }
        decision.effect().apply(this.context);
        this.registry.recordDecision(this.context.today, countryId, decision);
    }

    private void sweepModifiers() {
        for (int c = 0; c < this.registry.countryCount(); c++) {
            long countryId = this.registry.countryId(c);
            for (int m = 0; m < this.registry.countryModifierIds().size(); m++) {
                long modifierId = this.registry.countryModifierIds().get(m);
                EntityView country = this.world.obtainEntityView(countryId);
                if (country.has(EventModifier.class, modifierId)
                    && country.<EventModifierView>getView(EventModifier.class, modifierId).endDay() <= this.context.today) {
                    this.world.obtainEntity(countryId).remove(EventModifier.class, modifierId);
                }
            }
        }
    }

    private void collectPending() {
        this.pendingCount = 0;
        this.pendingSystem.run();
    }

    private void collect(Iter iter) {
        Field<PendingEvent> pendingField = iter.field(PendingEvent.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            if (this.pendingCount == this.pendingIds.length) {
                int capacity = this.pendingCount * 2;
                this.pendingIds = Arrays.copyOf(this.pendingIds, capacity);
                this.pendingCountries = Arrays.copyOf(this.pendingCountries, capacity);
                this.pendingEvents = Arrays.copyOf(this.pendingEvents, capacity);
                this.pendingFroms = Arrays.copyOf(this.pendingFroms, capacity);
                this.pendingDeadlines = Arrays.copyOf(this.pendingDeadlines, capacity);
                this.pendingDefaults = Arrays.copyOf(this.pendingDefaults, capacity);
                this.pendingResolved = Arrays.copyOf(this.pendingResolved, capacity);
                this.pendingWaiting = Arrays.copyOf(this.pendingWaiting, capacity);
            }
            PendingEventView pending = pendingField.getMutView(i);
            this.pendingIds[this.pendingCount] = iter.entity(i);
            this.pendingCountries[this.pendingCount] = pending.countryId();
            this.pendingEvents[this.pendingCount] = pending.eventId();
            this.pendingFroms[this.pendingCount] = pending.fromCountryId();
            this.pendingDeadlines[this.pendingCount] = pending.deadlineDay();
            this.pendingDefaults[this.pendingCount] = pending.defaultOption();
            this.pendingResolved[this.pendingCount] = pending.resolved();
            this.pendingWaiting[this.pendingCount] = pending.waiting();
            this.pendingCount++;
        }
    }

    private boolean waiting(long countryId, long eventId) {
        for (int p = 0; p < this.pendingCount; p++) {
            if (this.pendingWaiting[p] && this.pendingCountries[p] == countryId && this.pendingEvents[p] == eventId) {
                return true;
            }
        }
        return false;
    }

    private boolean isPlayer(long countryId) {
        return this.world.obtainEntityView(countryId).has(this.ecsConstants.player());
    }

    private long streamKey(long key, long countryId, long stream) {
        return EventRandom.key(EventRandom.key(key, this.registry.countryKey(this.registry.countryIndex(countryId))), stream);
    }
}
