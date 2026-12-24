package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongIntMap;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.request.SortType;
import com.populaire.projetguerrefroide.protocol.response.Columns;
import com.populaire.projetguerrefroide.protocol.response.RegionsBuildings;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.artisan.ArtisanUtils;
import com.populaire.projetguerrefroide.system.construction.ConstructionUtils;
import com.populaire.projetguerrefroide.system.technology.ResearchUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

public final class RegionsBuildingsHandler extends RequestHandler<RegionsBuildings> {
    private static final SortType[] SORT_TYPES = SortType.values();
    private final FlecsSystem constructionSitesSystem;
    private final FlecsSystem provincesSystem;
    private final FlecsSystem buildingsSystem;
    private final FlecsSystem regionInstancesSystem;
    private final LongIntMap levelsQueued;
    private final LongIntMap regionSlots;
    private long countryId;
    private int regionCount;
    private long[] regionIds = new long[64];
    private int[] regionPopulations = new int[64];
    private int[] regionWorkers = new int[64];
    private int[] regionOrder = new int[64];
    private float[] regionOutputs = new float[64];
    private float[] regionLiteracies = new float[64];
    private long[] regionAdults = new long[64];
    private int[] regionDevelopmentIndexes = new int[64];
    private int[] regionBuildingCounts = new int[64];
    private int[] regionBuildingStarts = new int[64];
    private int buildingCount;
    private int[] buildingRegionSlots = new int[512];
    private long[] buildingIds = new long[512];
    private int[] buildingTypes = new int[512];
    private int[] buildingSizes = new int[512];
    private int[] buildingMaxLevels = new int[512];
    private int[] buildingWorkers = new int[512];
    private float[] buildingProductions = new float[512];
    private int[] buildingMaxWorkers = new int[512];
    private int[] buildingOutputGoods = new int[512];
    private int[] buildingCostIndexes = new int[512];
    private boolean[] buildingSuspended = new boolean[512];
    private int[] buildingOrder = new int[512];
    private int siteCount;
    private int[] siteRegionSlots = new int[64];
    private int[] siteTypes = new int[64];
    private float[] siteProgresses = new float[64];
    private CountryProductionPolicyView productionPolicy;

