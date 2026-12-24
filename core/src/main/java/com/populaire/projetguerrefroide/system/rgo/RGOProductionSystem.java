package com.populaire.projetguerrefroide.system.rgo;

import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.RGO_MECHANIZATION_LABOUR_SAVING;
import com.populaire.projetguerrefroide.component.*;

public class RGOProductionSystem {

    private final EcsConstants ecsConstants;

    public RGOProductionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("RGOProductionSystem")
            .kind(phaseId)
            .with(ResourceGathering.class)
            .with(ResourceGatheringType.class).up(ecsConstants.rgoType())
            .with(Province.class)
            .with(ProvinceInfrastructure.class)
            .multiThreaded()
            .iter(this::produce);
    }

    private void produce(Iter iter) {
        Field<ResourceGathering> resourceGatheringField = iter.field(ResourceGathering.class, 0);
        ResourceGatheringTypeView resourceGatheringTypeData = iter.field(ResourceGatheringType.class, 1).getView(0);
        int workforce = resourceGatheringTypeData.workforce();
        float workerPopTypeRatio = resourceGatheringTypeData.workerPopTypeRatio();
        float slavePopTypeRatio = resourceGatheringTypeData.slavePopTypeRatio();
        float workerEffectMultiplier = resourceGatheringTypeData.workerEffectMultiplier();
        float slaveEffectMultiplier = resourceGatheringTypeData.slaveEffectMultiplier();
        Field<Province> provinceField = iter.field(Province.class, 2);
        Field<ProvinceInfrastructure> provinceInfrastructureField = iter.field(ProvinceInfrastructure.class, 3);
        if (iter.count() == 0) {
            return;
        }
        ResourceGatheringView firstResourceGathering = resourceGatheringField.getMutView(0);
        long goodId = firstResourceGathering.goodId();
        int goodIndex = firstResourceGathering.goodIndex();
        float goodValue = iter.stage().obtainEntityView(goodId).<GoodView>getView(Good.class).value();

        long countryId = 0;
        float rgoOutputModifier = 0f;
        float rgoProductivity = 0f;
        float extractionProductivity = 1f;
        float labourSaving = 1f;
        boolean familyFarm = resourceGatheringTypeData.familyFarm();
        for(int i = 0; i < iter.count(); i++) {
            ResourceGatheringMutView resourceGathering = resourceGatheringField.getMutView(i);
            ProvinceView province = provinceField.getMutView(i);
            if (province.ownerId() != countryId) {
                countryId = province.ownerId();
                EntityView country = iter.stage().obtainEntityView(countryId);
                CountryProductionPolicyView productionPolicy = country.getView(CountryProductionPolicy.class);
                rgoOutputModifier = productionPolicy.rgoOutputModifier();
                labourSaving = familyFarm ? RgoUtils.farmLabourSaving(country.getView(CountryMarket.class), PlanUtils.planned(productionPolicy)) : 1f;
                extractionProductivity = familyFarm ? 1f : productionPolicy.extractionProductivity();
                rgoProductivity = country.<CountryProductionTechnologyView>getView(CountryProductionTechnology.class).rgoProductivities(goodIndex);
            }

            float endowment = resourceGathering.endowment();
            float capacity = endowment * workforce;
            float levelProduction = goodValue * resourceGathering.efficiency() * (1f + rgoOutputModifier + rgoProductivity)
                * extractionProductivity;
            float baseProduction = endowment * levelProduction;

            int targetWorkers = (int) (capacity * workerPopTypeRatio);
            int targetSlaves = (int) (capacity * slavePopTypeRatio);

            float slaveFulfillment = (float) resourceGathering.slaveAmount() / Math.max(1, targetSlaves);

            float workerLevels = resourceGathering.workerAmount() / Math.max(1f, workforce * workerPopTypeRatio);
            float alpha = resourceGathering.endowmentShare();
            if (alpha > 0f) {
                workerLevels *= 1f + RGO_MECHANIZATION_LABOUR_SAVING * labourSaving * RgoUtils.addedLevel(resourceGathering);
            }
            float scale = alpha > 0f ? (float) (Math.pow(endowment, alpha) * Math.pow(workerLevels, 1f - alpha)) : workerLevels;
            float coreProduction = scale * levelProduction * workerEffectMultiplier;

            float maxBonus = slaveEffectMultiplier - 1.0f;
            float currentSlaveBonus = 1.0f + (slaveFulfillment * maxBonus);

            ProvinceInfrastructureView provinceInfrastructure = provinceInfrastructureField.getMutView(i);
            float infrastructure = 1f + provinceInfrastructure.productionBonus();
            float modeBase = coreProduction * currentSlaveBonus * infrastructure;
            int mode = resourceGathering.mode();
            float modeFactor = mode > 0 ? 1f + (this.ecsConstants.rgoModeOutputs()[mode] - 1f) * resourceGathering.modeServed() : 1f;
            resourceGathering.modeBaseProduction(modeBase);
            resourceGathering.production(modeBase * modeFactor);
            resourceGathering.workerOutput(targetWorkers > 0 ? baseProduction * workerEffectMultiplier * currentSlaveBonus * infrastructure / targetWorkers : 0f);
        }
    }
}
