package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.component.EventSettings;
import com.populaire.projetguerrefroide.component.EventSettingsView;
import com.populaire.projetguerrefroide.component.PendingEvent;
import com.populaire.projetguerrefroide.component.PendingEventView;
import com.populaire.projetguerrefroide.protocol.command.SetEventPreferenceCommand;
import com.populaire.projetguerrefroide.protocol.command.TakeDecisionCommand;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import com.populaire.projetguerrefroide.simulation.command.CommandService;
import com.populaire.projetguerrefroide.system.event.DecisionDefinition;
import com.populaire.projetguerrefroide.system.event.EventDefinition;
import com.populaire.projetguerrefroide.system.event.EventEngine;
import com.populaire.projetguerrefroide.system.event.EventPreference;
import com.populaire.projetguerrefroide.system.event.EventRegistry;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EventsTest {

    @Test
    public void corpusLoadsWithItsHistoryAndEventsFire() {
        TestGdxFiles.install();
        World ecsWorld = new World();
        ComponentRegistry.register(ecsWorld);
        SimulationContext simulationContext = new SimulationContext(ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        economyPipelines.initialize();
        EcsConstants ecsConstants = simulationContext.getEcsConstants();
        EventRegistry registry = simulationContext.getEventRegistry();

        assertEquals(466, registry.events().size());
        assertEquals(86, registry.decisions().size());
        assertEquals(241, registry.rootEvents().size());
        long england = ecsWorld.lookup("ENG");
        assertTrue(ecsWorld.obtainEntityView(england).has(ecsConstants.countryFlag(), ecsWorld.lookup("country_flag_suez_canal_company")));

        for (int day = 0; day < 365; day++) {
            economyPipelines.advanceDay();
        }
        for (int entry = 0; entry < registry.logSize(); entry++) {
            EventDefinition event = registry.logEvent(entry);
            String name = event != null ? event.theme() + "/" + event.id() + " option " + registry.logOption(entry) : "décision " + registry.logDecision(entry).name();
            System.out.println(LocalDate.ofEpochDay(registry.logDay(entry)) + " " + ecsWorld.obtainEntity(registry.logCountry(entry)).name() + " " + name + " en attente " + registry.logPending(entry));
        }
        for (int p = 0; p < registry.pendingEffectNames().size(); p++) {
            System.out.println("effet en attente " + registry.pendingEffectNames().get(p) + " : " + registry.pendingEffectCount(p));
        }
        assertTrue(registry.logSize() > 0);
    }

    @Test
    public void playerEventsNeverBlockAndFallBackToTheDefaultOption() {
        TestGdxFiles.install();
        World ecsWorld = new World();
        ComponentRegistry.register(ecsWorld);
        SimulationContext simulationContext = new SimulationContext(ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        EcsConstants ecsConstants = simulationContext.getEcsConstants();
        long france = ecsWorld.lookup("FRA");
        ecsWorld.obtainEntity(france).add(ecsConstants.player());
        economyPipelines.initialize();
        EventEngine engine = economyPipelines.getEventEngine();
        EventRegistry registry = engine.registry();
        DecisionDefinition rebellion = registry.decisionOf(ecsWorld.lookup("decision_rebellion_indochina_FRA"));

        economyPipelines.advanceDay();
        assertEquals(EventEngine.DECISION_POSSIBLE, engine.decisionState(france, rebellion));
        assertEquals(0, registry.takenCount(rebellion.index()));
        long anticolonial = ecsWorld.lookup("country_flag_anticolonial_demonstrations");
        List<Long> notices = waitingEvents(ecsWorld, france, ecsWorld.lookup("event_194006"));
        for (int day = 0; day < 120 && notices.isEmpty(); day++) {
            economyPipelines.advanceDay();
            notices = waitingEvents(ecsWorld, france, ecsWorld.lookup("event_194006"));
        }
        assertEquals(1, notices.size());
        assertTrue(ecsWorld.obtainEntityView(france).has(ecsConstants.countryFlag(), anticolonial));
        assertTrue(engine.choose(france, notices.get(0), 0));
        assertFalse(ecsWorld.isAlive(notices.get(0)));

        assertTrue(engine.takeDecision(france, rebellion));
        economyPipelines.advanceDay();
        long war = ecsWorld.lookup("event_194000");
        List<Long> choices = waitingEvents(ecsWorld, france, war);
        assertEquals(1, choices.size());
        EventDefinition indochina = registry.eventOf(war);
        EventDefinition answer = registry.eventOf(ecsWorld.lookup("event_717000"));
        assertEquals(0, registry.firedCount(indochina.index()));
        for (int day = 0; day < 32; day++) {
            economyPipelines.advanceDay();
        }
        assertFalse(ecsWorld.isAlive(choices.get(0)));
        assertEquals(1, registry.firedCount(indochina.index()));
        assertEquals(1, registry.firedCount(answer.index()));
    }

    @Test
    public void commandsCarryThePreferenceAndTheDecisions() {
        TestGdxFiles.install();
        World ecsWorld = new World();
        ComponentRegistry.register(ecsWorld);
        SimulationContext simulationContext = new SimulationContext(ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        SimulationState state = new SimulationState();
        CommandService commands = new CommandService(simulationContext, economyPipelines, state, new EventRing(16));
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        EcsConstants ecsConstants = simulationContext.getEcsConstants();
        economyPipelines.initialize();

        EntityView settings = ecsWorld.obtainEntityView(ecsConstants.eventSettings());
        assertEquals(EventPreference.HISTORICAL.ordinal(), settings.<EventSettingsView>getView(EventSettings.class).preference());
        assertTrue(commands.handle(new SetEventPreferenceCommand(EventPreference.FREE.ordinal())));
        assertEquals(EventPreference.FREE.ordinal(), settings.<EventSettingsView>getView(EventSettings.class).preference());
        assertFalse(commands.handle(new SetEventPreferenceCommand(EventPreference.FREE.ordinal() + 1)));
        assertEquals(EventPreference.FREE.ordinal(), settings.<EventSettingsView>getView(EventSettings.class).preference());

        long france = ecsWorld.lookup("FRA");
        ecsWorld.obtainEntity(france).add(ecsConstants.player());
        state.playerCountryId(france);
        EventEngine engine = economyPipelines.getEventEngine();
        DecisionDefinition rebellion = engine.registry().decisionOf(ecsWorld.lookup("decision_rebellion_indochina_FRA"));
        assertEquals(EventEngine.DECISION_POSSIBLE, engine.decisionState(france, rebellion));
        assertTrue(commands.handle(new TakeDecisionCommand(rebellion.entityId())));
        assertEquals(1, engine.registry().takenCount(rebellion.index()));
        assertFalse(commands.handle(new TakeDecisionCommand(rebellion.entityId())));
        assertEquals(EventEngine.DECISION_HIDDEN, engine.decisionState(france, rebellion));
    }

    private static List<Long> waitingEvents(World ecsWorld, long countryId, long eventId) {
        List<Long> pendingIds = new ArrayList<>();
        Query query = ecsWorld.query().with(PendingEvent.class).build();
        query.each((long id) -> {
            PendingEventView pending = ecsWorld.obtainEntityView(id).getView(PendingEvent.class);
            if (pending.waiting() && pending.countryId() == countryId && pending.eventId() == eventId) {
                pendingIds.add(id);
            }
        });
        return pendingIds;
    }
}
