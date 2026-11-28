package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.component.CountryDiplomacy;
import com.populaire.projetguerrefroide.component.CountryDiplomacyMutView;
import com.populaire.projetguerrefroide.component.CountryDiplomacyView;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticActionCommand;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import com.populaire.projetguerrefroide.protocol.response.DiplomaticRefusal;
import com.populaire.projetguerrefroide.simulation.command.CommandService;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.event.EventRegistry;
import io.github.elebras1.flecs.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DiplomacyTest {

    @Test
    public void linksOf1946LoadWithMandatesAccessAndRecognition() {
        TestGdxFiles.install();
        World ecsWorld = new World();
        ComponentRegistry.register(ecsWorld);
        SimulationContext simulationContext = new SimulationContext(ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        economyPipelines.initialize();
        EcsConstants ecsConstants = simulationContext.getEcsConstants();
        long sov = ecsWorld.lookup("SOV");
        long usa = ecsWorld.lookup("USA");
        long eng = ecsWorld.lookup("ENG");
        long fra = ecsWorld.lookup("FRA");
        long chi = ecsWorld.lookup("CHI");

        assertTrue(DiplomacyUtils.allied(ecsWorld, ecsConstants, sov, ecsWorld.lookup("POL")));
        assertTrue(DiplomacyUtils.allied(ecsWorld, ecsConstants, ecsWorld.lookup("POL"), sov));
        assertTrue(DiplomacyUtils.allied(ecsWorld, ecsConstants, sov, chi));
        assertFalse(DiplomacyUtils.allied(ecsWorld, ecsConstants, usa, eng));
        assertFalse(DiplomacyUtils.guarantees(ecsWorld, ecsConstants, usa, fra));

        long pal = ecsWorld.lookup("PAL");
        assertTrue(ecsWorld.obtainEntityView(pal).has(ecsConstants.isMandateOf(), eng));
        assertFalse(ecsWorld.obtainEntityView(pal).has(ecsConstants.isColonyOf(), eng));
        assertEquals(eng, DiplomacyUtils.administrator(ecsWorld, ecsConstants, pal));
        assertEquals(eng, DiplomacyUtils.overlord(ecsWorld, ecsConstants, ecsWorld.lookup("KWT")));
        assertEquals(chi, DiplomacyUtils.overlord(ecsWorld, ecsConstants, ecsWorld.lookup("CSX")));
        assertTrue(DiplomacyUtils.sovereign(ecsWorld, ecsConstants, ecsWorld.lookup("SIK")));

        assertTrue(DiplomacyUtils.hasMilitaryAccess(ecsWorld, ecsConstants, sov, ecsWorld.lookup("POL")));
        assertTrue(DiplomacyUtils.hasMilitaryAccess(ecsWorld, ecsConstants, eng, ecsWorld.lookup("NIG")));
        assertFalse(DiplomacyUtils.hasMilitaryAccess(ecsWorld, ecsConstants, ecsWorld.lookup("POL"), sov));

        long chc = ecsWorld.lookup("CHC");
        long mon = ecsWorld.lookup("MON");
        assertFalse(DiplomacyUtils.recognises(ecsWorld, ecsConstants, usa, chc));
        assertFalse(DiplomacyUtils.recognises(ecsWorld, ecsConstants, sov, chc));
        assertTrue(DiplomacyUtils.recognises(ecsWorld, ecsConstants, sov, mon));
        assertFalse(DiplomacyUtils.recognises(ecsWorld, ecsConstants, usa, mon));
        assertTrue(DiplomacyUtils.recognises(ecsWorld, ecsConstants, chc, usa));

        assertEquals(-90, DiplomacyUtils.relation(ecsWorld, sov, usa));
        assertEquals(-90, DiplomacyUtils.relation(ecsWorld, usa, sov));
        assertEquals(60, DiplomacyUtils.relation(ecsWorld, eng, fra));
        assertEquals(-200, DiplomacyUtils.relation(ecsWorld, chi, chc));
        assertEquals(155, DiplomacyUtils.relation(ecsWorld, sov, ecsWorld.lookup("SIK")));
    }

    @Test
    public void influenceAccruesMonthlyAndPaysTheActions() {
        TestGdxFiles.install();
        World ecsWorld = new World();
        ComponentRegistry.register(ecsWorld);
        SimulationContext simulationContext = new SimulationContext(ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        SimulationState state = new SimulationState();
        EventRing events = new EventRing(16);
        CommandService commands = new CommandService(simulationContext, economyPipelines, state, events);
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        EcsConstants ecsConstants = simulationContext.getEcsConstants();
        economyPipelines.initialize();
        long eng = ecsWorld.lookup("ENG");
        long fra = ecsWorld.lookup("FRA");
        long sov = ecsWorld.lookup("SOV");
        long swe = ecsWorld.lookup("SWE");
        long chc = ecsWorld.lookup("CHC");
        long kwt = ecsWorld.lookup("KWT");
        state.playerCountryId(eng);

        assertFalse(commands.handle(new DiplomaticActionCommand(DiplomaticAction.IMPROVE_RELATION, fra)));
        for (int day = 0; day < 30; day++) {
            economyPipelines.advanceDay();
        }
        assertEquals(0.3f, influence(ecsWorld, eng), 1e-6f);
        assertEquals(0f, influence(ecsWorld, kwt), 1e-6f);

        ecsWorld.obtainEntityView(eng).<CountryDiplomacyMutView>getMutView(CountryDiplomacy.class).influence(9f);
        assertTrue(commands.handle(new DiplomaticActionCommand(DiplomaticAction.PROPOSE_ALLIANCE, fra)));
        assertTrue(DiplomacyUtils.allied(ecsWorld, ecsConstants, eng, fra));
        assertEquals(140, DiplomacyUtils.relation(ecsWorld, fra, eng));
        assertEquals(8f, influence(ecsWorld, eng), 1e-6f);
        assertTrue(events.poll());
        assertEquals(EventKind.DIPLOMACY_RESULT, events.kind());
        assertEquals(fra, events.first());
        assertEquals(1d, events.value());
        assertFalse(commands.handle(new DiplomaticActionCommand(DiplomaticAction.PROPOSE_ALLIANCE, fra)));

        assertTrue(DiplomacyUtils.allied(ecsWorld, ecsConstants, eng, sov));
        assertEquals(DiplomaticRefusal.ALREADY_DONE, DiplomacyUtils.refusal(ecsWorld, ecsConstants, eng, sov, DiplomaticAction.PROPOSE_ALLIANCE));
        long yug = ecsWorld.lookup("YUG");
        int englandYugoslavia = DiplomacyUtils.relation(ecsWorld, eng, yug);
        assertTrue(englandYugoslavia < 50);
        assertFalse(DiplomacyUtils.accepts(ecsWorld, yug, eng, DiplomaticAction.PROPOSE_ALLIANCE));
        assertTrue(commands.handle(new DiplomaticActionCommand(DiplomaticAction.PROPOSE_ALLIANCE, yug)));
        assertFalse(DiplomacyUtils.allied(ecsWorld, ecsConstants, eng, yug));
        assertEquals(englandYugoslavia - 50, DiplomacyUtils.relation(ecsWorld, eng, yug));
        assertTrue(events.poll());
        assertEquals(0d, events.value());

        assertFalse(DiplomacyUtils.accepts(ecsWorld, swe, eng, DiplomaticAction.PROPOSE_ALLIANCE));

        assertEquals(DiplomaticRefusal.ALREADY_DONE, DiplomacyUtils.refusal(ecsWorld, ecsConstants, eng, fra, DiplomaticAction.ASK_MILITARY_ACCESS));
        long nor = ecsWorld.lookup("NOR");
        assertFalse(DiplomacyUtils.hasMilitaryAccess(ecsWorld, ecsConstants, eng, nor));
        assertTrue(commands.handle(new DiplomaticActionCommand(DiplomaticAction.ASK_MILITARY_ACCESS, nor)));
        assertTrue(DiplomacyUtils.hasMilitaryAccess(ecsWorld, ecsConstants, eng, nor));
        assertTrue(ecsWorld.obtainEntityView(nor).has(ecsConstants.grantsMilitaryAccessTo(), eng));

        assertEquals(DiplomaticRefusal.NOT_RECOGNISED, DiplomacyUtils.refusal(ecsWorld, ecsConstants, eng, chc, DiplomaticAction.IMPROVE_RELATION));
        assertTrue(commands.handle(new DiplomaticActionCommand(DiplomaticAction.RECOGNISE, chc)));
        assertEquals(DiplomaticRefusal.NONE, DiplomacyUtils.refusal(ecsWorld, ecsConstants, eng, chc, DiplomaticAction.IMPROVE_RELATION));

        assertEquals(DiplomaticRefusal.SELF, DiplomacyUtils.refusal(ecsWorld, ecsConstants, eng, eng, DiplomaticAction.GUARANTEE));
        assertEquals(DiplomaticRefusal.TARGET_NOT_SOVEREIGN, DiplomacyUtils.refusal(ecsWorld, ecsConstants, eng, kwt, DiplomaticAction.GUARANTEE));
        state.playerCountryId(kwt);
        assertFalse(commands.handle(new DiplomaticActionCommand(DiplomaticAction.IMPROVE_RELATION, fra)));
        assertEquals(DiplomaticRefusal.NOT_SOVEREIGN, DiplomacyUtils.refusal(ecsWorld, ecsConstants, kwt, fra, DiplomaticAction.IMPROVE_RELATION));
        state.playerCountryId(swe);
        ecsWorld.obtainEntityView(swe).<CountryDiplomacyMutView>getMutView(CountryDiplomacy.class).influence(9f);
        assertEquals(DiplomaticRefusal.NEUTRALITY, DiplomacyUtils.refusal(ecsWorld, ecsConstants, swe, eng, DiplomaticAction.PROPOSE_ALLIANCE));
    }

    @Test
    public void diplomaticEventEffectsAreNoLongerPending() {
        TestGdxFiles.install();
        World ecsWorld = new World();
        ComponentRegistry.register(ecsWorld);
        SimulationContext simulationContext = new SimulationContext(ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        economyPipelines.initialize();
        EventRegistry registry = simulationContext.getEventRegistry();
        for (String name : new String[] {"create_alliance", "leave_alliance", "military_access", "guarantee", "non_aggression_pact"}) {
            assertFalse(registry.pendingEffectNames().contains(name), name);
        }
    }

    private static float influence(World ecsWorld, long countryId) {
        return ecsWorld.obtainEntityView(countryId).<CountryDiplomacyView>getView(CountryDiplomacy.class).influence();
    }
}
