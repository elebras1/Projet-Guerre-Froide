package com.populaire.projetguerrefroide.loader;

import com.badlogic.gdx.graphics.Pixmap;
import com.github.tommyettinger.ds.*;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.component.Demographics;
import com.populaire.projetguerrefroide.dao.csv.ProvinceDefinitionCsv;
import com.populaire.projetguerrefroide.dao.json.*;
import com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils;
import com.populaire.projetguerrefroide.system.territory.TerritoryUtils;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Entity;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import java.util.List;
import java.util.Map;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class MapLoader {
    private final WorldLoadingContext context;
    private final World ecsWorld;
    private final EcsConstants ecsConstants;
    private int terrainCount;
    private int landProvinceCount;
    private int mapWidth;

    public MapLoader(WorldLoadingContext context) {
        this.context = context;
        this.ecsWorld = context.ecsWorld();
        this.ecsConstants = context.ecsConstants();
    }

    public void loadTerrains(Map<String, TerrainJson> terrains) {
        try {
            for(var terrainEntry : terrains.entrySet()) {
                TerrainJson terrain = terrainEntry.getValue();
                byte movementCost = (byte) terrain.movementCost();
                byte humidity = (byte) terrain.humidity();
                byte temperature = (byte) terrain.temperature();
                byte precipitation = (byte) terrain.precipitation();
                int color = this.context.parseColor(terrain.color());

                long entityTerrainId = this.ecsWorld.entity(terrainEntry.getKey());
                EntityView entityTerrain = this.ecsWorld.obtainEntityView(entityTerrainId);
                entityTerrain.set(new Terrain(movementCost, temperature, humidity, precipitation, color, this.terrainCount++));
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public ProvinceBuildings loadProvinces(Map<String, ProvinceJson> provinces, Map<String, PopulationTemplateJson> populationTemplatesJson) {
        IntObjectMap<LongIntOrderedMap> regionBuildingsByProvince = new IntObjectMap<>(396, 1f);
        IntObjectMap<LongIntMap> regionBuildingModes = new IntObjectMap<>(396, 1f);
        Map<String, PopulationTemplate> populationTemplates = new ObjectObjectMap<>();
        for(var populationTemplateEntry : populationTemplatesJson.entrySet()) {
            double[] ratios = populationTemplateEntry.getValue().value();
            populationTemplates.put(populationTemplateEntry.getKey(), new PopulationTemplate((float) ratios[0], (float) ratios[1], (float) ratios[2]));
        }
        try {
            for (Map.Entry<String, ProvinceJson> provinceEntry : provinces.entrySet()) {
                int provinceId = Integer.parseInt(provinceEntry.getKey());
                this.loadProvince(provinceEntry.getValue(), provinceId, regionBuildingsByProvince, regionBuildingModes, populationTemplates);
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
        return new ProvinceBuildings(regionBuildingsByProvince, regionBuildingModes);
    }

    private void loadProvince(ProvinceJson provinceJson, int provinceNameId, IntObjectMap<LongIntOrderedMap> regionBuildingsByProvince, IntObjectMap<LongIntMap> regionBuildingModes, Map<String, PopulationTemplate> populationTemplates) {
        try {

            long provinceId = this.ecsWorld.entity(String.valueOf(provinceNameId));
            Entity province = this.ecsWorld.obtainEntity(provinceId);

            long[] coreIds = new long[MAX_PROVINCE_CORES];
            int i = 0;
            for(String countryCore : provinceJson.addCore()) {
                coreIds[i] = this.ecsWorld.lookup(countryCore);
                i++;
            }

            long countryOwnerId = this.ecsWorld.lookup(provinceJson.owner());
            long countryControllerId = this.ecsWorld.lookup(provinceJson.controller());
            long terrainId = this.ecsWorld.lookup(provinceJson.terrain());

            PopulationTotalJson population = provinceJson.populationTotal();
            int amount = (int) population.amount();
            PopulationTemplate populationTemplate = populationTemplates.get(String.valueOf(population.template()));
            int childrenAmount = (int) (amount * populationTemplate.childrenRatio());
            int adultsAmount = (int) (amount * populationTemplate.adultsRatio());
            int seniorsAmount = (int) (amount * populationTemplate.seniorsRatio());

            int popsAmount = this.parsePopulation(countryOwnerId, provinceId, population.populations(), adultsAmount);
            float childrenPerAdult = populationTemplate.adultsRatio() > 0f ? populationTemplate.childrenRatio() / populationTemplate.adultsRatio() : 0f;
            Pair<long[], int[]> cultures = this.parseDistribution(population.cultures(), adultsAmount, CULTURE_COUNT);
            Pair<long[], int[]> religions = this.parseDistribution(population.religions(), adultsAmount, RELIGION_COUNT);

            if(provinceJson.economyBuildings() != null) {
                LongIntOrderedMap buildings = new LongIntOrderedMap();
                LongIntMap buildingModes = new LongIntMap();
                for(ProvinceBuildingJson buildingJson : provinceJson.economyBuildings()) {
                    long buildingTypeId = this.ecsWorld.lookup(buildingJson.name());
                    buildings.put(buildingTypeId, (int) buildingJson.size());
                    if("advanced".equals(buildingJson.inputMode())) {
                        buildingModes.put(buildingTypeId, 1);
                    }
                }
                regionBuildingsByProvince.put(provinceNameId, buildings);
                regionBuildingModes.put(provinceNameId, buildingModes);
            }

            if(provinceJson.good() != null) {
                String goodNameId = provinceJson.good();
                long goodId = this.ecsWorld.lookup(goodNameId);
                long rgoTypeId = this.ecsWorld.lookup("rgo_" + goodNameId);
                province.add(this.ecsConstants.rgoType(), rgoTypeId);
                float potential = provinceJson.goodPotential() != null ? provinceJson.goodPotential() : 0f;
                province.set(new ResourceGathering(goodId, this.context.getGoodIndex(goodId), 1f, 0f, 0f, potential, 0f, 0f, 0, 0, 0, 0f, 0f, 0f, 0f, 0d, 0, 0f, 1f, 0f, 0f, 0f, 0, 1f, 0f, new float[MAX_RGO_MODE_INPUTS], 0, 1f, 0f, 0f, 0f, 0f));
            }

            if(provinceJson.buildings() != null) {
                for(ProvinceBuildingJson buildingJson : provinceJson.buildings()) {
                    long buildingTypeId = this.ecsWorld.lookup(buildingJson.name());
                    EntityView building = this.ecsWorld.obtainEntityView(this.ecsWorld.entity());
                    building.isA(buildingTypeId);
                    building.set(new Building(provinceId, countryOwnerId, (int) buildingJson.size()));
                    building.set(new DevelopmentBuilding(0f));
                }
            }

            province.set(new ProvinceInfrastructure(0f));
            province.set(new ProvinceMilitary(0f, 0, provinceNameId, 0L, 0));
            province.set(new Routes(this.landProvinceCount++, 0, 0, new long[MAX_ROUTES], new int[MAX_ROUTES], new float[MAX_ROUTES], new long[MAX_ROUTES], false));
            province.set(new Province(coreIds, countryOwnerId, countryControllerId, terrainId, 0, 0, 0, childrenAmount, popsAmount, seniorsAmount, cultures.first(), cultures.second(), religions.first(), religions.second()));
            province.set(new ProvinceDemography(childrenPerAdult, 0f, 0f, 0f, 0f));
            province.set(new Demographics(0, 0, 0, 0f, 0f, 0f, 0f, 0f, 0f, new int[POP_TYPE_COUNT], new int[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], 0, 0, 0));
            province.set(new PopulationTransfer(new int[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT]));
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private int parsePopulation(long countryId, long provinceId, Map<String, Double> distribution, int adultsAmount) {
        int popsAmount = 0;
        for(var distributionEntry : distribution.entrySet()) {
            float percentage = distributionEntry.getValue().floatValue();
            int amount = (int) (adultsAmount * percentage);
            popsAmount += amount;
            long typeId = this.ecsWorld.lookup(distributionEntry.getKey());
            long popId = this.ecsWorld.entity();
            EntityView pop = this.ecsWorld.obtainEntityView(popId);
            pop.isA(typeId);
            pop.set(new Population(countryId, provinceId, 0, amount, 0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f));
            pop.set(new PopulationIdeology(new float[IDEOLOGY_COUNT]));
        }
        for (long typeId : this.context.populationTypeIds()) {
            if (typeId != 0 && !distribution.containsKey(this.ecsWorld.obtainEntity(typeId).name())) {
                EntityView pop = this.ecsWorld.obtainEntityView(this.ecsWorld.entity());
                pop.isA(typeId);
                pop.set(new Population(countryId, provinceId, 0, 0, 0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f));
                pop.set(new PopulationIdeology(new float[IDEOLOGY_COUNT]));
            }
        }
        return popsAmount;
    }

    private Pair<long[], int[]> parseDistribution(Map<String, Double> distribution, int adultsAmount, int length) {
        long[] ids = new long[length];
        int[] amounts = new int[length];
        int i = 0;
        for(var distributionEntry : distribution.entrySet()) {
            float percentage = distributionEntry.getValue().floatValue();
            ids[i] = this.ecsWorld.lookup(distributionEntry.getKey());
            amounts[i] = (int) (adultsAmount * percentage);
            i++;
        }

        return new Pair<>(ids, amounts);
    }

    public void loadRegions(Map<String, int[]> regions, ProvinceBuildings provinceBuildings) {
        IntObjectMap<LongIntOrderedMap> regionBuildingsByProvince = provinceBuildings.buildings();
        IntObjectMap<LongIntMap> regionBuildingModes = provinceBuildings.modes();
        try {
            for(var regionEntry : regions.entrySet()) {
                String regionId = regionEntry.getKey();
                long regionEntityId = this.ecsWorld.entity(regionId);
                EntityView region = this.ecsWorld.obtainEntityView(regionEntityId);
                region.add(this.ecsConstants.regionTag());
                region.set(new RegionGuerrilla(new float[IDEOLOGY_COUNT], 0L, 0L, false, 0L, 0L, 0L, 0f, 0f));
                for(int provinceId : regionEntry.getValue()) {
                    long provinceEntityId = this.ecsWorld.lookup(String.valueOf(provinceId));
                    EntityView province = provinceEntityId != 0 ? this.ecsWorld.obtainEntityView(provinceEntityId) : null;
                    if(provinceEntityId != 0 && province.has(Province.class)) {
                        ProvinceMutView provinceData = province.getMutView(Province.class);
                        long regionInstanceId = TerritoryUtils.regionInstance(this.ecsWorld, regionEntityId, provinceData.ownerId());
                        provinceData.regionId(regionEntityId).regionInstanceId(regionInstanceId);
                        LongIntOrderedMap regionBuildingIds = regionBuildingsByProvince.get(provinceId);
                        if(regionBuildingIds != null) {
                            LongIntMap regionBuildingModesById = regionBuildingModes.get(provinceId);
                            for(var buildingEntry : regionBuildingIds) {
                                long buildingTypeId = buildingEntry.key;
                                int size = buildingEntry.value;
                                EntityView building = this.ecsWorld.obtainEntityView(this.ecsWorld.entity());
                                EntityView buildingType = this.ecsWorld.obtainEntityView(buildingTypeId);
                                building.isA(buildingTypeId);
                                building.set(new Building(regionInstanceId, provinceData.ownerId(), size));
                                if(buildingType.has(EconomyBuildingType.class)) {
                                    EconomyBuildingTypeView buildingTypeData = buildingType.getMutView(EconomyBuildingType.class);
                                    boolean advancedRecipe = regionBuildingModesById != null && regionBuildingModesById.get(buildingTypeId) == 1 && buildingTypeData.advancedGoodInputIndexes(0) >= 0;
                                    building.set(EconomyBuildingUtils.newEconomyBuilding(buildingTypeData, advancedRecipe, 0, 1f, 0f));
                                } else if (buildingType.has(SpecialBuildingType.class)) {
                                    building.set(new SpecialBuilding(0f, 0f));
                                }
                            }
                        }
                    } else {
                        provinceEntityId = this.ecsWorld.entity(String.valueOf(provinceId));
                        province = this.ecsWorld.obtainEntityView(provinceEntityId);
                        province.add(this.ecsConstants.seaProvinceTag());
                    }
                }
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadSeaZones(SeaZonesJson seaZones) {
        int index = 0;
        for (Map.Entry<String, SeaZoneJson> seaZone : seaZones.zones().entrySet()) {
            long seaZoneId = this.ecsWorld.entity(seaZone.getKey());
            this.ecsWorld.obtainEntityView(seaZoneId).add(this.ecsConstants.seaZoneTag());
            this.ecsWorld.obtainEntityView(seaZoneId).set(new SeaZone(index++, (float) (seaZone.getValue().area() * SEA_ZONE_AREA_UNIT)));
            for (int provinceId : seaZone.getValue().provinces()) {
                this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(String.valueOf(provinceId))).set(new SeaZoneMember(seaZoneId));
            }
        }
        for (int provinceId : seaZones.canals()) {
            this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(String.valueOf(provinceId))).add(this.ecsConstants.seaCanalTag());
        }
    }

    public IntLongMap loadProvinceDefinitions(List<ProvinceDefinitionCsv> definitions) {
        IntLongMap provinces = new IntLongMap(15000, 1f);
        try {
            for (ProvinceDefinitionCsv definition : definitions) {
                long provinceEntityId = this.ecsWorld.lookup(String.valueOf(definition.id()));
                EntityView provinceEntity = this.ecsWorld.obtainEntityView(provinceEntityId);
                int alpha = 255;

                int color =  (definition.red() << 24) | (definition.green() << 16) | (definition.blue() << 8) | alpha;
                provinceEntity.set(new Color(color));
                if (provinceEntity.has(Province.class)) {
                    provinces.put(color, provinceEntityId);
                }
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
        return provinces;
    }

    public Borders loadBorders(Pixmap provincesPixmap, IntLongMap provinces) {

        IntList xyValues = new IntList();
        LongObjectOrderedMap<IntList> temporaryGroups = new LongObjectOrderedMap<>();

        int height = provincesPixmap.getHeight();
        int width = provincesPixmap.getWidth();
        this.mapWidth = width;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = provincesPixmap.getPixel(x, y);
                long provinceEntityId = provinces.get(color);

                if (provinceEntityId != 0 && isBorderPixel(provincesPixmap, x, y, color, width, height)) {
                    IntList group = temporaryGroups.get(provinceEntityId);
                    if (group == null) {
                        group = new IntList();
                        temporaryGroups.put(provinceEntityId, group);
                    }
                    group.add(x);
                    group.add(y);
                }
            }
        }

        for (LongObjectMap.Entry<IntList> entry : temporaryGroups.entrySet()) {
            IntList coords = entry.value;
            int startIndex = xyValues.size();
            xyValues.addAll(coords);
            int endIndex = xyValues.size();
            EntityView provinceEntity = this.ecsWorld.obtainEntityView(entry.key);
            provinceEntity.set(new Border(startIndex, endIndex));
        }
        provincesPixmap.dispose();
        return new Borders(xyValues.shrink());
    }

    private boolean isBorderPixel(Pixmap pixmap, int x, int y, int color, int w, int h) {
        if (x + 1 < w && pixmap.getPixel(x + 1, y) != color) {
            return true;
        }
        if (x > 0 && pixmap.getPixel(x - 1, y) != color) {
            return true;
        }
        if (y + 1 < h && pixmap.getPixel(x, y + 1) != color) {
            return true;
        }
        return y > 0 && pixmap.getPixel(x, y - 1) != color;
    }

    public void loadContinents(Map<String, int[]> continents) {
        try {
            for(var continentEntry : continents.entrySet()) {
                long continentId = this.ecsWorld.entity(continentEntry.getKey());
                this.ecsWorld.obtainEntity(continentId).add(this.ecsConstants.continentTag());
                for(int provinceId : continentEntry.getValue()) {
                    long provinceEntityId = this.ecsWorld.lookup(String.valueOf(provinceId));
                    EntityView province = this.ecsWorld.obtainEntityView(provinceEntityId);
                    ProvinceMutView provinceData = province.getMutView(Province.class);
                    provinceData.continentId(continentId);
                }
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadAdjacencies(Map<String, int[]> adjacencies) {
        try {
            for(var provinceEntry : adjacencies.entrySet()) {
                long provinceEntityId = this.ecsWorld.lookup(String.valueOf(Integer.parseInt(provinceEntry.getKey())));
                EntityView provinceEntity = this.ecsWorld.obtainEntityView(provinceEntityId);
                long[] adjacencyIds = new long[MAX_ADJACENCIES];
                int i = 0;
                for(int adjacencyId : provinceEntry.getValue()) {
                    adjacencyIds[i] = this.ecsWorld.lookup(String.valueOf(adjacencyId));
                    i++;
                }
                provinceEntity.set(new Adjacencies(adjacencyIds));
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadPositions(Map<String, Map<String, PositionJson>> positions) {
        try {
            for(var provinceEntry : positions.entrySet()) {
                int provinceId = Integer.parseInt(provinceEntry.getKey());
                long provinceEntityId = this.ecsWorld.lookup(String.valueOf(provinceId));
                for(var positionEntry : provinceEntry.getValue().entrySet()) {
                    PositionJson position = positionEntry.getValue();
                    long positionEntityId = this.ecsWorld.entity("province_" + provinceId + "_pos_" + positionEntry.getKey());
                    EntityView positionEntity = this.ecsWorld.obtainEntityView(positionEntityId);
                    positionEntity.set(new Position((int) position.x(), (int) position.y(), provinceEntityId));
                }
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadRoutes(List<StraitJson> straits) {
        IntObjectMap<IntList> straitsByProvince = new IntObjectMap<>();
        for (StraitJson strait : straits) {
            this.addStrait(straitsByProvince, strait.from(), strait.to(), strait.through());
            this.addStrait(straitsByProvince, strait.to(), strait.from(), strait.through());
        }
        Query query = this.ecsWorld.query().with(Routes.class).with(Adjacencies.class).build();
        LongList provinceIds = new LongList();
        query.each((long provinceId) -> {
            this.loadRoute(provinceId, straitsByProvince);
            provinceIds.add(provinceId);
        });
        query.destruct();
        this.loadLandmasses(provinceIds);
        this.loadSeaRoutes(provinceIds);
    }

    private void loadSeaRoutes(LongList landIds) {
        Query query = this.ecsWorld.query().with(this.ecsConstants.seaProvinceTag()).with(Adjacencies.class).build();
        LongList seaIds = new LongList();
        query.each((long provinceId) -> seaIds.add(provinceId));
        query.destruct();
        LongIntMap indexes = new LongIntMap();
        for (int p = 0; p < landIds.size(); p++) {
            indexes.put(landIds.get(p), this.ecsWorld.obtainEntityView(landIds.get(p)).<RoutesView>getView(Routes.class).index());
        }
        for (int s = 0; s < seaIds.size(); s++) {
            indexes.put(seaIds.get(s), landIds.size() + s);
        }
        for (int s = 0; s < seaIds.size(); s++) {
            this.loadSeaRoute(seaIds.get(s), indexes, false);
        }
        for (int p = 0; p < landIds.size(); p++) {
            if (this.ecsWorld.obtainEntityView(landIds.get(p)).<RoutesView>getView(Routes.class).coastal()) {
                this.loadSeaRoute(landIds.get(p), indexes, true);
            }
        }
    }

    private void loadSeaRoute(long provinceId, LongIntMap indexes, boolean land) {
        AdjacenciesView adjacencies = this.ecsWorld.obtainEntityView(provinceId).getView(Adjacencies.class);
        long[] neighborIds = new long[MAX_ADJACENCIES];
        int[] neighborIndexes = new int[MAX_ADJACENCIES];
        float[] distances = new float[MAX_ADJACENCIES];
        int count = 0;
        double[] origin = this.spherePosition(this.ecsWorld.obtainEntityView(provinceId).name());
        for (int i = 0; i < adjacencies.provinceIdsLength(); i++) {
            long neighborId = adjacencies.provinceIds(i);
            if (neighborId == 0 || neighborId == provinceId || !indexes.containsKey(neighborId)) {
                continue;
            }
            EntityView neighbor = this.ecsWorld.obtainEntityView(neighborId);
            if (land && !neighbor.has(this.ecsConstants.seaProvinceTag())) {
                continue;
            }
            double[] target = this.spherePosition(neighbor.name());
            double dot = Math.clamp(origin[0] * target[0] + origin[1] * target[1] + origin[2] * target[2], -1d, 1d);
            neighborIds[count] = neighborId;
            neighborIndexes[count] = indexes.get(neighborId);
            distances[count] = (float) (Math.acos(dot) * WORLD_CIRCUMFERENCE / (2d * Math.PI));
            count++;
            adjacencies = this.ecsWorld.obtainEntityView(provinceId).getView(Adjacencies.class);
        }
        this.ecsWorld.obtainEntityView(provinceId).set(new SeaRoutes(indexes.get(provinceId), count, neighborIds, neighborIndexes, distances));
    }

    private void loadLandmasses(LongList provinceIds) {
        boolean[] reached = new boolean[provinceIds.size()];
        LongList queue = new LongList();
        int landmass = 0;
        for (int p = 0; p < provinceIds.size(); p++) {
            long startId = provinceIds.get(p);
            int startIndex = this.ecsWorld.obtainEntityView(startId).<RoutesView>getView(Routes.class).index();
            if (reached[startIndex]) {
                continue;
            }
            landmass++;
            reached[startIndex] = true;
            queue.clear();
            queue.add(startId);
            for (int head = 0; head < queue.size(); head++) {
                RoutesMutView routes = this.ecsWorld.obtainEntityView(queue.get(head)).getMutView(Routes.class);
                routes.landmass(landmass);
                for (int k = 0; k < routes.count(); k++) {
                    int next = routes.provinceIndexes(k);
                    if (!reached[next]) {
                        reached[next] = true;
                        queue.add(routes.provinceIds(k));
                    }
                }
            }
        }
    }

    private void addStrait(IntObjectMap<IntList> straitsByProvince, int provinceNameId, int otherNameId, int throughNameId) {
        this.lookupProvince(provinceNameId);
        this.lookupProvince(otherNameId);
        IntList provinceStraits = straitsByProvince.get(provinceNameId);
        if (provinceStraits == null) {
            provinceStraits = new IntList();
            straitsByProvince.put(provinceNameId, provinceStraits);
        }
        provinceStraits.add(otherNameId);
        provinceStraits.add(throughNameId);
    }

    private void loadRoute(long provinceId, IntObjectMap<IntList> straitsByProvince) {
        EntityView province = this.ecsWorld.obtainEntityView(provinceId);
        String name = province.name();
        AdjacenciesView adjacencies = province.getView(Adjacencies.class);
        long[] neighborIds = new long[MAX_ROUTES];
        long[] throughIds = new long[MAX_ROUTES];
        int count = 0;
        boolean coastal = false;
        for (int i = 0; i < adjacencies.provinceIdsLength(); i++) {
            long neighborId = adjacencies.provinceIds(i);
            if (neighborId == 0 || neighborId == provinceId) {
                continue;
            }
            if (this.ecsWorld.obtainEntityView(neighborId).has(Routes.class)) {
                neighborIds[count++] = neighborId;
            } else if (this.ecsWorld.obtainEntityView(neighborId).has(this.ecsConstants.seaProvinceTag())) {
                coastal = true;
            }
        }
        IntList provinceStraits = straitsByProvince.get(Integer.parseInt(name));
        if (provinceStraits != null) {
            for (int i = 0; i < provinceStraits.size(); i += 2) {
                neighborIds[count] = this.lookupProvince(provinceStraits.get(i));
                throughIds[count] = this.ecsWorld.lookup(String.valueOf(provinceStraits.get(i + 1)));
                count++;
            }
        }
        double[] origin = this.spherePosition(name);
        RoutesMutView routes = province.getMutView(Routes.class);
        routes.count(count);
        routes.coastal(coastal);
        for (int k = 0; k < count; k++) {
            EntityView neighbor = this.ecsWorld.obtainEntityView(neighborIds[k]);
            double[] target = this.spherePosition(neighbor.name());
            int neighborIndex = neighbor.<RoutesView>getView(Routes.class).index();
            double dot = Math.clamp(origin[0] * target[0] + origin[1] * target[1] + origin[2] * target[2], -1d, 1d);
            RoutesMutView provinceRoutes = this.ecsWorld.obtainEntityView(provinceId).getMutView(Routes.class);
            provinceRoutes.provinceIds(k, neighborIds[k]);
            provinceRoutes.provinceIndexes(k, neighborIndex);
            provinceRoutes.distances(k, (float) (Math.acos(dot) * WORLD_CIRCUMFERENCE / (2d * Math.PI)));
            provinceRoutes.throughIds(k, throughIds[k]);
        }
    }

    private double[] spherePosition(String provinceName) {
        PositionView position = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup("province_" + provinceName + "_pos_default")).getView(Position.class);
        double degrees = 360d * position.x() / this.mapWidth - 180d;
        double westShift = Math.clamp((degrees - AMERICAS_SHIFT_WEST_START) / (AMERICAS_SHIFT_WEST_END - AMERICAS_SHIFT_WEST_START), 0d, 1d);
        double eastShift = Math.clamp((AMERICAS_SHIFT_EAST_END - degrees) / (AMERICAS_SHIFT_EAST_END - AMERICAS_SHIFT_EAST_START), 0d, 1d);
        double millerY = 2d * Math.PI * (position.y() - MAP_EQUATOR - AMERICAS_SHIFT * westShift * eastShift) / this.mapWidth;
        double latitude = (Math.atan(Math.exp(millerY / 1.25d)) - Math.PI / 4d) / 0.4d;
        double longitude = Math.toRadians(degrees);
        return new double[]{Math.cos(longitude) * Math.cos(latitude), Math.sin(longitude) * Math.cos(latitude), Math.sin(latitude)};
    }

    private long lookupProvince(int provinceNameId) {
        long provinceId = this.ecsWorld.lookup(String.valueOf(provinceNameId));
        if (provinceId == 0 || !this.ecsWorld.obtainEntityView(provinceId).has(Province.class)) {
            throw new IllegalArgumentException("Unknown land province " + provinceNameId);
        }
        return provinceId;
    }
}
