package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongObjectMap;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.simulation.DeploymentSearch;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

public final class ProductionOverviewHandler extends RequestHandler<ProductionOverview> {
    private final FlecsSystem unitTypesSystem;
    private final FlecsSystem ordersSystem;
    private final DeploymentSearch deploymentSearch;
    private final LongObjectMap<String> typeNames = new LongObjectMap<>();
    private ProductionOverview response;
    private long countryId;
    private long landProvinceId;
    private long seaProvinceId;
    private long airProvinceId;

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
    }

    @Override
    protected boolean fill(RequestParams params, ProductionOverview response) {
        response.clear();
        this.countryId = this.state.playerCountryId();
        if (this.countryId == 0) {
            return false;
        }
        this.response = response;
        this.landProvinceId = this.deploymentSearch.province(this.countryId, this.ecsConstants.landForceTag());
        this.seaProvinceId = this.deploymentSearch.province(this.countryId, this.ecsConstants.seaForceTag());
        this.airProvinceId = this.deploymentSearch.province(this.countryId, this.ecsConstants.airForceTag());
        this.unitTypesSystem.run();
        this.ordersSystem.run();
        return true;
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
            int force = this.force(unit.forceTypeTagId());
            this.response.addUnitType(unitTypeId, this.typeName(unitTypeId), force, unit.attack(), unit.defence(), unit.defaultOrganisation(),
                unit.maximumSpeed(), cost, unit.buildTime(), this.provinceId(force) != 0);
            for (int k = 0; k < unit.buildCostGoodIndexesLength(); k++) {
                int goodIndex = unit.buildCostGoodIndexes(k);
                if (goodIndex >= 0) {
                    this.response.addGood(this.catalog.goods().indexOf(globalGood.goodIds(goodIndex)), unit.buildCostAmounts(k));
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
            this.response.addOrder(iter.entity(i), this.typeName(construction.unitTypeId()), this.force(unit.forceTypeTagId()),
                construction.daysLeft(), Math.min(delivered, elapsed), left);
            for (int k = 0; k < unit.buildCostGoodIndexesLength(); k++) {
                int goodIndex = unit.buildCostGoodIndexes(k);
                if (goodIndex >= 0) {
                    this.response.addOrderGood(this.catalog.goods().indexOf(globalGood.goodIds(goodIndex)), unit.buildCostAmounts(k) - construction.goodsLeft(k), unit.buildCostAmounts(k));
                }
            }
        }
    }

    private int force(long forceTypeTagId) {
        if (forceTypeTagId == this.ecsConstants.seaForceTag()) {
            return ProductionOverview.SEA;
        }
        return forceTypeTagId == this.ecsConstants.airForceTag() ? ProductionOverview.AIR : ProductionOverview.LAND;
    }

    private long provinceId(int force) {
        return switch (force) {
            case ProductionOverview.SEA -> this.seaProvinceId;
            case ProductionOverview.AIR -> this.airProvinceId;
            default -> this.landProvinceId;
        };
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
