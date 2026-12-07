package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.component.UnitInstanceMutView;
import com.populaire.projetguerrefroide.component.CountryMilitaryView;
import com.populaire.projetguerrefroide.component.CountryMilitary;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryExhaustion;
import com.populaire.projetguerrefroide.component.CountryExhaustionView;
import com.populaire.projetguerrefroide.component.CountryModifierEffects;
import com.populaire.projetguerrefroide.component.CountryModifierEffectsView;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.CountryWarSupport;
import com.populaire.projetguerrefroide.component.CountryWarSupportView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.PeaceOffer;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Truce;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerView;
import com.populaire.projetguerrefroide.component.WarMutView;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldData;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.command.AnswerAllyCallCommand;
import com.populaire.projetguerrefroide.protocol.command.AnswerPeaceCommand;
import com.populaire.projetguerrefroide.protocol.command.DeclareWarCommand;
import com.populaire.projetguerrefroide.protocol.command.OfferPeaceCommand;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import com.populaire.projetguerrefroide.protocol.request.Request;
import com.populaire.projetguerrefroide.protocol.request.RequestBoard;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.CountryModifiers;
import com.populaire.projetguerrefroide.simulation.catalog.CatalogBuilder;
import com.populaire.projetguerrefroide.simulation.command.CommandService;
import com.populaire.projetguerrefroide.simulation.request.RequestService;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.event.EventRegistry;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.function.Consumer;