    public RegionsBuildingsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.levelsQueued = new LongIntMap();
        this.regionSlots = new LongIntMap();
        this.regionSlots.setDefaultValue(-1);
        this.constructionSitesSystem = this.ecsWorld.system("RegionsBuildingsSitesRequest")
            .kind(0)
            .with(ConstructionSite.class)
            .iter(this::countSites);
        this.provincesSystem = this.ecsWorld.system("RegionsBuildingsProvincesRequest")
            .kind(0)
            .with(Province.class)
            .with(ResourceGathering.class).optional()
            .iter(this::collectRegions);
        this.regionInstancesSystem = this.ecsWorld.system("RegionsBuildingsInstancesRequest")
            .kind(0)
            .with(RegionInstance.class)
            .with(RegionDemographics.class)
            .with(RegionArtisans.class).optional()
            .iter(this::collectRegionInstances);
        this.buildingsSystem = this.ecsWorld.system("RegionsBuildingsBuildingsRequest")
            .kind(0)
            .with(Building.class)
            .iter(this::collectBuildings);
    }

    @Override
    protected boolean fill(RequestParams params, RegionsBuildings response) {
        response.clear();
        this.countryId = this.state.playerCountryId();
        if (this.countryId == 0) {
            return false;
        }
        this.levelsQueued.clear();
        this.regionSlots.clear();
        this.regionCount = 0;
        this.buildingCount = 0;
        this.siteCount = 0;
        this.productionPolicy = this.ecsWorld.obtainEntityView(this.countryId).getView(CountryProductionPolicy.class);
        this.provincesSystem.run();
        this.regionInstancesSystem.run();
        this.constructionSitesSystem.run();
        this.buildingsSystem.run();

        for (int slot = 0; slot < this.regionCount; slot++) {
            this.regionBuildingCounts[slot] = 0;
            this.regionWorkers[slot] = 0;
        }
        for (int building = 0; building < this.buildingCount; building++) {
            int slot = this.buildingRegionSlots[building];
            this.regionBuildingCounts[slot]++;
            this.regionWorkers[slot] += this.buildingWorkers[building];
        }
        int start = 0;
        for (int slot = 0; slot < this.regionCount; slot++) {
            this.regionBuildingStarts[slot] = start;
            start += this.regionBuildingCounts[slot];
            this.regionBuildingCounts[slot] = 0;
        }
        for (int building = 0; building < this.buildingCount; building++) {
            int slot = this.buildingRegionSlots[building];
            this.buildingOrder[this.regionBuildingStarts[slot] + this.regionBuildingCounts[slot]] = building;
            this.regionBuildingCounts[slot]++;
        }
        for (int slot = 0; slot < this.regionCount; slot++) {
            this.sortBuildingsById(this.regionBuildingStarts[slot], this.regionBuildingCounts[slot]);
        }

        this.computeDevelopmentIndexes();

        int option = params.option();
        SortType sortType = option >= 0 && option < SORT_TYPES.length ? SORT_TYPES[option] : SortType.DEFAULT;
        for (int slot = 0; slot < this.regionCount; slot++) {
            this.regionOrder[slot] = slot;
        }
        this.sortRegions(sortType);

        for (int position = 0; position < this.regionCount; position++) {
            int slot = this.regionOrder[position];
            int population = this.regionPopulations[slot];
            int workers = this.regionWorkers[slot];
            int workerRatio = population > 0 ? (int) ((workers * 100.0f) / population) : 0;
            response.addRegion(this.catalog.regions().indexOf(this.regionIds[slot]), population, workers, workerRatio, this.regionDevelopmentIndexes[slot]);
            int first = this.regionBuildingStarts[slot];
            for (int i = 0; i < this.regionBuildingCounts[slot]; i++) {
                int building = this.buildingOrder[first + i];
                long buildingId = this.buildingIds[building];
                response.addBuilding(buildingId, this.buildingTypes[building], this.buildingSizes[building], this.buildingMaxLevels[building], this.buildingWorkers[building], this.buildingProductions[building], this.levelsQueued.get(buildingId), this.buildingSuspended[building], this.buildingMaxWorkers[building], this.buildingOutputGoods[building]);
            }
            for (int site = 0; site < this.siteCount; site++) {
                if (this.siteRegionSlots[site] == slot) {
                    response.addSite(this.siteTypes[site], this.siteProgresses[site]);
                }
            }
        }
        return true;
    }

    private void countSites(Iter iter) {
        Field<ConstructionSite> siteField = iter.field(ConstructionSite.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ConstructionSiteView site = siteField.getMutView(i);
            if (site.buildingId() != 0) {
                this.levelsQueued.getAndIncrement(site.buildingId(), 0, 1);
            } else if (site.countryId() == this.countryId) {
                this.collectNewBuildingSite(site);
            }
        }
    }

    private void collectNewBuildingSite(ConstructionSiteView site) {
        int type = this.catalog.buildingTypes().indexOf(site.buildingTypeId());
        if (type < 0 || this.catalog.buildingTypeKind(type) != Catalog.ECONOMY_BUILDING) {
            return;
        }
        long regionId = this.ecsWorld.obtainEntityView(site.regionInstanceId()).<RegionInstanceView>getView(RegionInstance.class).regionId();
        int slot = this.regionSlots.get(regionId);
        if (slot < 0) {
            return;
        }
        EconomyBuildingTypeView buildingType = this.ecsWorld.obtainEntityView(site.buildingTypeId()).getView(EconomyBuildingType.class);
        float goodsTotal = 0f;
        float goodsLeft = 0f;
        for (int k = 0; k < site.goodIndexesLength(); k++) {
            if (site.goodIndexes(k) < 0) {
                break;
            }
            goodsTotal += buildingType.goodCostAmounts(k);
            goodsLeft += site.goodsLeft(k);
        }
        float timeProgress = 1f - (float) site.daysLeft() / ConstructionUtils.duration(buildingType.time(), this.productionPolicy);
        float goodsProgress = goodsTotal > 0f ? 1f - goodsLeft / goodsTotal : 1f;
        int position = this.siteCount++;
        this.siteRegionSlots = Columns.fit(this.siteRegionSlots, this.siteCount);
        this.siteTypes = Columns.fit(this.siteTypes, this.siteCount);
        this.siteProgresses = Columns.fit(this.siteProgresses, this.siteCount);
        this.siteRegionSlots[position] = slot;
        this.siteTypes[position] = type;
        this.siteProgresses[position] = Math.clamp(Math.min(timeProgress, goodsProgress), 0f, 1f);
    }

    private void collectRegions(Iter iter) {
        Field<Province> provinceField = iter.field(Province.class, 0);
        boolean gathering = iter.isSet(1);
        Field<ResourceGathering> resourceGatheringField = gathering ? iter.field(ResourceGathering.class, 1) : null;
        float[] civilianGoodCosts = this.ecsConstants.civilianGoodCosts();
        for (int i = 0; i < iter.count(); i++) {
            ProvinceView province = provinceField.getMutView(i);
            if (province.ownerId() != this.countryId) {
                continue;
            }
            long regionId = province.regionId();
            int slot = this.regionSlots.get(regionId);
            if (slot < 0) {
                slot = this.regionCount++;
                this.fitRegions(this.regionCount);
                this.regionSlots.put(regionId, slot);
                this.regionIds[slot] = regionId;
                this.regionPopulations[slot] = 0;
                this.regionOutputs[slot] = 0f;
                this.regionLiteracies[slot] = 0f;
                this.regionAdults[slot] = 0L;
            }
            this.regionPopulations[slot] += province.adultsAmount();
            if (gathering) {
                ResourceGatheringView resourceGathering = resourceGatheringField.getMutView(i);
                this.regionOutputs[slot] += resourceGathering.production() * civilianGoodCosts[resourceGathering.goodIndex()];
            }
        }
    }

    private void collectRegionInstances(Iter iter) {
        Field<RegionInstance> regionInstanceField = iter.field(RegionInstance.class, 0);
        Field<RegionDemographics> regionDemographicsField = iter.field(RegionDemographics.class, 1);
        boolean crafting = iter.isSet(2);
        Field<RegionArtisans> regionArtisansField = crafting ? iter.field(RegionArtisans.class, 2) : null;
        GlobalArtisanCraftsView crafts = ArtisanUtils.crafts(iter.stage(), this.ecsConstants);
        float[] civilianGoodCosts = this.ecsConstants.civilianGoodCosts();
        for (int i = 0; i < iter.count(); i++) {
            RegionInstanceView regionInstance = regionInstanceField.getMutView(i);
            if (regionInstance.ownerId() != this.countryId) {
                continue;
            }
            int slot = this.regionSlots.get(regionInstance.regionId());
            if (slot < 0) {
                continue;
            }
            RegionDemographicsView regionDemographics = regionDemographicsField.getMutView(i);
            this.regionLiteracies[slot] += regionDemographics.literacy();
            this.regionAdults[slot] += regionDemographics.totalAdults();
            if (!crafting) {
                continue;
            }
            RegionArtisansView regionArtisans = regionArtisansField.getMutView(i);
            for (int craft = 0; craft < crafts.count(); craft++) {
                EconomyBuildingTypeView buildingType = this.ecsWorld.obtainEntityView(crafts.buildingTypeIds(craft)).getView(EconomyBuildingType.class);
                this.regionOutputs[slot] += regionArtisans.production(craft) * civilianGoodCosts[buildingType.goodOutputIndex()];
            }
        }
    }

    private void computeDevelopmentIndexes() {
        float[] civilianGoodCosts = this.ecsConstants.civilianGoodCosts();
        for (int building = 0; building < this.buildingCount; building++) {
            if (this.buildingOutputGoods[building] >= 0) {
                this.regionOutputs[this.buildingRegionSlots[building]] += this.buildingProductions[building] * civilianGoodCosts[this.buildingCostIndexes[building]];
            }
        }
        double countryOutput = 0.0;
        long countryAdults = 0L;
        for (int slot = 0; slot < this.regionCount; slot++) {
            countryOutput += this.regionOutputs[slot];
            countryAdults += this.regionAdults[slot];
        }
        float countryRatio = this.ecsWorld.obtainEntityView(this.countryId).<CountryDevelopmentView>getView(CountryDevelopment.class).outputRatio();
        for (int slot = 0; slot < this.regionCount; slot++) {
            long adults = this.regionAdults[slot];
            if (adults <= 0L) {
                this.regionDevelopmentIndexes[slot] = 0;
                continue;
            }
            double outputRatio = countryOutput > 0.0 ? countryRatio * (this.regionOutputs[slot] / adults) / (countryOutput / countryAdults) : 0.0;
            float literacy = Math.clamp(this.regionLiteracies[slot] / adults, 0f, 1f);
            this.regionDevelopmentIndexes[slot] = Math.round(ResearchUtils.developmentIndex(ResearchUtils.outputPosition(outputRatio), literacy) * 100f);
        }
    }

    private void collectBuildings(Iter iter) {
        Field<Building> buildingField = iter.field(Building.class, 0);
        long suspendedTag = this.ecsConstants.suspended();
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            long parentId = building.parentId();
            if (parentId == 0) {
                continue;
            }
            EntityView parent = this.ecsWorld.obtainEntityView(parentId);
            if (!parent.has(RegionInstance.class)) {
                continue;
            }
            RegionInstanceView regionInstance = parent.getMutView(RegionInstance.class);
            if (regionInstance.ownerId() != this.countryId) {
                continue;
            }
            int slot = this.regionSlots.get(regionInstance.regionId());
            if (slot < 0) {
                continue;
            }
            long buildingId = iter.entity(i);
            EntityView buildingEntity = this.ecsWorld.obtainEntityView(buildingId);
            long typeId = buildingEntity.target(Flecs.IsA, 0);
            int typeIndex = this.catalog.buildingTypes().indexOf(typeId);
            if (typeIndex < 0 || this.catalog.buildingTypeKind(typeIndex) != Catalog.ECONOMY_BUILDING) {
                continue;
            }
            int position = this.buildingCount++;
            this.fitBuildings(this.buildingCount);
            EconomyBuildingView economyBuilding = buildingEntity.getMutView(EconomyBuilding.class);
            this.buildingRegionSlots[position] = slot;
            this.buildingIds[position] = buildingId;
            this.buildingTypes[position] = typeIndex;
            this.buildingSizes[position] = building.size();
            this.buildingWorkers[position] = economyBuilding.primaryWorkerAmount() + economyBuilding.secondaryWorkerAmount();
            this.buildingProductions[position] = economyBuilding.production();
            this.buildingSuspended[position] = buildingEntity.has(suspendedTag) || economyBuilding.suspended();
            EconomyBuildingTypeView buildingType = this.ecsWorld.obtainEntityView(typeId).getView(EconomyBuildingType.class);
            this.buildingMaxLevels[position] = buildingType.maxLevel();
            this.buildingMaxWorkers[position] = building.size() * buildingType.workforce();
            long outputGoodId = buildingType.goodOutputId();
            this.buildingCostIndexes[position] = buildingType.goodOutputIndex();
            this.buildingOutputGoods[position] = outputGoodId == 0 ? -1 : this.catalog.goods().indexOf(outputGoodId);
        }
    }

    private void sortBuildingsById(int first, int count) {
        for (int i = first + 1; i < first + count; i++) {
            int building = this.buildingOrder[i];
            long id = this.buildingIds[building];
            int j = i - 1;
            while (j >= first && this.buildingIds[this.buildingOrder[j]] > id) {
                this.buildingOrder[j + 1] = this.buildingOrder[j];
                j--;
            }
            this.buildingOrder[j + 1] = building;
        }
    }

    private void sortRegions(SortType sortType) {
        if (sortType == SortType.DEFAULT) {
            return;
        }
        for (int i = 1; i < this.regionCount; i++) {
            int slot = this.regionOrder[i];
            int key = this.regionKey(slot, sortType);
            int j = i - 1;
            while (j >= 0 && this.regionKey(this.regionOrder[j], sortType) < key) {
                this.regionOrder[j + 1] = this.regionOrder[j];
                j--;
            }
            this.regionOrder[j + 1] = slot;
        }
    }

    private int regionKey(int slot, SortType sortType) {
        return switch (sortType) {
            case DEVELOPPEMENT_INDEX -> this.regionDevelopmentIndexes[slot];
            case POPULATION -> this.regionPopulations[slot];
            default -> this.regionWorkers[slot];
        };
    }

    private void fitRegions(int size) {
        this.regionIds = Columns.fit(this.regionIds, size);
        this.regionPopulations = Columns.fit(this.regionPopulations, size);
        this.regionWorkers = Columns.fit(this.regionWorkers, size);
        this.regionOrder = Columns.fit(this.regionOrder, size);
        this.regionOutputs = Columns.fit(this.regionOutputs, size);
        this.regionLiteracies = Columns.fit(this.regionLiteracies, size);
        this.regionAdults = Columns.fit(this.regionAdults, size);
        this.regionDevelopmentIndexes = Columns.fit(this.regionDevelopmentIndexes, size);
        this.regionBuildingCounts = Columns.fit(this.regionBuildingCounts, size);
        this.regionBuildingStarts = Columns.fit(this.regionBuildingStarts, size);
    }

    private void fitBuildings(int size) {
        this.buildingRegionSlots = Columns.fit(this.buildingRegionSlots, size);
        this.buildingIds = Columns.fit(this.buildingIds, size);
        this.buildingTypes = Columns.fit(this.buildingTypes, size);
        this.buildingSizes = Columns.fit(this.buildingSizes, size);
        this.buildingMaxLevels = Columns.fit(this.buildingMaxLevels, size);
        this.buildingWorkers = Columns.fit(this.buildingWorkers, size);
        this.buildingProductions = Columns.fit(this.buildingProductions, size);
        this.buildingSuspended = Columns.fit(this.buildingSuspended, size);
        this.buildingMaxWorkers = Columns.fit(this.buildingMaxWorkers, size);
        this.buildingOutputGoods = Columns.fit(this.buildingOutputGoods, size);
        this.buildingCostIndexes = Columns.fit(this.buildingCostIndexes, size);
        this.buildingOrder = Columns.fit(this.buildingOrder, size);
    }
}
