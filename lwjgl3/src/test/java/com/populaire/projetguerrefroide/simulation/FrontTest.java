package com.populaire.projetguerrefroide.simulation;

import io.github.elebras1.flecs.EntityView;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationAssignmentView;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import com.populaire.projetguerrefroide.component.FrontView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceCapture;
import com.populaire.projetguerrefroide.component.ProvinceCaptureMutView;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.ProvinceMutView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.RegionGuerrilla;
import com.populaire.projetguerrefroide.component.RegionGuerrillaView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesView;
import com.populaire.projetguerrefroide.component.Truce;
import com.populaire.projetguerrefroide.component.TruceMutView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarMutView;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.protocol.command.AssignFormationsCommand;
import com.populaire.projetguerrefroide.protocol.command.DeclareWarCommand;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import com.populaire.projetguerrefroide.simulation.command.CommandService;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.LongSet;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static com.populaire.projetguerrefroide.simulation.Constants.ADVANCE_PROGRESS_PER_DAY;
import static com.populaire.projetguerrefroide.simulation.Constants.BASE_COMBAT_WIDTH;
import static com.populaire.projetguerrefroide.simulation.Constants.CAPTURE_SHARE;
import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FrontTest {
    private World ecsWorld;
    private EcsConstants ecsConstants;
    private EconomyPipelines economyPipelines;
    private SimulationState state;
    private CommandService commands;

    private void load() {
        TestGdxFiles.install();
        this.ecsWorld = new World();
        ComponentRegistry.register(this.ecsWorld);
        SimulationContext simulationContext = new SimulationContext(this.ecsWorld);
        this.economyPipelines = new EconomyPipelines(simulationContext);
        this.ecsConstants = simulationContext.getEcsConstants();
        this.state = new SimulationState();
        this.commands = new CommandService(simulationContext, this.economyPipelines, this.state, new EventRing(16));
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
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

    private long iliWar() {
        return WarUtils.warBetween(this.ecsWorld, this.ecsConstants, this.ecsWorld.lookup("SIK"), this.ecsWorld.lookup("CHI"));
    }

    private long freshIliWar() {
        this.economyPipelines.advanceDay();
        long warId = this.iliWar();
        this.ecsWorld.obtainEntityView(warId).<WarMutView>getMutView(War.class).startDay(this.today());
        return warId;
    }

    private long front(long warId, int index) {
        return this.ecsWorld.obtainEntityView(warId).target(this.ecsConstants.warFront(), index);
    }

    private int provincesOn(long frontId, long controllerId) {
        int[] count = new int[1];
        Query query = this.ecsWorld.query().with(Province.class).with(this.ecsConstants.onFront(), frontId).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                if (controllerId == 0 || iter.field(Province.class, 0).<ProvinceMutView>getMutView(i).controllerId() == controllerId) {
                    count[0]++;
                }
            }
        });
        query.destruct();
        return count[0];
    }

    private long firstOn(long frontId, long controllerId) {
        long[] found = new long[1];
        Query query = this.ecsWorld.query().with(Province.class).with(this.ecsConstants.onFront(), frontId).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count() && found[0] == 0; i++) {
                if (iter.field(Province.class, 0).<ProvinceMutView>getMutView(i).controllerId() == controllerId) {
                    found[0] = iter.entity(i);
                }
            }
        });
        query.destruct();
        return found[0];
    }

    @Test
    public void theIliRebellionHasOneLineWithBothSides() {
        this.load();
        this.economyPipelines.advanceDay();
        long warId = this.iliWar();
        long frontId = this.front(warId, 0);
        assertNotEquals(0L, frontId);
        assertEquals(0L, this.front(warId, 1));
        FrontView front = this.ecsWorld.obtainEntityView(frontId).getView(Front.class);
        assertEquals(warId, front.warId());
        assertEquals(13, front.attackerProvinces());
        assertEquals(13, front.defenderProvinces());
        assertEquals(26, this.provincesOn(frontId, 0L));
        assertEquals(13, this.provincesOn(frontId, this.ecsWorld.lookup("SIK")));
    }

    @Test
    public void aLineKeepsItsEntityWhenControlChanges() {
        this.load();
        long warId = this.freshIliWar();
        long sik = this.ecsWorld.lookup("SIK");
        long chi = this.ecsWorld.lookup("CHI");
        long frontId = this.front(warId, 0);
        long provinceId = this.firstOn(frontId, chi);
        WarUtils.occupy(this.ecsWorld, this.ecsConstants, provinceId, sik);
        this.economyPipelines.advanceDay();
        assertEquals(frontId, this.front(warId, 0));
        assertEquals(sik, this.ecsWorld.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).controllerId());
        FrontView front = this.ecsWorld.obtainEntityView(frontId).getView(Front.class);
        assertEquals(this.provincesOn(frontId, sik), front.attackerProvinces());
        assertEquals(this.provincesOn(frontId, chi), front.defenderProvinces());
    }

    @Test
    public void aGarrisonOrderTravelsOnceAndCannotReachAClosedCountry() {
        this.load();
        long fra = this.ecsWorld.lookup("FRA");
        this.play(fra);
        long formationId = this.landFormation(fra);
        long fromId = this.ecsWorld.obtainEntityView(fra).<CountryView>getView(Country.class).capitalId();
        this.ecsWorld.obtainEntityView(formationId).<FormationMutView>getMutView(Formation.class).provinceId(fromId);
        long destinationId = this.provinceInOtherRegion(fra, fromId);
        long regionId = this.ecsWorld.obtainEntityView(destinationId).<ProvinceView>getView(Province.class).regionId();

        assertTrue(this.commands.handle(new AssignFormationsCommand(new long[]{formationId}, destinationId, false)));
        this.economyPipelines.advanceDay();
        FormationAssignmentView assignment = this.ecsWorld.obtainEntityView(formationId).getView(FormationAssignment.class);
        assertEquals(regionId, assignment.targetId());
        int arrivalDay = assignment.arrivalDay();
        assertTrue(arrivalDay > this.today() && arrivalDay < WarUtils.UNREACHABLE);
        long reachedId = assignment.destinationId();
        assertEquals(regionId, this.ecsWorld.obtainEntityView(reachedId).<ProvinceView>getView(Province.class).regionId());
        while (this.today() < arrivalDay - 1) {
            this.economyPipelines.advanceDay();
            assertEquals(fromId, this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).provinceId());
        }
        this.economyPipelines.advanceDay();
        this.economyPipelines.advanceDay();
        assertEquals(reachedId, this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).provinceId());

        long sovietProvinceId = this.provinceOwnedBy(this.ecsWorld.lookup("SOV"));
        assertTrue(this.commands.handle(new AssignFormationsCommand(new long[]{formationId}, sovietProvinceId, false)));
        this.economyPipelines.advanceDay();
        assertFalse(this.ecsWorld.obtainEntityView(formationId).has(FormationAssignment.class));
        assertEquals(reachedId, this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).provinceId());
    }

    @Test
    public void theGaugeFillsWithTheShareOfAdvancingStrength() {
        this.load();
        long warId = this.freshIliWar();
        long sik = this.ecsWorld.lookup("SIK");
        long frontId = this.front(warId, 0);
        while (Math.floorMod(this.today(), MILITARY_AI_DAYS) != 3) {
            this.economyPipelines.advanceDay();
        }
        long provinceId = this.firstOn(frontId, sik);
        assertTrue(this.assignAll(sik, frontId, provinceId) > 0);
        float before = this.ecsWorld.obtainEntityView(frontId).<FrontView>getView(Front.class).attackerProgress();
        this.economyPipelines.advanceDay();
        FrontView front = this.ecsWorld.obtainEntityView(frontId).getView(Front.class);
        float advancing = front.attackerAdvancing();
        assertTrue(advancing > 0f);
        assertEquals(before + ADVANCE_PROGRESS_PER_DAY * advancing / (advancing + front.defenderStrength()), front.attackerProgress(), 1e-6f);
        this.ecsWorld.obtainEntityView(frontId).<FrontMutView>getMutView(Front.class).attackerProgress(0.999f);
        this.economyPipelines.advanceDay();
        int battles = this.ecsWorld.obtainEntityView(warId).<WarView>getView(War.class).battles();
        assertTrue(this.battlesOn(frontId) + battles > 0);
    }

    @Test
    public void aFormationOnFormerEnemySoilAtPeaceIsExpelledToTheNearestProvinceOfItsSide() {
        this.load();
        long fra = this.ecsWorld.lookup("FRA");
        long sov = this.ecsWorld.lookup("SOV");
        long formationId = this.landFormation(fra);
        long sovietProvinceId = this.provinceOwnedBy(sov);
        this.ecsWorld.obtainEntityView(formationId).<FormationMutView>getMutView(Formation.class).provinceId(sovietProvinceId);
        this.ecsWorld.obtainEntityView(fra).<TruceMutView>ensure(Truce.class, sov).endDay(this.today() + 365);
        this.ecsWorld.obtainEntityView(sov).<TruceMutView>ensure(Truce.class, fra).endDay(this.today() + 365);
        this.economyPipelines.advanceDay();
        long provinceId = this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).provinceId();
        assertNotEquals(sovietProvinceId, provinceId);
        ProvinceView province = this.ecsWorld.obtainEntityView(provinceId).getView(Province.class);
        assertTrue((WarUtils.access(this.ecsWorld, this.ecsConstants, fra, province.controllerId(), province.ownerId()) & WarUtils.SAFE) != 0);
        assertFalse(this.ecsWorld.obtainEntityView(formationId).has(FormationAssignment.class));
    }

    @Test
    public void aFullGaugeOpensOneBattlePerFullCombatWidthUpToTheEnemyProvinces() {
        this.load();
        long warId = this.freshIliWar();
        long chi = this.ecsWorld.lookup("CHI");
        long frontId = this.front(warId, 0);
        while (Math.floorMod(this.today(), MILITARY_AI_DAYS) != 3) {
            this.economyPipelines.advanceDay();
        }
        assertTrue(this.assignAll(chi, frontId, this.firstOn(frontId, chi)) > 0);
        this.economyPipelines.advanceDay();
        FrontMutView front = this.ecsWorld.obtainEntityView(frontId).getMutView(Front.class);
        int units = front.defenderAdvancingUnits();
        int enemyProvinces = front.attackerProvinces();
        assertTrue(units / BASE_COMBAT_WIDTH > 1);
        front.attackerProgress(0f);
        front.defenderProgress(0.999f);
        int before = this.ecsWorld.obtainEntityView(warId).<WarView>getView(War.class).battles();
        this.economyPipelines.advanceDay();
        int ended = this.ecsWorld.obtainEntityView(warId).<WarView>getView(War.class).battles() - before;
        assertEquals(Math.min(units / BASE_COMBAT_WIDTH, enemyProvinces), this.battlesOn(frontId) + ended);
    }

    @Test
    public void aVictoryTakesAShareOfTheRegionFromTheBattleProvince() {
        this.load();
        long warId = this.freshIliWar();
        long sik = this.ecsWorld.lookup("SIK");
        long chi = this.ecsWorld.lookup("CHI");
        long frontId = this.front(warId, 0);
        long provinceId = this.firstOn(frontId, chi);
        long regionId = this.ecsWorld.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).regionId();
        int regionProvinces = this.regionProvinces(regionId, 0L);
        int before = this.regionProvinces(regionId, sik);
        ProvinceCaptureMutView capture = this.ecsWorld.obtainEntityView(provinceId).ensure(ProvinceCapture.class);
        capture.warId(warId);
        capture.side(WarUtils.ATTACKER);
        capture.countryId(sik);
        capture.share(CAPTURE_SHARE);
        this.economyPipelines.advanceDay();
        assertEquals(sik, this.ecsWorld.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).controllerId());
        int taken = this.regionProvinces(regionId, sik) - before;
        assertTrue(taken >= 1 && taken <= (int) Math.ceil(CAPTURE_SHARE * regionProvinces));
        assertFalse(this.ecsWorld.obtainEntityView(provinceId).has(ProvinceCapture.class));
    }

    @Test
    public void theAiAssignsTheArmiesOfThePlayerToFronts() {
        this.load();
        long sov = this.ecsWorld.lookup("SOV");
        this.play(sov);
        assertTrue(this.commands.handle(new DeclareWarCommand(this.ecsWorld.lookup("TUR"), WarGoal.PROTECTORATE, 0L)));
        for (int day = 0; day < 9; day++) {
            this.economyPipelines.advanceDay();
        }
        int[] onFronts = new int[1];
        Query query = this.ecsWorld.query().with(Formation.class).with(FormationAssignment.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                FormationAssignmentView assignment = iter.field(FormationAssignment.class, 1).getMutView(i);
                if (iter.field(Formation.class, 0).<FormationMutView>getMutView(i).countryId() == sov && this.ecsWorld.obtainEntityView(assignment.targetId()).has(Front.class)) {
                    onFronts[0]++;
                }
            }
        });
        query.destruct();
        assertTrue(onFronts[0] > 0);
    }

    @Test
    public void aFormationOnACapturedProvinceFallsBackToItsSide() {
        this.load();
        long frontId = this.front(this.freshIliWar(), 0);
        long sik = this.ecsWorld.lookup("SIK");
        long chi = this.ecsWorld.lookup("CHI");
        long provinceId = this.firstOn(frontId, chi);
        long formationId = this.landFormation(chi);
        this.ecsWorld.obtainEntityView(formationId).<FormationMutView>getMutView(Formation.class).provinceId(provinceId);
        WarUtils.occupy(this.ecsWorld, this.ecsConstants, provinceId, sik);
        this.economyPipelines.advanceDay();
        long nowId = this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).provinceId();
        assertNotEquals(provinceId, nowId);
        assertEquals(chi, this.ecsWorld.obtainEntityView(nowId).<ProvinceView>getView(Province.class).controllerId());
        RoutesView routes = this.ecsWorld.obtainEntityView(provinceId).getView(Routes.class);
        boolean neighbour = false;
        for (int k = 0; k < routes.count(); k++) {
            neighbour |= routes.provinceIds(k) == nowId;
        }
        assertTrue(neighbour);
    }

    @Test
    public void aFormationCutOffFromItsSideRetreatsThroughTheEnemyToTheNearestFriendlyProvince() {
        this.load();
        long frontId = this.front(this.freshIliWar(), 0);
        long sik = this.ecsWorld.lookup("SIK");
        long chi = this.ecsWorld.lookup("CHI");
        long provinceId = this.firstOn(frontId, chi);
        long formationId = this.landFormation(chi);
        int units = this.ecsWorld.obtainEntityView(formationId).<FormationStrengthView>getView(FormationStrength.class).units();
        this.ecsWorld.obtainEntityView(formationId).<FormationMutView>getMutView(Formation.class).provinceId(provinceId);
        LongList neighbourIds = new LongList();
        RoutesView routes = this.ecsWorld.obtainEntityView(provinceId).getView(Routes.class);
        for (int k = 0; k < routes.count(); k++) {
            if (routes.throughIds(k) == 0) {
                neighbourIds.add(routes.provinceIds(k));
            }
        }
        WarUtils.occupy(this.ecsWorld, this.ecsConstants, provinceId, sik);
        for (int n = 0; n < neighbourIds.size(); n++) {
            WarUtils.occupy(this.ecsWorld, this.ecsConstants, neighbourIds.get(n), sik);
        }
        this.economyPipelines.advanceDay();
        EntityView formation = this.ecsWorld.obtainEntityView(formationId);
        long nowId = formation.<FormationView>getView(Formation.class).provinceId();
        assertFalse(formation.has(this.ecsConstants.formationRouted()));
        assertEquals(units, formation.<FormationStrengthView>getView(FormationStrength.class).units());
        assertEquals(chi, this.ecsWorld.obtainEntityView(nowId).<ProvinceView>getView(Province.class).controllerId());
        assertFalse(neighbourIds.contains(nowId));
        boolean secondRing = false;
        for (int n = 0; n < neighbourIds.size(); n++) {
            RoutesView neighbourRoutes = this.ecsWorld.obtainEntityView(neighbourIds.get(n)).getView(Routes.class);
            for (int k = 0; k < neighbourRoutes.count(); k++) {
                secondRing |= neighbourRoutes.throughIds(k) == 0 && neighbourRoutes.provinceIds(k) == nowId;
            }
        }
        assertTrue(secondRing);
    }

    @Test
    public void aGuerrillaRisesWhereItLandsThenTakesTheLeastPopulatedProvincesOfItsRegion() {
        this.load();
        long chc = this.ecsWorld.lookup("CHC");
        long chi = this.ecsWorld.lookup("CHI");
        long regionId = this.ecsWorld.lookup("China_Inner_Fujian");
        LongList regionProvinceIds = this.provincesOf(regionId);
        assertEquals(regionProvinceIds.size(), this.regionProvinces(regionId, chi));
        WarUtils.declare(this.ecsWorld, this.ecsConstants, chc, chi, WarGoal.CEDE_CORES, 0L, this.today());
        for (int p = 0; p < regionProvinceIds.size(); p++) {
            WarUtils.occupy(this.ecsWorld, this.ecsConstants, regionProvinceIds.get(p), chc);
        }
        while (Math.floorMod(this.today(), MILITARY_AI_DAYS) != 1) {
            this.economyPipelines.advanceDay();
        }
        long formationId = this.landFormation(chi);
        long startId = this.neighbourOutside(regionProvinceIds, regionId, chi);
        this.ecsWorld.obtainEntityView(formationId).<FormationMutView>getMutView(Formation.class).provinceId(startId);
        this.ecsWorld.obtainEntityView(formationId).set(new FormationOrder(regionId, WarUtils.ORDER_GUERRILLA));
        this.economyPipelines.advanceDay();
        FormationAssignmentView assignment = this.ecsWorld.obtainEntityView(formationId).getView(FormationAssignment.class);
        assertEquals(WarUtils.ORDER_GUERRILLA, assignment.order());
        int arrivalDay = assignment.arrivalDay();
        long landingId = assignment.destinationId();
        assertEquals(chc, this.ecsWorld.obtainEntityView(landingId).<ProvinceView>getView(Province.class).controllerId());
        while (this.today() <= arrivalDay) {
            this.economyPipelines.advanceDay();
        }
        assertEquals(landingId, this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).provinceId());
        assertEquals(chi, this.ecsWorld.obtainEntityView(landingId).<ProvinceView>getView(Province.class).controllerId());
        do {
            this.economyPipelines.advanceDay();
        } while (Math.floorMod(this.today(), MILITARY_AI_DAYS) != 1);

        RegionGuerrillaView region = this.ecsWorld.obtainEntityView(regionId).getView(RegionGuerrilla.class);
        int ideology = this.ecsConstants.ideologyIndex(this.ecsWorld.obtainEntityView(chi).<CountryView>getView(Country.class).ideologyId());
        float support = region.supporters(ideology) / region.population();
        float guerrillaStrength = region.guerrillaStrength();
        float occupierStrength = region.occupierStrength();
        assertEquals(chi, region.countryId());
        assertEquals(chc, region.occupierId());
        assertTrue(guerrillaStrength > 0f);
        int own = 0;
        int enemy = 0;
        long takenMaximum = 0L;
        long enemyMinimum = Long.MAX_VALUE;
        for (int p = 0; p < regionProvinceIds.size(); p++) {
            long provinceId = regionProvinceIds.get(p);
            ProvinceView province = this.ecsWorld.obtainEntityView(provinceId).getView(Province.class);
            long controllerId = province.controllerId();
            long population = (long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount();
            long guerrillaId = this.ecsWorld.obtainEntityView(provinceId).<ProvinceMilitaryView>getView(ProvinceMilitary.class).guerrillaId();
            if (controllerId == chi && guerrillaId == chi) {
                own++;
                if (provinceId != landingId) {
                    takenMaximum = Math.max(takenMaximum, population);
                }
            } else if (controllerId == chc) {
                enemy++;
                enemyMinimum = Math.min(enemyMinimum, population);
            }
        }
        int target = (int) Math.ceil(support * (own + enemy) * guerrillaStrength / (guerrillaStrength + occupierStrength));
        assertEquals(regionProvinceIds.size(), own + enemy);
        assertEquals(Math.max(1, target), own);
        assertTrue(own > 1);
        assertTrue(takenMaximum <= enemyMinimum);
    }

    private LongList provincesOf(long regionId) {
        LongList provinceIds = new LongList();
        Query query = this.ecsWorld.query().with(Province.class).with(Routes.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                if (iter.field(Province.class, 0).<ProvinceMutView>getMutView(i).regionId() == regionId) {
                    provinceIds.add(iter.entity(i));
                }
            }
        });
        query.destruct();
        return provinceIds;
    }

    private long neighbourOutside(LongList provinceIds, long regionId, long controllerId) {
        for (int p = 0; p < provinceIds.size(); p++) {
            RoutesView routes = this.ecsWorld.obtainEntityView(provinceIds.get(p)).getView(Routes.class);
            for (int k = 0; k < routes.count(); k++) {
                long neighbourId = routes.provinceIds(k);
                ProvinceView neighbour = this.ecsWorld.obtainEntityView(neighbourId).getView(Province.class);
                if (routes.throughIds(k) == 0 && neighbour.regionId() != regionId && neighbour.controllerId() == controllerId) {
                    return neighbourId;
                }
                routes = this.ecsWorld.obtainEntityView(provinceIds.get(p)).getView(Routes.class);
            }
        }
        return 0L;
    }

    private int assignAll(long countryId, long frontId, long provinceId) {
        int[] count = new int[1];
        int today = this.today();
        Query query = this.ecsWorld.query().with(Formation.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                FormationView formation = iter.field(Formation.class, 0).getMutView(i);
                if (formation.countryId() != countryId || formation.forceTypeTagId() != this.ecsConstants.landForceTag()) {
                    continue;
                }
                long formationId = iter.entity(i);
                this.ecsWorld.obtainEntityView(formationId).<FormationMutView>getMutView(Formation.class).provinceId(provinceId);
                FormationAssignmentMutView assignment = this.ecsWorld.obtainEntityView(formationId).ensure(FormationAssignment.class);
                assignment.targetId(frontId);
                assignment.order(WarUtils.ORDER_ADVANCE);
                assignment.arrivalDay(today);
                assignment.destinationId(provinceId);
                count[0]++;
            }
        });
        query.destruct();
        return count[0];
    }

    private int battlesOn(long frontId) {
        int[] count = new int[1];
        Query query = this.ecsWorld.query().with(Battle.class).with(this.ecsConstants.onFront(), frontId).build();
        query.iter(iter -> count[0] += iter.count());
        query.destruct();
        return count[0];
    }

    private int regionProvinces(long regionId, long controllerId) {
        int[] count = new int[1];
        Query query = this.ecsWorld.query().with(Province.class).with(Routes.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                ProvinceView province = iter.field(Province.class, 0).getMutView(i);
                if (province.regionId() == regionId && (controllerId == 0 || province.controllerId() == controllerId)) {
                    count[0]++;
                }
            }
        });
        query.destruct();
        return count[0];
    }

    private long landFormation(long countryId) {
        long[] found = new long[1];
        Query query = this.ecsWorld.query().with(Formation.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count() && found[0] == 0; i++) {
                FormationView formation = iter.field(Formation.class, 0).getMutView(i);
                if (formation.countryId() == countryId && formation.forceTypeTagId() == this.ecsConstants.landForceTag()) {
                    found[0] = iter.entity(i);
                }
            }
        });
        query.destruct();
        return found[0];
    }

    private long provinceInOtherRegion(long countryId, long fromId) {
        long fromRegionId = this.ecsWorld.obtainEntityView(fromId).<ProvinceView>getView(Province.class).regionId();
        LongList frontier = new LongList();
        LongSet seen = new LongSet();
        frontier.add(fromId);
        seen.add(fromId);
        for (int f = 0; f < frontier.size(); f++) {
            RoutesView routes = this.ecsWorld.obtainEntityView(frontier.get(f)).getView(Routes.class);
            for (int k = 0; k < routes.count(); k++) {
                long neighborId = routes.provinceIds(k);
                if (routes.throughIds(k) != 0 || !seen.add(neighborId)) {
                    continue;
                }
                ProvinceView neighbor = this.ecsWorld.obtainEntityView(neighborId).getView(Province.class);
                if (neighbor.controllerId() != countryId) {
                    continue;
                }
                if (neighbor.regionId() != fromRegionId) {
                    return neighborId;
                }
                frontier.add(neighborId);
            }
        }
        return 0L;
    }

    private long provinceOwnedBy(long countryId) {
        long[] found = new long[1];
        Query query = this.ecsWorld.query().with(Province.class).with(Routes.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count() && found[0] == 0; i++) {
                if (iter.field(Province.class, 0).<ProvinceMutView>getMutView(i).ownerId() == countryId) {
                    found[0] = iter.entity(i);
                }
            }
        });
        query.destruct();
        return found[0];
    }
}
