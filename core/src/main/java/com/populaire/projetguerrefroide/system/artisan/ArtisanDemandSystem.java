package com.populaire.projetguerrefroide.system.artisan;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.market.MarketUtils;

import static com.populaire.projetguerrefroide.simulation.Constants.ARTISAN_OUTPUT_SHARE;
import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;
import static com.populaire.projetguerrefroide.util.ArrayUtils.zeroed;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_ARTISAN_CRAFTS;

public class ArtisanDemandSystem {

    private final EcsConstants ecsConstants;
    private final EconomyBuildingTypeView[] buildingTypes = new EconomyBuildingTypeView[MAX_ARTISAN_CRAFTS];
    private final ArtisanCraftView[] artisanCrafts = new ArtisanCraftView[MAX_ARTISAN_CRAFTS];
    private final boolean[] lacking = new boolean[MAX_ARTISAN_CRAFTS];
    private final float[] needs = new float[GOOD_COUNT];
    private final boolean[] active = new boolean[MAX_ARTISAN_CRAFTS];

    public ArtisanDemandSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("ArtisanDemandSystem")
            .kind(phaseId)
            .with(RegionArtisans.class)
            .with(RegionInstance.class)
            .iter(this::demand);
    }

    private void demand(Iter iter) {
        World world = iter.stage();
        GlobalArtisanCraftsView crafts = ArtisanUtils.crafts(world, this.ecsConstants);
        int count = crafts.count();
        if (count == 0) {
            return;
        }
        EconomyBuildingTypeView[] buildingTypes = this.buildingTypes;
        ArtisanCraftView[] artisanCrafts = this.artisanCrafts;
        for (int c = 0; c < count; c++) {
            EntityView buildingType = world.obtainEntityView(crafts.buildingTypeIds(c));
            buildingTypes[c] = buildingType.getView(EconomyBuildingType.class);
            artisanCrafts[c] = buildingType.getView(ArtisanCraft.class);
        }

        GlobalMarketView globalMarket = world.obtainEntityView(this.ecsConstants.globalMarket()).getView(GlobalMarket.class);
        boolean[] lacking = zeroed(this.lacking);
        for (int c = 0; c < count; c++) {
            lacking[c] = MarketUtils.clearingGap(globalMarket, buildingTypes[c].goodOutputIndex(), this.ecsConstants.goodStockDecays()[buildingTypes[c].goodOutputIndex()], this.ecsConstants.goodStockDays()[buildingTypes[c].goodOutputIndex()]) > 0f;
        }

        float[] needs = zeroed(this.needs);
        boolean[] active = zeroed(this.active);
        Field<RegionArtisans> regionArtisansField = iter.field(RegionArtisans.class, 0);
        Field<RegionInstance> regionInstanceField = iter.field(RegionInstance.class, 1);
        long countryId = 0;
        CountryMarketMutView countryMarket = null;
        for (int i = 0; i < iter.count(); i++) {
            RegionArtisansMutView regionArtisans = regionArtisansField.getMutView(i);
            RegionInstanceView regionInstance = regionInstanceField.getMutView(i);
            if (regionInstance.ownerId() != countryId) {
                countryId = regionInstance.ownerId();
                EntityView country = world.obtainEntityView(countryId);
                countryMarket = country.getMutView(CountryMarket.class);
                boolean supported = ArtisanUtils.stateSupported(country.getView(CountryProfitDistributionPolicy.class), countryMarket, country.getView(CountryBudget.class), this.ecsConstants);
                for (int c = 0; c < count; c++) {
                    active[c] = ArtisanUtils.marginPerArtisan(buildingTypes[c], artisanCrafts[c], countryMarket) > 0f || supported && lacking[c];
                }
            }
            regionArtisans.revenueToday(0.0);
            regionArtisans.inputCostToday(0.0);

            double cost = 0.0;
            double potentialCost = 0.0;
            for (int g = 0; g < GOOD_COUNT; g++) {
                needs[g] = 0f;
            }
            for (int c = 0; c < count; c++) {
                float potentialLevels = ArtisanUtils.levels(regionArtisans, c, artisanCrafts[c]);
                float levels = active[c] ? potentialLevels : 0f;
                regionArtisans.levels(c, levels);
                potentialCost += ArtisanUtils.plannedInputCost(buildingTypes[c], potentialLevels, countryMarket);
                if (levels <= 0f) {
                    continue;
                }
                for (int k = 0; k < buildingTypes[c].goodInputIndexesLength(); k++) {
                    int goodIndex = buildingTypes[c].goodInputIndexes(k);
                    if (goodIndex < 0) {
                        break;
                    }
                    float amount = levels * ARTISAN_OUTPUT_SHARE * buildingTypes[c].goodInputAmounts(k);
                    needs[goodIndex] += amount;
                    cost += (double) amount * countryMarket.goodBudgetPrices(goodIndex);
                }
            }
            double treasury = Math.max(0.0, regionArtisans.treasury());
            float ratio = cost > treasury ? (float) (treasury / cost) : 1f;
            regionArtisans.plannedInputCost(potentialCost);
            regionArtisans.inputBudgetRatio(ratio);
            for (int g = 0; g < GOOD_COUNT; g++) {
                float demanded = needs[g] * ratio;
                regionArtisans.demandedInputs(g, demanded);
                if (demanded > 0f) {
                    countryMarket.goodDemandAmounts(g, countryMarket.goodDemandAmounts(g) + demanded);
                }
            }
        }
    }
}
