package com.populaire.projetguerrefroide.simulation;

import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.LongLongMap;
import com.github.tommyettinger.ds.LongSet;
import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.event.EventDefinition;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.territory.TerritoryUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.OWNER_COUNT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TerritoryTest {
    private World ecsWorld;
    private EcsConstants ecsConstants;
    private EconomyPipelines economyPipelines;

    private void load() {
        TestGdxFiles.install();
        this.ecsWorld = new World();
        ComponentRegistry.register(this.ecsWorld);
        SimulationContext simulationContext = new SimulationContext(this.ecsWorld);
        this.economyPipelines = new EconomyPipelines(simulationContext);
        this.ecsConstants = simulationContext.getEcsConstants();
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        this.economyPipelines.initialize();
        for (int day = 0; day < 5; day++) {
            this.economyPipelines.advanceDay();
        }
    }

    @AfterEach
    public void closeWorld() {
        this.ecsWorld.close();
    }

    private void each(Class<?> component, Reader reader) {
        Query query = this.ecsWorld.query().with(component).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                reader.read(iter, i);
            }
        });
        query.destruct();
    }

    private LongList provincesOf(long ownerId) {
        LongList provinces = new LongList();
        this.each(Province.class, (iter, i) -> {
            if (iter.field(Province.class, 0).<ProvinceMutView>getMutView(i).ownerId() == ownerId) {
                provinces.add(iter.entity(i));
            }
        });
        return provinces;
    }

    private double money() {
        double[] money = new double[1];
        this.each(CountryMarket.class, (iter, i) -> {
            CountryMarketMutView market = iter.field(CountryMarket.class, 0).getMutView(i);
            money[0] += market.treasury();
            for (int g = 0; g < GOOD_COUNT; g++) {
                money[0] += market.goodRevenues(g);
            }
        });
        this.each(CountryBank.class, (iter, i) -> {
            CountryBankMutView bank = iter.field(CountryBank.class, 0).getMutView(i);
            money[0] += bank.reserves() + bank.interestPool() - bank.centralBankAdvances();
        });
        this.each(CountryInvestment.class, (iter, i) -> {
            for (int o = 0; o < OWNER_COUNT; o++) {
                money[0] += iter.field(CountryInvestment.class, 0).<CountryInvestmentMutView>getMutView(i).funds(o);
            }
        });
        this.each(ResourceGathering.class, (iter, i) -> money[0] += iter.field(ResourceGathering.class, 0).<ResourceGatheringMutView>getMutView(i).treasury());
        this.each(EconomyBuilding.class, (iter, i) -> money[0] += iter.field(EconomyBuilding.class, 0).<EconomyBuildingMutView>getMutView(i).treasury());
        this.each(RegionArtisans.class, (iter, i) -> money[0] += iter.field(RegionArtisans.class, 0).<RegionArtisansMutView>getMutView(i).treasury());
        this.each(Population.class, (iter, i) -> money[0] += iter.field(Population.class, 0).<PopulationMutView>getMutView(i).savings());
        return money[0];
    }

    private int checkOwnership() {
        int[] errors = new int[4];
        LongSet regionInstances = new LongSet();
        this.each(Province.class, (iter, i) -> {
            ProvinceMutView province = iter.field(Province.class, 0).getMutView(i);
            long regionInstanceId = province.regionInstanceId();
            regionInstances.add(regionInstanceId);
            if (this.ecsWorld.obtainEntityView(regionInstanceId).<RegionInstanceView>getView(RegionInstance.class).ownerId() != province.ownerId()) {
                errors[0]++;
            }
        });
        this.each(Population.class, (iter, i) -> {
            PopulationMutView population = iter.field(Population.class, 0).getMutView(i);
            ProvinceView province = this.ecsWorld.obtainEntityView(population.provinceId()).getView(Province.class);
            if (population.countryId() != province.ownerId() || population.regionInstanceId() != province.regionInstanceId()) {
                errors[1]++;
            }
        });
        LongLongMap seen = new LongLongMap();
        this.each(Building.class, (iter, i) -> {
            BuildingMutView building = iter.field(Building.class, 0).getMutView(i);
            long parentId = building.parentId();
            boolean region = this.ecsWorld.obtainEntityView(parentId).has(RegionInstance.class);
            long ownerId = region ? this.ecsWorld.obtainEntityView(parentId).<RegionInstanceView>getView(RegionInstance.class).ownerId()
                : this.ecsWorld.obtainEntityView(parentId).<ProvinceView>getView(Province.class).ownerId();
            if (building.countryId() != ownerId) {
                errors[2]++;
            }
            long typeId = this.ecsWorld.obtainEntityView(iter.entity(i)).target(Flecs.IsA);
            if (region && seen.put(parentId * 1_000_003L + typeId, 1L) == 1L) {
                errors[3]++;
            }
        });
        this.each(RegionInstance.class, (iter, i) -> assertTrue(regionInstances.contains(iter.entity(i))));
        assertEquals(0, errors[0], "provinces");
        assertEquals(0, errors[1], "pops");
        assertEquals(0, errors[2], "buildings");
        return errors[3];
    }

    @Test
    public void transferredProvincesTakeTheirPopulationBuildingsAndMoney() {
        this.load();
        int duplicates = this.checkOwnership();
        long chc = this.ecsWorld.lookup("CHC");
        long chi = this.ecsWorld.lookup("CHI");
        LongList provinces = this.provincesOf(chi);
        long capitalId = this.ecsWorld.obtainEntityView(chi).<CountryView>getView(Country.class).capitalId();
        long keptId = 0;
        for (int p = 0; p < provinces.size(); p++) {
            if (provinces.get(p) != capitalId && keptId == 0) {
                keptId = provinces.get(p);
            } else {
                TerritoryUtils.transfer(this.ecsWorld, provinces.get(p), chc);
            }
        }
        double before = this.money();
        this.economyPipelines.advanceDay();
        double after = this.money();

        assertEquals(1d, after / before, 1e-5);
        assertTrue(this.checkOwnership() <= duplicates);
        assertEquals(1, this.provincesOf(chi).size());
        assertEquals(keptId, this.ecsWorld.obtainEntityView(chi).<CountryView>getView(Country.class).capitalId());
        assertEquals(0, this.ecsWorld.count(ProvinceTransfer.class));
        assertEquals(0, this.ecsWorld.count(RegionTransfer.class));
        assertTrue(this.ecsWorld.obtainEntityView(chc).<CountryBankView>getView(CountryBank.class).loans(0) >= 0d);
        for (int day = 0; day < 40; day++) {
            this.economyPipelines.advanceDay();
        }
        this.checkOwnership();
        assertEquals(1d, this.money() / before, 1e-4);
        assertEquals(1, this.provincesOf(chi).size());
    }

    @Test
    public void aCountryWithoutProvincesIsDissolved() {
        this.load();
        long sov = this.ecsWorld.lookup("SOV");
        long sik = this.ecsWorld.lookup("SIK");
        long tur = this.ecsWorld.lookup("TUR");
        assertFalse(WarUtils.atWar(this.ecsWorld, this.ecsConstants, sik));
        int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        WarUtils.declare(this.ecsWorld, this.ecsConstants, tur, sik, WarGoal.PROTECTORATE, 0L, today);
        LongList provinces = this.provincesOf(sik);
        for (int p = 0; p < provinces.size(); p++) {
            TerritoryUtils.transfer(this.ecsWorld, provinces.get(p), sov);
        }
        double before = this.money();
        this.economyPipelines.advanceDay();
        assertEquals(1d, this.money() / before, 1e-5);
        this.checkOwnership();
        assertEquals(0d, this.ecsWorld.obtainEntityView(sik).<CountryMarketView>getView(CountryMarket.class).treasury());
        assertEquals(0, this.ecsWorld.count(CountryDissolution.class));
        this.economyPipelines.advanceDay();
        this.economyPipelines.advanceDay();
        assertFalse(WarUtils.atWar(this.ecsWorld, this.ecsConstants, sik));
        int[] formations = new int[1];
        this.each(Formation.class, (iter, i) -> {
            if (iter.field(Formation.class, 0).<FormationMutView>getMutView(i).countryId() == sik) {
                formations[0]++;
            }
        });
        assertEquals(0, formations[0]);
        assertNotEquals(0, this.provincesOf(sov).size());
    }

    @Test
    public void theOwnerRetakesAProvinceHeldByRebels() {
        this.load();
        long idc = this.ecsWorld.lookup("IDC");
        long saigonId = this.ecsWorld.lookup("12225");
        assertEquals(this.ecsConstants.rebels(), this.ecsWorld.obtainEntityView(saigonId).<ProvinceView>getView(Province.class).controllerId());
        for (int day = 0; day < 120 && this.ecsWorld.obtainEntityView(saigonId).<ProvinceView>getView(Province.class).controllerId() != idc; day++) {
            this.economyPipelines.advanceDay();
        }
        assertEquals(idc, this.ecsWorld.obtainEntityView(saigonId).<ProvinceView>getView(Province.class).controllerId());
    }

    @Test
    public void theEndOfTheMandateCreatesIsraelAndTheWar() {
        this.load();
        long eng = this.ecsWorld.lookup("ENG");
        long isr = this.ecsWorld.lookup("ISR");
        long pal = this.ecsWorld.lookup("PAL");
        assertEquals(0, this.provincesOf(isr).size());
        for (EventDefinition event : this.economyPipelines.getEventEngine().registry().events()) {
            if (event.id() == 181000) {
                this.ecsWorld.obtainEntityView(this.ecsWorld.entity()).set(new PendingEvent(eng, event.entityId(), 0L, PoliticsUtils.today(this.ecsWorld, this.ecsConstants), 0, 0, false, false));
            }
        }
        boolean war = false;
        for (int day = 0; day < 5; day++) {
            this.economyPipelines.advanceDay();
            war |= WarUtils.atWar(this.ecsWorld, this.ecsConstants, pal, isr);
        }
        assertEquals(6, this.provincesOf(isr).size());
        assertTrue(this.provincesOf(pal).size() > 0);
        assertEquals(0L, DiplomacyUtils.overlord(this.ecsWorld, this.ecsConstants, pal));
        assertTrue(war);
        this.checkOwnership();
    }

    private interface Reader {
        void read(Iter iter, int row);
    }
}
