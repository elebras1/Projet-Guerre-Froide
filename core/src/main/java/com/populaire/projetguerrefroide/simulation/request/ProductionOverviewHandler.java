package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongObjectMap;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.simulation.DeploymentSearch;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_YEAR;

public final class ProductionOverviewHandler extends RequestHandler<ProductionOverview> {
    private final FlecsSystem unitTypesSystem;
    private final FlecsSystem ordersSystem;
    private final FlecsSystem unitsSystem;
    private final FlecsSystem populationSystem;
    private final DeploymentSearch deploymentSearch;
    private final LongObjectMap<String> typeNames = new LongObjectMap<>();
    private ProductionOverview response;
    private long countryId;

    public ProductionOverviewHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.deploymentSearch = new DeploymentSearch(this.ecsWorld, this.ecsConstants);
        this.unitTypesSystem = this.ecsWorld.system("ProductionOverviewUnitTypesRequest")
            .kind(0)
            .with(Unit.class)
            .iter(this::addUnitTypes);
        this.ordersSystem = this.ecsWorld.system("ProductionOverviewOrdersRequest")
            .kind(0)
            .with(UnitConstruction.class)
            .iter(this::addOrders);
        this.unitsSystem = this.ecsWorld.system("ProductionOverviewUnitsRequest")
            .kind(0)
            .with(UnitInstance.class)
            .with(AirWing.class).optional()
            .iter(this::addUnits);
        this.populationSystem = this.ecsWorld.system("ProductionOverviewPopulationRequest")
            .kind(0)
            .with(Province.class)
            .iter(this::addPopulation);
    }

    @Override
    protected boolean fill(RequestParams params, ProductionOverview response) {
        response.clear();
        this.countryId = this.state.playerCountryId();
        if (this.countryId == 0) {
            return false;
        }
        this.response = response;
        this.setForce(ProductionOverview.LAND, this.ecsConstants.landForceTag());
        this.setForce(ProductionOverview.SEA, this.ecsConstants.seaForceTag());
        this.setForce(ProductionOverview.AIR, this.ecsConstants.airForceTag());
        CountryMilitaryView military = this.ecsWorld.obtainEntityView(this.countryId).getView(CountryMilitary.class);
        float posts = 0f;
        float filledPosts = 0f;
        for (int popType = 0; popType < military.postsLength(); popType++) {
            posts += military.posts(popType);
            filledPosts += military.filledPosts(popType);
        }
        response.setMilitary(posts, filledPosts, military.supplySatisfaction());
        this.populationSystem.run();
        this.unitsSystem.run();
        this.unitTypesSystem.run();
        this.ordersSystem.run();
        return true;
    }

    private void setForce(int force, long forceTypeTagId) {
        long provinceId = this.deploymentSearch.province(this.countryId, forceTypeTagId);
        this.response.setForce(force, provinceId == 0 ? -1 : this.catalog.provinces().indexOf(provinceId));
    }

    private void addPopulation(Iter iter) {
        Field<Province> provinceField = iter.field(Province.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ProvinceView province = provinceField.getMutView(i);
            if (province.ownerId() == this.countryId) {
                this.response.addPopulation(province.childrenAmount() + province.adultsAmount() + province.seniorsAmount());
            }
        }
    }

    private void addUnits(Iter iter) {
        boolean airWings = iter.isSet(1);
        Field<UnitInstance> unitInstanceField = iter.field(UnitInstance.class, 0);
        Field<AirWing> airWingField = airWings ? iter.field(AirWing.class, 1) : null;
        CountryMilitaryView military = this.ecsWorld.obtainEntityView(this.countryId).getView(CountryMilitary.class);
        float fillRatio = MilitaryUtils.fillRatio(military);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unitInstance = unitInstanceField.getMutView(i);
            if (MilitaryUtils.countryId(this.ecsWorld, unitInstance, airWings ? airWingField.getMutView(i) : null) != this.countryId) {
                continue;
            }
            UnitView unit = this.ecsWorld.obtainEntityView(unitInstance.typeId()).getView(Unit.class);
            int force = this.force(unit.forceTypeTagId());
            float scale = unit.supplyConsumption() * unitInstance.strength() * fillRatio * MilitaryUtils.baseCoverage(military, unit.forceTypeTagId(), this.ecsConstants) / DAYS_PER_YEAR;
            float ammunition = 0f;
            float fuel = 0f;
            for (int k = 0; k < unit.supplyCostGoodIndexesLength(); k++) {
                int goodIndex = unit.supplyCostGoodIndexes(k);
                if (goodIndex == this.ecsConstants.ammunitionGood()) {
                    ammunition += unit.supplyCostAmounts(k) * scale;
                } else if (goodIndex == this.ecsConstants.fuelGood()) {
                    fuel += unit.supplyCostAmounts(k) * scale;
                }
            }
            this.response.addForceUnit(force, ammunition, fuel);
            this.response.addServiceUnit(this.typeName(unitInstance.typeId()), force, unitInstance.strength());
        }
    }

    private void addUnitTypes(Iter iter) {
        Field<Unit> unitField = iter.field(Unit.class, 0);
        EntityView country = this.ecsWorld.obtainEntityView(this.countryId);
        CountryTechnologyView technology = country.getView(CountryTechnology.class);
        CountryMarketView market = country.getView(CountryMarket.class);
        GlobalGoodView globalGood = this.ecsWorld.obtainEntityView(this.ecsConstants.globalGood()).getView(GlobalGood.class);
        for (int i = 0; i < iter.count(); i++) {
            long unitTypeId = iter.entity(i);
            EntityView unitType = this.ecsWorld.obtainEntityView(unitTypeId);
            if (unitType.has(UnitUnlock.class) && !technology.acquired(unitType.<UnitUnlockView>getView(UnitUnlock.class).technologyIndex())) {
                continue;
            }
            UnitView unit = unitField.getMutView(i);
            float cost = 0f;
            for (int k = 0; k < unit.buildCostGoodIndexesLength(); k++) {
                int goodIndex = unit.buildCostGoodIndexes(k);
                if (goodIndex >= 0) {
                    cost += unit.buildCostAmounts(k) * market.goodBudgetPrices(goodIndex);
                }
            }
            float crew = 0f;
            for (int k = 0; k < unit.crewAmountsLength(); k++) {
                crew += unit.crewAmounts(k);
            }
            this.response.addUnitType(unitTypeId, this.typeName(unitTypeId), this.force(unit.forceTypeTagId()), unit.attack(), unit.defence(), unit.defaultOrganisation(),
                unit.maximumSpeed(), cost, unit.buildTime(), Math.round(crew));
            for (int k = 0; k < unit.buildCostGoodIndexesLength(); k++) {
                int goodIndex = unit.buildCostGoodIndexes(k);
                if (goodIndex >= 0) {
                    this.response.addGood(this.catalog.goods().indexOf(globalGood.goodIds(goodIndex)), unit.buildCostAmounts(k), unit.buildCostAmounts(k) * market.goodBudgetPrices(goodIndex));
                }
            }
            for (int k = 0; k < unit.supplyCostGoodIndexesLength(); k++) {
                int goodIndex = unit.supplyCostGoodIndexes(k);
                if (goodIndex >= 0) {
                    float amount = unit.supplyCostAmounts(k) * unit.supplyConsumption() / DAYS_PER_YEAR;
                    this.response.addUpkeepGood(this.catalog.goods().indexOf(globalGood.goodIds(goodIndex)), amount, amount * market.goodBudgetPrices(goodIndex));
                    if (goodIndex == this.ecsConstants.fuelGood()) {
                        this.response.setFuel(amount);
                    }
                }
            }
        }
    }

    private void addOrders(Iter iter) {
        Field<UnitConstruction> constructionField = iter.field(UnitConstruction.class, 0);
        CountryMarketView market = this.ecsWorld.obtainEntityView(this.countryId).getView(CountryMarket.class);
        GlobalGoodView globalGood = this.ecsWorld.obtainEntityView(this.ecsConstants.globalGood()).getView(GlobalGood.class);
        for (int i = 0; i < iter.count(); i++) {
            UnitConstructionView construction = constructionField.getMutView(i);
            if (construction.countryId() != this.countryId) {
                continue;
            }
            UnitView unit = this.ecsWorld.obtainEntityView(construction.unitTypeId()).getView(Unit.class);
            float total = 0f;
            float left = 0f;
            for (int k = 0; k < unit.buildCostGoodIndexesLength(); k++) {
                int goodIndex = unit.buildCostGoodIndexes(k);
                if (goodIndex >= 0) {
                    total += unit.buildCostAmounts(k) * market.goodBudgetPrices(goodIndex);
                    left += construction.goodsLeft(k) * market.goodBudgetPrices(goodIndex);
                }
            }
            float delivered = total > 0f ? 1f - left / total : 1f;
            float elapsed = 1f - (float) construction.daysLeft() / unit.buildTime();
            int order = this.orderGroup(construction, unit, globalGood);
            this.response.addOrderUnit(order, iter.entity(i), Math.min(delivered, elapsed), left);
            int position = 0;
            for (int k = 0; k < unit.buildCostGoodIndexesLength(); k++) {
                if (unit.buildCostGoodIndexes(k) >= 0) {
                    this.response.addOrderUnitGood(order, position, unit.buildCostAmounts(k) - construction.goodsLeft(k), unit.buildCostAmounts(k));
                    position++;
                }
            }
        }
    }

    private int orderGroup(UnitConstructionView construction, UnitView unit, GlobalGoodView globalGood) {
        for (int order = 0; order < this.response.orderCount(); order++) {
            if (this.response.orderTypeId(order) == construction.unitTypeId() && this.response.orderDaysLeft(order) == construction.daysLeft()) {
                return order;
            }
        }
        this.response.addOrder(construction.unitTypeId(), this.typeName(construction.unitTypeId()), this.force(unit.forceTypeTagId()), construction.daysLeft());
        for (int k = 0; k < unit.buildCostGoodIndexesLength(); k++) {
            int goodIndex = unit.buildCostGoodIndexes(k);
            if (goodIndex >= 0) {
                this.response.addOrderGood(this.catalog.goods().indexOf(globalGood.goodIds(goodIndex)));
            }
        }
        return this.response.orderCount() - 1;
    }

    private int force(long forceTypeTagId) {
        if (forceTypeTagId == this.ecsConstants.seaForceTag()) {
            return ProductionOverview.SEA;
        }
        return forceTypeTagId == this.ecsConstants.airForceTag() ? ProductionOverview.AIR : ProductionOverview.LAND;
    }

    private String typeName(long typeId) {
        String name = this.typeNames.get(typeId);
        if (name == null) {
            name = this.ecsWorld.obtainEntityView(typeId).name();
            this.typeNames.put(typeId, name);
        }
        return name;
    }
}