import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_CALENDAR_MONTH;
import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_YEAR;
import static com.populaire.projetguerrefroide.simulation.Constants.EXPERIENCE_PEACE_DECAY;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_HOME_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_SPEED;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_WAR_SUPPORT;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_CAPITAL_LOSS;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_EXHAUSTION;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_WEEKLY_LOSS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WarTest {
    private World ecsWorld;
    private EcsConstants ecsConstants;
    private SimulationContext simulationContext;
    private EconomyPipelines economyPipelines;
    private SimulationState state;
    private CommandService commands;
    private WorldData worldData;

    private void load() {
        TestGdxFiles.install();
        this.ecsWorld = new World();
        ComponentRegistry.register(this.ecsWorld);
        this.simulationContext = new SimulationContext(this.ecsWorld);
        this.economyPipelines = new EconomyPipelines(this.simulationContext);
        this.ecsConstants = this.simulationContext.getEcsConstants();
        this.state = new SimulationState();
        this.commands = new CommandService(this.simulationContext, this.economyPipelines, this.state, new EventRing(16));
        this.worldData = new WorldLoader(new WorldDaoImpl()).createWorld(this.simulationContext);
        this.economyPipelines.initialize();
    }

    @AfterEach
    public void closeWorld() {
        this.ecsWorld.close();
    }

    private void play(long countryId) {
        this.ecsWorld.obtainEntity(countryId).add(this.ecsConstants.player());
        this.state.playerCountryId(countryId);
    }

    private int today() {
        return PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
    }

    private float warSupport(long countryId) {
        return this.ecsWorld.obtainEntityView(countryId).<CountryWarSupportView>getView(CountryWarSupport.class).value();
    }

    @Test
    public void theIliRebellionOf1946IsLoadedWithBothSides() {
        this.load();
        long sik = this.ecsWorld.lookup("SIK");
        long chi = this.ecsWorld.lookup("CHI");
        long cxb = this.ecsWorld.lookup("CXB");
        long csx = this.ecsWorld.lookup("CSX");
        long cyn = this.ecsWorld.lookup("CYN");
        long usa = this.ecsWorld.lookup("USA");
        long sov = this.ecsWorld.lookup("SOV");

        assertTrue(WarUtils.atWar(this.ecsWorld, this.ecsConstants, sik));
        assertTrue(WarUtils.atWar(this.ecsWorld, this.ecsConstants, sik, chi));
        assertTrue(WarUtils.atWar(this.ecsWorld, this.ecsConstants, cxb, sik));
        assertTrue(WarUtils.atWar(this.ecsWorld, this.ecsConstants, sik, csx));
        assertTrue(WarUtils.atWar(this.ecsWorld, this.ecsConstants, cyn, sik));
        assertFalse(WarUtils.atWar(this.ecsWorld, this.ecsConstants, usa, sov));

        long warId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, sik, chi);
        assertTrue(warId != 0);
        assertEquals(WarUtils.ATTACKER, WarUtils.side(this.ecsWorld, this.ecsConstants, sik, warId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, chi, warId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, cxb, warId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, csx, warId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, cyn, warId));

        WarView war = this.ecsWorld.obtainEntityView(warId).getView(War.class);
        assertEquals(0f, war.score(), 0f);
        assertEquals(0, war.battles());
        assertEquals(WarGoal.STATUS_QUO, WarUtils.goal(war.goalType()));

        assertTrue(this.occupiedProvinces() > 90);
        assertEquals(0, this.pending("war"));
        assertEquals(0, this.pending("end_war"));
        assertEquals(0, this.pending("join_war"));
        assertTrue(this.pending("limited_war") > 0);
        assertEquals(0, this.pending("war_exhaustion"));
    }

    private int pending(String effect) {
        EventRegistry registry = this.simulationContext.getEventRegistry();
        return registry.pendingEffectNames().contains(effect) ? 1 : 0;
    }

    private int occupiedProvinces() {
        int[] occupied = new int[1];
        Query query = this.ecsWorld.query().with(Province.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                ProvinceView province = iter.field(Province.class, 0).getMutView(i);
                if (province.ownerId() != province.controllerId()) {
                    occupied[0]++;
                }
            }
        });
        query.destruct();
        return occupied[0];
    }

    @Test
    public void declaringWarChecksTheRulesAndCallsGuarantorsAlliesAndDependents() {
        this.load();
        long sov = this.ecsWorld.lookup("SOV");
        long pol = this.ecsWorld.lookup("POL");
        long tur = this.ecsWorld.lookup("TUR");
        long eng = this.ecsWorld.lookup("ENG");
        long fra = this.ecsWorld.lookup("FRA");
        long kwt = this.ecsWorld.lookup("KWT");
        long swe = this.ecsWorld.lookup("SWE");
        long fin = this.ecsWorld.lookup("FIN");
        long chi = this.ecsWorld.lookup("CHI");
        long chc = this.ecsWorld.lookup("CHC");
        long csx = this.ecsWorld.lookup("CSX");
        long sik = this.ecsWorld.lookup("SIK");

        assertFalse(this.commands.handle(new DeclareWarCommand(sov, WarGoal.PROTECTORATE, 0L)));
        this.play(swe);
        assertFalse(this.commands.handle(new DeclareWarCommand(fin, WarGoal.PROTECTORATE, 0L)));
        this.play(kwt);
        assertFalse(this.commands.handle(new DeclareWarCommand(tur, WarGoal.PROTECTORATE, 0L)));
        this.play(sov);
        assertFalse(this.commands.handle(new DeclareWarCommand(pol, WarGoal.PROTECTORATE, 0L)));
        this.play(chi);
        assertFalse(this.commands.handle(new DeclareWarCommand(sik, WarGoal.PROTECTORATE, 0L)));
        this.play(sov);
        assertFalse(this.commands.handle(new DeclareWarCommand(tur, WarGoal.LIBERATE, 0L)));

        DiplomacyUtils.guarantee(this.ecsWorld, this.ecsConstants, eng, tur);
        long mex = this.ecsWorld.lookup("MEX");
        DiplomacyUtils.ally(this.ecsWorld, this.ecsConstants, mex, tur);
        assertTrue(this.commands.handle(new DeclareWarCommand(tur, WarGoal.PROTECTORATE, 0L)));
        long warId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, sov, tur);
        assertTrue(warId != 0);
        assertEquals(WarUtils.ATTACKER, WarUtils.side(this.ecsWorld, this.ecsConstants, sov, warId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, eng, warId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, mex, warId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, tur, warId));

        this.play(chc);
        assertTrue(this.commands.handle(new DeclareWarCommand(chi, WarGoal.CEDE_CORES, 0L)));
        long chineseWarId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, chc, chi);
        assertTrue(chineseWarId != 0);
        assertEquals(WarUtils.ATTACKER, WarUtils.side(this.ecsWorld, this.ecsConstants, chc, chineseWarId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, csx, chineseWarId));
    }

    @Test
    public void peaceAppliesGoalsAndLeavesATruce() {
        this.load();
        long sov = this.ecsWorld.lookup("SOV");
        long tur = this.ecsWorld.lookup("TUR");
        long eng = this.ecsWorld.lookup("ENG");
        long kwt = this.ecsWorld.lookup("KWT");
        long mex = this.ecsWorld.lookup("MEX");
        long chc = this.ecsWorld.lookup("CHC");
        long chi = this.ecsWorld.lookup("CHI");

        this.play(chc);
        int claimed = this.countProvinces(chi, chc);
        assertTrue(claimed > 400);
        int ownedBefore = this.countProvinces(chc, chc);
        assertTrue(this.commands.handle(new DeclareWarCommand(chi, WarGoal.CEDE_CORES, 0L)));
        long warId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, chc, chi);
        assertTrue(warId != 0);
        assertFalse(this.commands.handle(new OfferPeaceCommand(warId, WarGoal.CEDE_CORES, 0L)));
        this.ecsWorld.obtainEntityView(warId).<WarMutView>getMutView(War.class).score(100f);
        this.occupyClaims(chi, chc);
        assertTrue(this.commands.handle(new OfferPeaceCommand(warId, WarGoal.CEDE_CORES, 0L)));
        this.economyPipelines.advanceDay();
        assertEquals(0L, WarUtils.warBetween(this.ecsWorld, this.ecsConstants, chc, chi));
        assertEquals(0, this.countProvinces(chi, chc));
        assertEquals(ownedBefore + claimed, this.countProvinces(chc, chc));
        assertTrue(WarUtils.truce(this.ecsWorld, chc, chi, this.today()));
        assertFalse(this.commands.handle(new DeclareWarCommand(chi, WarGoal.CEDE_CORES, 0L)));

        this.play(mex);
        assertTrue(this.commands.handle(new DeclareWarCommand(eng, WarGoal.LIBERATE, kwt)));
        long liberationWarId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, mex, eng);
        assertTrue(liberationWarId != 0);
        this.ecsWorld.obtainEntityView(liberationWarId).<WarMutView>getMutView(War.class).score(100f);
        assertTrue(this.commands.handle(new OfferPeaceCommand(liberationWarId, WarGoal.LIBERATE, kwt)));
        this.economyPipelines.advanceDay();
        assertEquals(0L, WarUtils.warBetween(this.ecsWorld, this.ecsConstants, mex, eng));
        assertEquals(0L, DiplomacyUtils.overlord(this.ecsWorld, this.ecsConstants, kwt));

        this.play(sov);
        assertTrue(this.commands.handle(new DeclareWarCommand(tur, WarGoal.PROTECTORATE, 0L)));
        long protectorateWarId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, sov, tur);
        assertTrue(protectorateWarId != 0);
        this.ecsWorld.obtainEntityView(protectorateWarId).<WarMutView>getMutView(War.class).score(100f);
        assertTrue(this.commands.handle(new OfferPeaceCommand(protectorateWarId, WarGoal.PROTECTORATE, 0L)));
        this.economyPipelines.advanceDay();
        assertTrue(this.ecsWorld.obtainEntityView(tur).has(this.ecsConstants.isPuppetOf(), sov));
        assertTrue(WarUtils.truce(this.ecsWorld, sov, tur, this.today()));
        assertFalse(this.commands.handle(new DeclareWarCommand(tur, WarGoal.PROTECTORATE, 0L)));

        long bra = this.ecsWorld.lookup("BRA");
        assertTrue(this.commands.handle(new DeclareWarCommand(bra, WarGoal.PROTECTORATE, 0L)));
        long whiteWarId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, sov, bra);
        assertTrue(this.commands.handle(new OfferPeaceCommand(whiteWarId, null, 0L)));
        this.economyPipelines.advanceDay();
        assertEquals(0L, WarUtils.warBetween(this.ecsWorld, this.ecsConstants, sov, bra));
        assertTrue(WarUtils.truce(this.ecsWorld, sov, bra, this.today()));
    }

    private int countProvinces(long ownerId, long coreId) {
        int[] count = new int[1];
        Query query = this.ecsWorld.query().with(Province.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                ProvinceView province = iter.field(Province.class, 0).getMutView(i);
                if (province.ownerId() == ownerId && WarUtils.hasCore(province, coreId)) {
                    count[0]++;
                }
            }
        });
        query.destruct();
        return count[0];
    }

    @Test
    public void aStalematedAiOffersWhitePeaceThatThePlayerCanAccept() {
        this.load();
        long chi = this.ecsWorld.lookup("CHI");
        long sik = this.ecsWorld.lookup("SIK");
        this.play(chi);

        long warId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, sik, chi);
        assertTrue(warId != 0);
        long offerId = 0;
        for (int day = 0; day < 30 && offerId == 0; day++) {
            this.economyPipelines.advanceDay();
            offerId = this.firstOffer();
        }
        assertTrue(offerId != 0);
        assertTrue(this.commands.handle(new AnswerPeaceCommand(offerId, true)));
        this.economyPipelines.advanceDay();
        assertEquals(0L, WarUtils.warBetween(this.ecsWorld, this.ecsConstants, sik, chi));
        assertTrue(WarUtils.truce(this.ecsWorld, sik, chi, this.today()));
    }

    private long firstOffer() {
        Query query = this.ecsWorld.query().with(PeaceOffer.class).build();
        long[] found = new long[1];
        query.iter((Iter iter) -> {
            if (found[0] == 0 && iter.count() > 0) {
                found[0] = iter.entity(0);
            }
        });
        query.destruct();
        return found[0];
    }

    @Test
    public void theIliRebellionEndsAsAStalemate() {
        this.load();
        this.play(this.ecsWorld.lookup("USA"));
        long sik = this.ecsWorld.lookup("SIK");
        long chi = this.ecsWorld.lookup("CHI");

        assertTrue(WarUtils.atWar(this.ecsWorld, this.ecsConstants, sik, chi));
        for (int day = 0; day < 30 && WarUtils.atWar(this.ecsWorld, this.ecsConstants, sik, chi); day++) {
            this.economyPipelines.advanceDay();
        }
        assertFalse(WarUtils.atWar(this.ecsWorld, this.ecsConstants, sik, chi));
        assertTrue(WarUtils.truce(this.ecsWorld, sik, chi, this.today()));
    }

    @Test
    public void warSupportFallsEachWeekWithDurationAndExhaustionAndOnceWhenTheCapitalFalls() {
        this.load();
        long mex = this.ecsWorld.lookup("MEX");
        long swe = this.ecsWorld.lookup("SWE");
        long warId = WarUtils.create(this.ecsWorld, mex, swe, this.today(), WarGoal.STATUS_QUO, 0L, "");
        WarUtils.join(this.ecsWorld, this.ecsConstants, warId, mex, WarUtils.ATTACKER);
        WarUtils.join(this.ecsWorld, this.ecsConstants, warId, swe, WarUtils.DEFENDER);
        while (this.today() % WAR_SUPPORT_DAYS != 0) {
            this.economyPipelines.advanceDay();
            assertEquals(MAX_WAR_SUPPORT, this.warSupport(swe));
        }
        this.economyPipelines.advanceDay();
        float exhaustion = this.ecsWorld.obtainEntityView(swe).<CountryExhaustionView>getView(CountryExhaustion.class).value();
        float expected = MAX_WAR_SUPPORT - WAR_SUPPORT_WEEKLY_LOSS - WAR_SUPPORT_PER_EXHAUSTION * exhaustion;
        assertEquals(expected, this.warSupport(swe), 1e-4f);

        long capitalId = this.ecsWorld.obtainEntityView(swe).<CountryView>getView(Country.class).capitalId();
        WarUtils.occupy(this.ecsWorld, this.ecsConstants, capitalId, mex);
        this.economyPipelines.advanceDay();
        assertEquals(expected - WAR_SUPPORT_CAPITAL_LOSS, this.warSupport(swe), 1e-4f);
        this.economyPipelines.advanceDay();
        assertEquals(expected - WAR_SUPPORT_CAPITAL_LOSS, this.warSupport(swe), 1e-4f);
    }

    @Test
    public void peaceFollowsDecisiveScoresAndFatigue() {
        this.load();
        long sov = this.ecsWorld.lookup("SOV");
        long tur = this.ecsWorld.lookup("TUR");
        int today = this.today();
        long warId = WarUtils.declare(this.ecsWorld, this.ecsConstants, sov, tur, WarGoal.PROTECTORATE, 0L, today);
        WarMutView war = this.ecsWorld.obtainEntityView(warId).getMutView(War.class);

        war.score(-10f);
        assertFalse(WarUtils.whitePeaceWanted(war, WarUtils.ATTACKER, today));
        assertFalse(WarUtils.whitePeaceWanted(war, WarUtils.DEFENDER, today));
        assertTrue(WarUtils.whitePeaceAccepted(war, WarUtils.DEFENDER, today));
        assertTrue(WarUtils.whitePeaceWanted(war, WarUtils.ATTACKER, today + 366));
        war.score(-50f);
        assertTrue(WarUtils.whitePeaceWanted(war, WarUtils.ATTACKER, today));
        war.score(60f);
        assertTrue(WarUtils.whitePeaceWanted(war, WarUtils.DEFENDER, today));
        assertFalse(WarUtils.whitePeaceAccepted(war, WarUtils.ATTACKER, today));
        assertFalse(WarUtils.goalCovered(war, today));
        assertTrue(WarUtils.goalCovered(war, today + 365 * 7));
        war.score(85f);
        assertTrue(WarUtils.goalCovered(war, today));
        war.score(2f);
        assertFalse(WarUtils.whitePeaceAccepted(war, WarUtils.ATTACKER, today + 365));
        assertTrue(WarUtils.whitePeaceAccepted(war, WarUtils.ATTACKER, today + 365 * 2));
    }

    @Test
    public void cedingOccupiedProvincesPublishesTheOwnershipChange() {
        this.load();
        long chc = this.ecsWorld.lookup("CHC");
        long chi = this.ecsWorld.lookup("CHI");
        this.play(chc);
        long warId = WarUtils.declare(this.ecsWorld, this.ecsConstants, chc, chi, WarGoal.CEDE_CORES, 0L, this.today());
        LongList claimed = this.occupyClaims(chi, chc);
        int before = this.ownershipChanges();
        WarUtils.sign(this.ecsWorld, warId, WarGoal.CEDE_CORES.ordinal(), 0L);
        this.economyPipelines.advanceDay();

        int dependents = 4;
        assertEquals(before + claimed.size() + dependents, this.ownershipChanges());
        assertEquals(0L, DiplomacyUtils.overlord(this.ecsWorld, this.ecsConstants, this.ecsWorld.lookup("CSX")));
        for (int i = 0; i < claimed.size(); i++) {
            EntityView province = this.ecsWorld.obtainEntityView(claimed.get(i));
            assertFalse(province.has(this.ecsConstants.occupiedByWar()));
            assertEquals(chc, province.<ProvinceView>getView(Province.class).controllerId());
        }
    }

    private LongList occupyClaims(long ownerId, long claimantId) {
        LongList claimed = new LongList();
        Query query = this.ecsWorld.query().with(Province.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                ProvinceView province = iter.field(Province.class, 0).getMutView(i);
                if (province.ownerId() == ownerId && WarUtils.hasCore(province, claimantId)) {
                    claimed.add(iter.entity(i));
                }
            }
        });
        query.destruct();
        for (int i = 0; i < claimed.size(); i++) {
            WarUtils.occupy(this.ecsWorld, this.ecsConstants, claimed.get(i), claimantId);
        }
        long awayId = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup("USA")).<CountryView>getView(Country.class).capitalId();
        Query formations = this.ecsWorld.query().with(Formation.class).build();
        formations.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                iter.field(Formation.class, 0).<FormationMutView>getMutView(i).provinceId(awayId);
            }
        });
        formations.destruct();
        return claimed;
    }

    private int ownershipChanges() {
        return this.ecsWorld.obtainEntityView(this.ecsConstants.warLedger()).<WarLedgerView>getView(WarLedger.class).ownershipChanges();
    }

    @Test
    public void alliesDoNotFightACountryTheyPrefer() {
        this.load();
        long chc = this.ecsWorld.lookup("CHC");
        long chi = this.ecsWorld.lookup("CHI");
        long sov = this.ecsWorld.lookup("SOV");
        long usa = this.ecsWorld.lookup("USA");
        int relation = DiplomacyUtils.relation(this.ecsWorld, sov, chi);
        long civilWarId = WarUtils.declare(this.ecsWorld, this.ecsConstants, chc, chi, WarGoal.CEDE_CORES, 0L, this.today());
        assertEquals(WarUtils.NO_SIDE, WarUtils.side(this.ecsWorld, this.ecsConstants, sov, civilWarId));
        assertEquals(relation - 40, DiplomacyUtils.relation(this.ecsWorld, sov, chi));
        assertTrue(DiplomacyUtils.allied(this.ecsWorld, this.ecsConstants, sov, chi));

        long warId = WarUtils.declare(this.ecsWorld, this.ecsConstants, usa, sov, WarGoal.PROTECTORATE, 0L, this.today());
        assertEquals(WarUtils.NO_SIDE, WarUtils.side(this.ecsWorld, this.ecsConstants, this.ecsWorld.lookup("ENG"), warId));
        assertEquals(WarUtils.NO_SIDE, WarUtils.side(this.ecsWorld, this.ecsConstants, this.ecsWorld.lookup("FRA"), warId));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, this.ecsWorld.lookup("POL"), warId));
    }

    @Test
    public void thePlayerAnswersTheCallOfAnAlly() {
        this.load();
        long sov = this.ecsWorld.lookup("SOV");
        this.play(sov);
        long warId = WarUtils.declare(this.ecsWorld, this.ecsConstants, this.ecsWorld.lookup("CHC"), this.ecsWorld.lookup("CHI"), WarGoal.CEDE_CORES, 0L, this.today());
        assertEquals(WarUtils.NO_SIDE, WarUtils.side(this.ecsWorld, this.ecsConstants, sov, warId));
        long callId = this.ecsWorld.obtainEntityView(this.ecsConstants.warLedger()).<WarLedgerView>getView(WarLedger.class).lastCallId();
        assertTrue(this.commands.handle(new AnswerAllyCallCommand(callId, true)));
        assertEquals(WarUtils.DEFENDER, WarUtils.side(this.ecsWorld, this.ecsConstants, sov, warId));
        assertFalse(this.commands.handle(new AnswerAllyCallCommand(callId, true)));
    }

    @Test
    public void exhaustionRisesInWarFadesInPeaceAndWeakensTheArmy() {
        this.load();
        long sov = this.ecsWorld.lookup("SOV");
        long swe = this.ecsWorld.lookup("SWE");
        long tur = this.ecsWorld.lookup("TUR");
        assertEquals(58f, this.exhaustion(sov), 0f);
        assertEquals(0f, this.exhaustion(swe), 0f);
        for (int day = 0; day < 30; day++) {
            this.economyPipelines.advanceDay();
        }
        float peace = this.exhaustion(sov);
        assertTrue(peace < 58f);
        WarUtils.declare(this.ecsWorld, this.ecsConstants, sov, tur, WarGoal.PROTECTORATE, 0L, this.today());
        for (int day = 0; day < 30; day++) {
            this.economyPipelines.advanceDay();
        }
        assertTrue(this.exhaustion(sov) > peace);
        assertTrue(this.exhaustion(tur) > 0f);
        assertEquals(1f, MilitaryUtils.morale(0f, 100f), 0f);
        assertEquals(0.7f, MilitaryUtils.morale(100f, 100f), 1e-6f);
        assertEquals(0.8f, MilitaryUtils.morale(0f, 0f), 1e-6f);
    }

    @Test
    public void experienceFadesInPeaceGrowsInCombatAndHelpsTheUnit() {
        this.load();
        long sov = this.ecsWorld.lookup("SOV");
        long chi = this.ecsWorld.lookup("CHI");
        long chc = this.ecsWorld.lookup("CHC");
        float sovStart = this.experience(sov);
        float chinaStart = Math.max(this.maxExperience(chi), this.maxExperience(chc));
        for (int day = 0; day < 365; day++) {
            this.economyPipelines.advanceDay();
        }
        assertEquals(0.9f, this.experience(sov) / sovStart, 0.02f);
        assertTrue(Math.max(this.maxExperience(chi), this.maxExperience(chc)) > chinaStart);
        assertEquals(1f, MilitaryUtils.experienceFactor(0f), 0f);
        assertEquals(1.5f, MilitaryUtils.experienceFactor(1f), 0f);
    }

    @Test
    public void aDamagedUnitAtHomeReinforcesAndItsRecruitsDiluteItsExperience() {
        this.load();
        long usa = this.ecsWorld.lookup("USA");
        long unitId = this.unitAtHome(usa);
        UnitInstanceMutView unit = this.ecsWorld.obtainEntityView(unitId).getMutView(UnitInstance.class);
        unit.strength(0.5f);
        unit.experience(0.4f);
        this.economyPipelines.advanceDay();
        CountryMilitaryView military = this.ecsWorld.obtainEntityView(usa).getView(CountryMilitary.class);
        float supply = Math.clamp(military.supplySatisfaction(), 0f, 1f);
        float expected = 0.5f + (float) (REINFORCE_SPEED * REINFORCE_HOME_FACTOR * supply / DAYS_PER_CALENDAR_MONTH);
        assertTrue(supply > 0f);
        assertTrue(MilitaryUtils.fillRatio(military) > expected);
        UnitInstanceView after = this.ecsWorld.obtainEntityView(unitId).getView(UnitInstance.class);
        assertEquals(expected, after.strength(), 1e-6f);
        assertEquals(0.2f * (1f - EXPERIENCE_PEACE_DECAY / DAYS_PER_YEAR), after.strength() * after.experience(), 1e-6f);
    }

    @Test
    public void theVictoryOf1945FadesAndTheNationalistArmyStaysDisorganised() {
        this.load();
        long usa = this.ecsWorld.lookup("USA");
        long pol = this.ecsWorld.lookup("POL");
        long chi = this.ecsWorld.lookup("CHI");
        long swe = this.ecsWorld.lookup("SWE");
        this.economyPipelines.advanceDay();
        assertEquals(0.05f, this.modifierEffects(usa).organisation(), 1e-3f);
        assertEquals(-0.5f, this.modifierEffects(usa).exhaustionMilitancy(), 1e-2f);
        assertEquals(0.025f, this.modifierEffects(pol).organisation(), 1e-3f);
        assertEquals(-0.1f, this.modifierEffects(chi).organisation(), 1e-3f);
        assertEquals(0f, this.modifierEffects(swe).organisation(), 0f);
        for (int day = 0; day < 365; day++) {
            this.economyPipelines.advanceDay();
        }
        assertEquals(0.0375f, this.modifierEffects(usa).organisation(), 1e-3f);
        assertEquals(-0.1125f, this.modifierEffects(chi).organisation(), 1e-3f);
    }

    private CountryModifierEffectsView modifierEffects(long countryId) {
        return this.ecsWorld.obtainEntityView(countryId).getView(CountryModifierEffects.class);
    }

    @Test
    public void countryModifiersRequestReturnsTheVictoryOf1945AtDayOne() {
        this.load();
        long usa = this.ecsWorld.lookup("USA");
        this.play(usa);
        this.state.markEconomyInitialized();
        this.economyPipelines.advanceDay();
        Catalog catalog = new CatalogBuilder(this.simulationContext).build(this.worldData);
        SimulationHeader header = new SimulationHeader(LocalDate.of(1946, 1, 1).toEpochDay());
        RequestService service = new RequestService(this.simulationContext, this.state, header, this.economyPipelines.getEventEngine());
        service.setCatalog(catalog);
        RequestBoard board = new RequestBoard(() -> {
        });
        Request<CountryModifiers> request = board.register(new Request<>(RequestKind.COUNTRY_MODIFIERS, new CountryModifiers(), new CountryModifiers()));
        assertTrue(board.submit(request));
        board.flush();
        assertEquals(1, service.serve(board, board.publishedBatch()));
        assertTrue(request.receive());

        CountryModifiers response = request.response();
        int row = -1;
        for (int i = 0; i < response.count(); i++) {
            if ("event_modifier_victory_1945".equals(catalog.modifiers().nameId(response.modifierIndex(i)))) {
                row = i;
                break;
            }
        }
        assertTrue(row >= 0);
        assertEquals(0.05f, response.organisation(row), 1e-3f);
    }

    @Test
    public void expiredTrucesAreRemoved() {
        this.load();
        long swe = this.ecsWorld.lookup("SWE");
        long tur = this.ecsWorld.lookup("TUR");
        this.ecsWorld.obtainEntity(swe).set(new Truce(this.today() + 2), tur);
        assertTrue(this.ecsWorld.obtainEntityView(swe).has(Truce.class, tur));
        for (int day = 0; day < 5; day++) {
            this.economyPipelines.advanceDay();
        }
        assertFalse(this.ecsWorld.obtainEntityView(swe).has(Truce.class, tur));
    }

    private float experience(long countryId) {
        float[] sum = new float[2];
        this.units(countryId, value -> {
            sum[0] += value;
            sum[1]++;
        });
        return sum[0] / sum[1];
    }

    private float maxExperience(long countryId) {
        float[] max = new float[1];
        this.units(countryId, value -> max[0] = Math.max(max[0], value));
        return max[0];
    }

    private long unitAtHome(long countryId) {
        long[] found = new long[1];
        Query query = this.ecsWorld.query().with(UnitInstance.class).without(AirWing.class).build();
        query.iter(iter -> {
            Field<UnitInstance> field = iter.field(UnitInstance.class, 0);
            for (int i = 0; i < iter.count() && found[0] == 0; i++) {
                FormationView formation = this.ecsWorld.obtainEntityView(field.<UnitInstanceMutView>getMutView(i).formationId()).getView(Formation.class);
                ProvinceView province = this.ecsWorld.obtainEntityView(formation.provinceId()).getView(Province.class);
                if (formation.countryId() == countryId && formation.forceTypeTagId() == this.ecsConstants.landForceTag() && province.ownerId() == countryId && province.controllerId() == countryId) {
                    found[0] = iter.entity(i);
                }
            }
        });
        query.destruct();
        return found[0];
    }

    private void units(long countryId, Consumer<Float> reader) {
        Query query = this.ecsWorld.query().with(UnitInstance.class).without(AirWing.class).build();
        query.iter(iter -> {
            Field<UnitInstance> field = iter.field(UnitInstance.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                UnitInstanceView unit = field.getMutView(i);
                long formationId = unit.formationId();
                float value = unit.experience();
                if (this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).countryId() == countryId) {
                    reader.accept(value);
                }
            }
        });
        query.destruct();
    }

    private float exhaustion(long countryId) {
        return this.ecsWorld.obtainEntityView(countryId).<CountryExhaustionView>getView(CountryExhaustion.class).value();
    }
}
