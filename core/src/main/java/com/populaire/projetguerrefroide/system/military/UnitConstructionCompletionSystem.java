package com.populaire.projetguerrefroide.system.military;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.war.WarUtils;

import static com.populaire.projetguerrefroide.simulation.Constants.DELIVERY_TOLERANCE_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.STATE_OWNER;

public class UnitConstructionCompletionSystem {

    private final EcsConstants ecsConstants;

    public UnitConstructionCompletionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("UnitConstructionCompletionSystem")
            .kind(phaseId)
            .with(UnitConstruction.class)
            .write(Formation.class)
            .write(FormationStrength.class)
            .write(UnitInstance.class)
            .write(AirWing.class)
            .iter(this::complete);
    }

    private void complete(Iter iter) {
        World world = iter.stage();
        Field<UnitConstruction> constructionField = iter.field(UnitConstruction.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitConstructionView construction = constructionField.getMutView(i);
            if (!finished(construction)) {
                continue;
            }
            long countryId = construction.countryId();
            long unitTypeId = construction.unitTypeId();
            UnitView unit = world.obtainEntityView(unitTypeId).getView(Unit.class);
            long forceTypeTagId = unit.forceTypeTagId();
            boolean land = forceTypeTagId == this.ecsConstants.landForceTag();
            long provinceId = land ? world.obtainEntityView(countryId).<CountryView>getView(Country.class).capitalId() : construction.provinceId();
            if (provinceId == 0 || world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).controllerId() != countryId) {
                continue;
            }
            CountryInvestmentMutView countryInvestment = world.obtainEntityView(countryId).getMutView(CountryInvestment.class);
            countryInvestment.committed(STATE_OWNER, Math.max(0.0, countryInvestment.committed(STATE_OWNER) - construction.committedCost()));
            long unitId = this.deploy(world, countryId, unitTypeId, forceTypeTagId, provinceId, unit.defaultOrganisation());
            if (WarUtils.player(world, this.ecsConstants, countryId)) {
                world.obtainEntityView(unitId).add(this.ecsConstants.unitDelivered());
            }
            world.obtainEntityView(iter.entity(i)).destruct();
        }
    }

    private long deploy(World world, long countryId, long unitTypeId, long forceTypeTagId, long provinceId, int organisation) {
        EntityView unitType = world.obtainEntityView(unitTypeId);
        String nameId = unitType.name();
        if (forceTypeTagId == this.ecsConstants.airForceTag()) {
            long wingId = MilitaryUtils.createUnit(world, 0L, unitTypeId, 1f, organisation, 0f, nameId);
            world.obtainEntityView(wingId).set(new AirWing(countryId, provinceId));
            return wingId;
        }
        boolean land = forceTypeTagId == this.ecsConstants.landForceTag();
        long formationId = MilitaryUtils.createFormation(world, countryId, forceTypeTagId, provinceId, land ? 0L : provinceId, nameId);
        return MilitaryUtils.createUnit(world, formationId, unitTypeId, land ? 0f : 1f, organisation, 0f, nameId);
    }

    private static boolean finished(UnitConstructionView construction) {
        if (construction.daysLeft() > 0) {
            return false;
        }
        for (int k = 0; k < construction.goodIndexesLength(); k++) {
            if (construction.goodIndexes(k) < 0) {
                break;
            }
            if (construction.goodsLeft(k) > DELIVERY_TOLERANCE_DAYS * construction.dailyGoods(k)) {
                return false;
            }
        }
        return true;
    }
}
