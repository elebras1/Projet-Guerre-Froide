package com.populaire.projetguerrefroide.simulation;

import com.github.tommyettinger.ds.LongLongMap;
import com.github.tommyettinger.ds.LongSet;
import com.populaire.projetguerrefroide.HeadlessGdxFiles;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.OWNER_COUNT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WorldSmokeTest {
    private static final int DAYS = 365;
    private World ecsWorld;

    @AfterEach
    public void closeWorld() {
        this.ecsWorld.close();
    }

    @Test
    public void theWorldLoadsLikeTheGameAndRunsAYearWithConsistentOwners() {
        HeadlessGdxFiles.install();
        this.ecsWorld = new World();
        ComponentRegistry.register(this.ecsWorld);
        SimulationContext simulationContext = new SimulationContext(this.ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        economyPipelines.initialize();

        assertTrue(this.technologiesApplied());
        int duplicates = this.checkOwners();
        for (int day = 0; day < DAYS; day++) {
            economyPipelines.advanceDay();
        }
        assertTrue(this.checkOwners() <= duplicates);
        assertTrue(Double.isFinite(this.money()));
    }

    private boolean technologiesApplied() {
        boolean[] applied = new boolean[1];
        this.each(CountryProductionTechnology.class, (iter, i) -> {
            CountryProductionTechnologyMutView technology = iter.field(CountryProductionTechnology.class, 0).getMutView(i);
            for (int t = 0; t < technology.factoryProductivitiesLength(); t++) {
                applied[0] |= technology.factoryProductivities(t) > 0f;
            }
        });
        return applied[0];
    }

    private int checkOwners() {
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

    private void each(Class<?> component, Reader reader) {
        Query query = this.ecsWorld.query().with(component).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                reader.read(iter, i);
            }
        });
        query.destruct();
    }

    private interface Reader {
        void read(Iter iter, int row);
    }
}
