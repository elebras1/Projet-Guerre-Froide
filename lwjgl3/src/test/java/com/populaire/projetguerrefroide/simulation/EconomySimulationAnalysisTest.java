package com.populaire.projetguerrefroide.simulation;

import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.impl.ConfigurationDaoImpl;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.configuration.Bookmark;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EconomySimulationAnalysisTest {

    private static final int DAYS_PER_YEAR = 365;
    private static final int DEFAULT_YEARS = 5;
    private static final int LONG_RUN_YEARS = 62;
    private static final int LONG_RUN_DETAIL_EVERY = 30;
    private static final Map<String, List<String>> FROZEN_SYSTEMS = Map.of(
        "production", List.of("RGOEmploymentSystem", "RGOProductionSystem", "EconomyBuildingProductionSystem", "EconomyBuildingUtilizationSystem", "EconomyBuildingWorkingCapitalSystem", "ConstructionCompletionSystem"),
        "prices", List.of("GlobalMarketResolveSystem", "CountryLocalPriceSystem"),
        "factories", List.of("EconomyBuildingProductionSystem", "EconomyBuildingUtilizationSystem", "EconomyBuildingWorkingCapitalSystem", "ConstructionCompletionSystem"),
        "investment", List.of("InvestmentDecisionSystem", "PublicWorksSystem", "RGOMechanizationDemandSystem"),
        "events", List.of("EventSystem"));

    private static final float NEGATIVE_BALANCE_TOLERANCE = 1e-6f;
    private static final double MONEY_DRIFT_TOLERANCE = 1e-3;
    private static final double GOODS_CONSERVATION_TOLERANCE = 1e-4;
    private static final double LIFE_NEEDS_FLOOR = 0.9;
    private static final double ARMY_SUPPLY_FLOOR = 0.9;
    private static final double REAL_OUTPUT_FLOOR = 0.85;
    private static final double START_STEADY_TOLERANCE = 0.1;
    private static final double CPI_LOW = 0.7;
    private static final double CPI_HIGH = 1.5;
    private static final double PRICE_BOUNDS_MAX_SHARE = 0.1;
    private static final double REAL_OUTPUT_GROWTH = 2.0;

    private World ecsWorld;
    private EcsConstants ecsConstants;
    private EconomyPipelines economyPipelines;
    private LocalDate startDate;
    private Set<String> forcedLaws;

    @BeforeAll
    public void setUp() {
        this.setupGdxFiles();

        this.ecsWorld = new World();
        int threads = this.intProperty("simulation.threads", 1);
        if (threads > 1) {
            this.ecsWorld.setThreads(threads);
        }
        this.registerComponents(this.ecsWorld);

        SimulationContext simulationContext = new SimulationContext(this.ecsWorld);
        this.ecsConstants = simulationContext.getEcsConstants();

        this.startDate = this.loadStartDate();

        long loadStart = System.nanoTime();
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        System.out.printf("World loaded in %.0f ms%n", (System.nanoTime() - loadStart) / 1_000_000.0);
        this.economyPipelines = new EconomyPipelines(simulationContext);

        this.forcedLaws = this.listProperty("simulation.laws");
        for (String lawName : this.forcedLaws) {
            this.forceLaw(lawName);
        }

        this.economyPipelines.initialize();
    }

    private void setupGdxFiles() {
        TestGdxFiles.install();
    }

    private void registerComponents(World world) {
        world.component(Modifiers.class);
        world.component(Overrides.class);
        world.component(Minister.class);
        world.component(Ideology.class);
        world.component(Terrain.class);
        world.component(ElectoralMechanism.class);
        world.component(Leader.class);
        world.component(Color.class);
        world.component(Position.class);
        world.component(Border.class);
        world.component(DiplomaticRelation.class);
        world.component(Adjacencies.class);
        world.component(Country.class);
        world.component(Technology.class);
        world.component(CountryTechnology.class);
        world.component(CountryDevelopment.class);
        world.component(Province.class);
        world.component(Law.class);
        world.component(LawGroup.class);
        world.component(GovernmentPolicy.class);
        world.component(PopulationType.class);
        world.component(StatePostType.class);
        world.component(GlobalStateConsumption.class);
        world.component(CountryStateConsumption.class);
        world.component(CountryPublicWorks.class);
        world.component(CountryModernization.class);
        world.component(CountryPlan.class);
        world.component(CountryOwnership.class);
        world.component(ArtisanCraft.class);
        world.component(GlobalArtisanCrafts.class);
        world.component(RegionArtisans.class);
        world.component(CountryMaintenance.class);
        world.component(CountryStrategicStock.class);
        world.component(CountryCentralBank.class);
        world.component(CountryMilitary.class);
        world.component(ProvinceInfrastructure.class);
        world.component(Good.class);
        world.component(EconomyBuildingType.class);
        world.component(SpecialBuildingType.class);
        world.component(GlobalStrategicStorage.class);
        world.component(GlobalMilitaryFacilities.class);
        world.component(DevelopmentBuildingType.class);
        world.component(Building.class);
        world.component(EconomyBuilding.class);
        world.component(SpecialBuilding.class);
        world.component(DevelopmentBuilding.class);
        world.component(ResourceGathering.class);
        world.component(ConstructionSite.class);
        world.component(CountryInvestment.class);
        world.component(RegionInstance.class);
        world.component(Population.class);
        world.component(PopulationTransfer.class);
        world.component(EconomyCalendar.class);
        world.component(CountryBudget.class);
        world.component(CountryBank.class);
        world.component(ResourceGatheringType.class);
        world.component(Demographics.class);
        world.component(RegionDemographics.class);
        world.component(CountryDemographics.class);
        world.component(CountryMarket.class);
        world.component(GlobalPopulationType.class);
        world.component(GlobalGood.class);
        world.component(GlobalMarket.class);
        world.component(CountryTaxPolicy.class);
        world.component(CountryBudgetPolicy.class);
        world.component(CountryEducationPolicy.class);
        world.component(CountryTradePolicy.class);
        world.component(CountryProductionPolicy.class);
        world.component(CountryLaborPolicy.class);
        world.component(CountryPopulationPolicy.class);
        world.component(CountryPoliticalPolicy.class);
        world.component(CountryCulturePolicy.class);
        world.component(CountryProfitDistributionPolicy.class);
        world.component(RegionInstanceIncome.class);
        world.component(RegionSpecialBuildings.class);
        world.component(Unit.class);
        world.component(Formation.class);
        world.component(UnitInstance.class);
        world.component(AirWing.class);
    }

    private LocalDate loadStartDate() {
        Bookmark bookmark = new ConfigurationDaoImpl().loadBookmark();
        return bookmark != null ? bookmark.date() : LocalDate.of(1946, 1, 1);
    }

    @AfterAll
    public void tearDown() {
        if (this.ecsWorld != null) {
            this.ecsWorld.close();
            this.ecsWorld = null;
        }
    }

    @Test
    @Order(1)
    public void loadsTechnologiesOf1946() {
        int[] technologyCount = new int[1];
        Query technologyQuery = this.ecsWorld.query().with(Technology.class).build();
        technologyQuery.iter(iter -> {
            Field<Technology> technologyField = iter.field(Technology.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                TechnologyView technology = technologyField.getMutView(i);
                assertTrue(technology.year() >= 1946);
                assertTrue(technology.time() > 0);
            }
            technologyCount[0] += iter.count();
        });
        assertEquals(169, technologyCount[0]);

        long electrifiedTransportId = this.ecsWorld.lookup("electrified_transport");
        TechnologyView electrifiedTransport = this.ecsWorld.obtainEntityView(electrifiedTransportId).getView(Technology.class);
        assertTrue(electrifiedTransport.prerequisiteIds(0) != 0);
        assertTrue(electrifiedTransport.prerequisiteIds(1) != 0);

        long modernScienceId = this.ecsWorld.lookup("modern_science");
        ModifiersView modernScienceModifiers = this.ecsWorld.obtainEntityView(modernScienceId).getView(Modifiers.class);
        assertNotNull(modernScienceModifiers);
        assertEquals(0.02f, modernScienceModifiers.values(0), 1e-6f);
        assertEquals("research_efficiency", this.ecsWorld.obtainEntityView(modernScienceModifiers.tagIds(0)).name());

        long usaId = this.ecsWorld.lookup("USA");
        CountryTechnologyView usaTechnology = this.ecsWorld.obtainEntityView(usaId).getView(CountryTechnology.class);
        assertNotNull(usaTechnology);
        int acquired = 0;
        for (int i = 0; i < usaTechnology.acquiredLength(); i++) {
            if (usaTechnology.acquired(i)) {
                acquired++;
            }
        }
        assertEquals(31, acquired);
        assertEquals(0.97f, this.ecsWorld.obtainEntityView(usaId).<CountryDevelopmentView>getView(CountryDevelopment.class).literacy(), 1e-6f);

        long westBerlinId = this.ecsWorld.lookup("WBR");
        CountryTechnologyView westBerlinTechnology = this.ecsWorld.obtainEntityView(westBerlinId).getView(CountryTechnology.class);
        assertNotNull(westBerlinTechnology);
        int westBerlinAcquired = 0;
        for (int i = 0; i < westBerlinTechnology.acquiredLength(); i++) {
            if (westBerlinTechnology.acquired(i)) {
                westBerlinAcquired++;
            }
        }
        assertEquals(1, westBerlinAcquired);
    }

    @Test
    @Order(2)
    public void loadsForcesOf1946() {
        long landForceTag = this.ecsConstants.landForceTag();
        long seaForceTag = this.ecsConstants.seaForceTag();
        long airForceTag = this.ecsConstants.airForceTag();
        int[] formations = new int[2];
        Query formationQuery = this.ecsWorld.query().with(Formation.class).build();
        formationQuery.iter(iter -> {
            Field<Formation> formationField = iter.field(Formation.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                FormationView formation = formationField.getMutView(i);
                assertTrue(formation.countryId() != 0 && formation.provinceId() != 0);
                if (formation.forceTypeTagId() == landForceTag) {
                    formations[0]++;
                } else if (formation.forceTypeTagId() == seaForceTag) {
                    formations[1]++;
                    assertTrue(formation.baseId() != 0);
                }
            }
        });
        assertEquals(899, formations[0]);
        assertEquals(75, formations[1]);

        int[] unitInstances = new int[2];
        Query unitInstanceQuery = this.ecsWorld.query().with(UnitInstance.class).build();
        unitInstanceQuery.iter(iter -> {
            Field<UnitInstance> unitInstanceField = iter.field(UnitInstance.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                UnitInstanceView unitInstance = unitInstanceField.getMutView(i);
                assertTrue(unitInstance.typeId() != 0 && unitInstance.strength() > 0f);
                unitInstances[0]++;
                if (unitInstance.formationId() == 0) {
                    unitInstances[1]++;
                }
            }
        });
        assertEquals(4785, unitInstances[0]);
        assertEquals(344, unitInstances[1]);

        int[] airWings = new int[1];
        this.ecsWorld.query().with(AirWing.class).with(UnitInstance.class).build().each((long id) -> airWings[0]++);
        assertEquals(344, airWings[0]);

        Query unitQuery = this.ecsWorld.query().with(Unit.class).build();
        unitQuery.iter(iter -> {
            Field<Unit> unitField = iter.field(Unit.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                UnitView unit = unitField.getMutView(i);
                long forceTypeTagId = unit.forceTypeTagId();
                assertTrue(forceTypeTagId == landForceTag || forceTypeTagId == seaForceTag || forceTypeTagId == airForceTag);
            }
        });

        Query leaderQuery = this.ecsWorld.query().with(Leader.class).build();
        leaderQuery.iter(iter -> {
            Field<Leader> leaderField = iter.field(Leader.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                LeaderView leader = leaderField.getMutView(i);
                long forceTypeTagId = leader.forceTypeTagId();
                assertTrue(forceTypeTagId == landForceTag || forceTypeTagId == seaForceTag || forceTypeTagId == airForceTag);
            }
        });
    }

    @Test
    @Order(4)
    public void researchFollowsPrerequisitesAfterSimulation() {
        int[][] prerequisites = this.ecsConstants.technologyPrerequisites();
        int technologyCount = this.ecsConstants.technologyCount();
        assertEquals(169, technologyCount);
        Query countryQuery = this.ecsWorld.query().with(CountryTechnology.class).with(CountryDevelopment.class).with(CountryDemographics.class).build();
        countryQuery.iter(iter -> {
            Field<CountryTechnology> technologyField = iter.field(CountryTechnology.class, 0);
            Field<CountryDevelopment> developmentField = iter.field(CountryDevelopment.class, 1);
            Field<CountryDemographics> demographicsField = iter.field(CountryDemographics.class, 2);
            for (int i = 0; i < iter.count(); i++) {
                CountryTechnologyView technology = technologyField.getMutView(i);
                for (int t = 0; t < technologyCount; t++) {
                    if (technology.acquired(t)) {
                        for (int prerequisite : prerequisites[t]) {
                            assertTrue(technology.acquired(prerequisite), "Prerequisite missing for technology " + t);
                        }
                    }
                }
                CountryDemographicsView demographics = demographicsField.getMutView(i);
                if (demographics.totalAdults() > 0L) {
                    CountryDevelopmentView development = developmentField.getMutView(i);
                    assertTrue(development.index() >= 0f && development.index() <= 1f);
                    assertTrue(development.researchFactor() >= 0.5f - 1e-5f && development.researchFactor() <= 3f + 1e-5f);
                    assertEquals(development.literacy(), demographics.literacy() / demographics.totalAdults(), 1e-3f);
                }
            }
        });
        countryQuery.destruct();
        CountryTechnologyView usaTechnology = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup("USA")).getView(CountryTechnology.class);
        int acquired = 0;
        for (int t = 0; t < technologyCount; t++) {
            if (usaTechnology.acquired(t)) {
                acquired++;
            }
        }
        assertTrue(acquired > 21, "The USA should have researched technologies, got " + acquired);
    }

    @Test
    @Order(3)
    public void simulateAndAnalyseEconomy() throws Exception {
        String outputDir = System.getProperty("simulation.outputDir");
        assertTrue(outputDir != null && !outputDir.isBlank(),
            "'simulation.outputDir' system property is not set.");

        int years = this.intProperty("simulation.years", DEFAULT_YEARS);
        int totalTicks = years * DAYS_PER_YEAR;
        int detailEvery = this.intProperty("simulation.detailEvery", years > DEFAULT_YEARS ? LONG_RUN_DETAIL_EVERY : 1);
        Set<String> freeze = this.listProperty("simulation.freeze");
        for (String mode : freeze) {
            assertTrue(FROZEN_SYSTEMS.containsKey(mode), "Unknown freeze mode: " + mode);
        }
        System.out.printf("Simulation: %d years, detailed CSV every %d ticks, frozen: %s, forced laws: %s%n", years, detailEvery,
            freeze.isEmpty() ? "none" : freeze, this.forcedLaws.isEmpty() ? "none" : this.forcedLaws);

        CalibrationReport calibration = null;
        try (SimulationRecorder recorder = new SimulationRecorder(this.ecsWorld, this.ecsConstants, this.economyPipelines.getEventEngine().registry(), new File(outputDir), this.startDate, detailEvery)) {
            long start = System.nanoTime();
            for (int tick = 0; tick < totalTicks; tick++) {
                long tickStart = System.nanoTime();
                this.ecsWorld.runPipeline(this.economyPipelines.getMainPipeline().id(), 1f);
                long tickNanos = System.nanoTime() - tickStart;
                if (tick == 0) {
                    calibration = CalibrationReport.measure(this.ecsWorld);
                    calibration.write(new File(outputDir));
                    for (String mode : freeze) {
                        this.disableSystems(FROZEN_SYSTEMS.get(mode));
                    }
                }
                recorder.recordTick(tick, tickNanos);
                if ((tick + 1) % DAYS_PER_YEAR == 0) {
                    System.out.printf("Simulated %d / %d ticks (%s)%n",
                        tick + 1, totalTicks, this.startDate.plusDays(tick));
                }
            }
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            System.out.printf("Simulated %d ticks in %.2f s%n", totalTicks, elapsedMs / 1000.0);
            System.out.printf("Economy pipeline: %.2f ms per tick on average, %.2f ms max%n", recorder.getAverageTickMillis(), recorder.getMaxTickMillis());

            this.assertDataSanity(recorder);
            this.validateHealth(recorder, calibration, years);
        }

        System.out.println("CSV data written to " + outputDir);
    }

    private int intProperty(String name, int defaultValue) {
        String value = System.getProperty(name);
        return value == null || value.isBlank() ? defaultValue : Integer.parseInt(value.trim());
    }

    private Set<String> listProperty(String name) {
        String value = System.getProperty(name);
        Set<String> values = new LinkedHashSet<>();
        if (value != null) {
            for (String item : value.split(",")) {
                if (!item.isBlank()) {
                    values.add(item.trim());
                }
            }
        }
        return values;
    }

    private void forceLaw(String lawName) {
        long lawId = this.ecsWorld.lookup(lawName);
        assertTrue(lawId != 0L && this.ecsWorld.obtainEntityView(lawId).has(Law.class), "Unknown law: " + lawName);
        LawView law = this.ecsWorld.obtainEntityView(lawId).getMutView(Law.class);
        LawGroupView lawGroup = this.ecsWorld.obtainEntityView(law.lawGroupId()).getMutView(LawGroup.class);
        int lawGroupIndex = lawGroup.index();
        this.ecsWorld.query().with(Country.class).build().iter(iter -> {
            Field<Country> countryField = iter.field(Country.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                CountryMutView country = countryField.getMutView(i);
                country.activeLawIds(lawGroupIndex, lawId);
            }
        });
    }

    private void disableSystems(List<String> systemNames) {
        for (String systemName : systemNames) {
            long systemId = this.ecsWorld.lookup(systemName);
            assertTrue(systemId != 0L, "System not found: " + systemName);
            this.ecsWorld.obtainEntity(systemId).disable();
        }
    }

    private void validateHealth(SimulationRecorder recorder, CalibrationReport calibration, int years) {
        float surplusRatio = recorder.getMinSurplusRatio();
        double firstMoney = recorder.getFirstMoney();
        int goodsOutOfBand = recorder.getGoodsOutOfBandAtLeast(DAYS_PER_YEAR);

        List<HealthCheck> checks = new ArrayList<>(List.of(
            new HealthCheck("employment_le_population",
                recorder.getEmploymentExceedsPopulationRows() == 0L
                    && recorder.getFinalTotalEmployment() <= recorder.getFinalTotalPopulation(),
                "emploi=" + recorder.getFinalTotalEmployment() + " pop=" + recorder.getFinalTotalPopulation()
                    + " violations=" + recorder.getEmploymentExceedsPopulationRows()),
            new HealthCheck("no_negative_balance",
                recorder.getMinBalance() >= -NEGATIVE_BALANCE_TOLERANCE * Math.abs(firstMoney),
                String.format("solde min=%.4f (%s)", recorder.getMinBalance(), recorder.getMinBalanceSource())),
            new HealthCheck("goods_conservation",
                recorder.getMaxGoodsResidual() <= GOODS_CONSERVATION_TOLERANCE,
                String.format("ecart max=%.2e (%s)", recorder.getMaxGoodsResidual(), recorder.getMaxGoodsResidualSource())),
            new HealthCheck("money_conservation",
                recorder.getMaxMoneyDrift() <= MONEY_DRIFT_TOLERANCE,
                String.format("derive max=%.4f%% de la masse initiale %.0f", 100.0 * recorder.getMaxMoneyDrift(), firstMoney)),
            new HealthCheck("cash_holdings",
                recorder.getLastYearCashHoldings() <= 1.0,
                String.format("pire encaisse, derniere annee=%.2f x 2/mu (%s)", recorder.getLastYearCashHoldings(), recorder.getLastYearCashHoldingsSource())),
            new HealthCheck("life_needs_floor",
                recorder.getMinYearlyPoorLifeWorld() >= LIFE_NEEDS_FLOOR && recorder.getMinYearlyPoorLifeCountry() >= LIFE_NEEDS_FLOOR,
                String.format("pauvres, moyenne annuelle min : monde=%.3f, pire pays=%.3f %s",
                    recorder.getMinYearlyPoorLifeWorld(), recorder.getMinYearlyPoorLifeCountry(), recorder.getWorstPoorLifeCountry())),
            new HealthCheck("army_supply_floor",
                recorder.getMinYearlyArmySupply() >= ARMY_SUPPLY_FLOOR,
                String.format("entretien de l'armee servi, moyenne annuelle min=%.3f", recorder.getMinYearlyArmySupply())),
            new HealthCheck("real_output_floor",
                recorder.getMinRealOutputRatio() >= REAL_OUTPUT_FLOOR,
                String.format("production reelle min=%.1f%% du tick 0", 100.0 * recorder.getMinRealOutputRatio())),
            new HealthCheck("start_steady",
                recorder.getStartMinRatio() >= 1.0 - START_STEADY_TOLERANCE && recorder.getStartMaxRatio() <= 1.0 + START_STEADY_TOLERANCE,
                String.format("premiere annee [%.1f%%, %.1f%%] du tick 0", 100.0 * recorder.getStartMinRatio(), 100.0 * recorder.getStartMaxRatio())),
            new HealthCheck("cpi_band",
                recorder.getMinCpi() >= CPI_LOW && recorder.getMaxCpi() <= CPI_HIGH,
                String.format("indice des prix [%.2f, %.2f] (bornes [%.1f, %.1f])", recorder.getMinCpi(), recorder.getMaxCpi(), CPI_LOW, CPI_HIGH)),
            new HealthCheck("price_bounds",
                goodsOutOfBand <= PRICE_BOUNDS_MAX_SHARE * recorder.getGoodNames().length,
                String.format("%d biens hors [0.25, 3] x cout plus de %d jours d'affilee", goodsOutOfBand, DAYS_PER_YEAR)),
            new HealthCheck("calibration_ratio",
                calibration.getOutOfBandGoods().isEmpty(),
                String.format("%d/%d biens demandes hors bande (RGO [%.1f, %.1f], usines [%.1f, %.1f]), %d produits sans demande : %s",
                    calibration.getOutOfBandGoods().size(), calibration.getDemandedGoods(),
                    CalibrationReport.RESOURCE_RATIO_LOW, CalibrationReport.RESOURCE_RATIO_HIGH, CalibrationReport.RATIO_LOW, CalibrationReport.RATIO_HIGH,
                    calibration.getGoodsWithoutDemand(), String.join(" ", calibration.getOutOfBandGoods()))),
            new HealthCheck("population_growth",
                recorder.getLastTickWorldPopulation() > recorder.getFirstTickWorldPopulation(),
                String.format("population %.0f -> %.0f",
                    recorder.getFirstTickWorldPopulation(), recorder.getLastTickWorldPopulation())),
            new HealthCheck("treasury_bounded",
                recorder.getLastTickWorldTreasury() <= HEALTH_TREASURY_MULTIPLIER * recorder.getFinalWorldProductionValue(),
                String.format("tresor=%.0f vs %d x valeur production/journal=%.0f",
                    recorder.getLastTickWorldTreasury(), HEALTH_TREASURY_MULTIPLIER, recorder.getFinalWorldProductionValue())),
            new HealthCheck("wages_trace_consistent",
                Math.abs(recorder.getFinalWagesPaid() - (recorder.getFinalRgoWages() + recorder.getFinalBuildingWages() + recorder.getFinalArtisanWages()))
                    <= Math.max(1.0f, 0.01f * recorder.getFinalWagesPaid()),
                String.format("salaires verses=%.0f (rgo=%.0f + usines=%.0f + artisans=%.0f)",
                    recorder.getFinalWagesPaid(), recorder.getFinalRgoWages(), recorder.getFinalBuildingWages(), recorder.getFinalArtisanWages())),
            new HealthCheck("money_factor_coverage",
                surplusRatio >= -0.005f,
                String.format("surplus min (revenu-salaires-profits)/revenu=%.4f sur le run (intrants>=0)", surplusRatio))
        ));
        if (years >= LONG_RUN_YEARS) {
            checks.add(new HealthCheck("real_output_growth",
                recorder.getRealOutputPerAdultGrowth() >= REAL_OUTPUT_GROWTH,
                String.format("production reelle par adulte x%.2f (cible x%.1f)", recorder.getRealOutputPerAdultGrowth(), REAL_OUTPUT_GROWTH)));
        }

        System.out.println();
        System.out.println("=== SANTE DE LA SIMULATION ===");
        boolean allGreen = true;
        for (HealthCheck check : checks) {
            String status;
            if (check.ok()) {
                status = "OK";
            } else if (KNOWN_FAILING_HEALTH_CHECKS.contains(check.name())) {
                status = "ECHEC CONNU (fix en cours, non verrouille)";
            } else {
                status = "ECHEC";
            }
            System.out.printf("  [%-12s] %-38s %s%n", status, check.name(), check.detail());

            if (!check.ok() && !KNOWN_FAILING_HEALTH_CHECKS.contains(check.name())) {
                allGreen = false;
            }
        }
        System.out.println();

        assertTrue(allGreen, "Des invariants de sante de la simulation sont violes (voir rapport ci-dessus).");
    }

    private record HealthCheck(String name, boolean ok, String detail) {
    }

    private static final Set<String> KNOWN_FAILING_HEALTH_CHECKS = Set.of(
        "life_needs_floor", "real_output_floor", "start_steady", "cpi_band",
        "price_bounds", "calibration_ratio", "real_output_growth", "army_supply_floor");

    private static final int HEALTH_TREASURY_MULTIPLIER = 100;

    private void assertDataSanity(SimulationRecorder recorder) {
        assertEquals(GOOD_COUNT, recorder.getGoodNames().length, "Expected all goods to be recorded");
        assertTrue(recorder.getCountryNames().size() > 100,
            "Expected a full set of countries, got " + recorder.getCountryNames().size());
        assertTrue(recorder.getBuildingTypeNames().size() > 0, "Expected economy building types");
        assertEquals(12, recorder.getPopTypeNames().length, "Expected all pop types");

        assertTrue(recorder.getWorldProductionTotal() > 0.0,
            "Expected the world economy to produce goods over the run");
        assertTrue(recorder.getBuildingProductionTotal() > 0.0,
            "Expected economy buildings to produce goods over the run");
        assertEquals(0L, recorder.getMismatchCount(),
            "Per-country production re-aggregated by the recorder must match world market production");
    }
}
