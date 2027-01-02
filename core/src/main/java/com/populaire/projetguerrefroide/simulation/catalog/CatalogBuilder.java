package com.populaire.projetguerrefroide.simulation.catalog;

import com.github.tommyettinger.ds.BooleanList;
import com.github.tommyettinger.ds.FloatList;
import com.github.tommyettinger.ds.IntIntMap;
import com.github.tommyettinger.ds.IntList;
import com.github.tommyettinger.ds.IntLongMap;
import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.ObjectIntMap;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.loader.WorldData;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.catalog.EventTable;
import com.populaire.projetguerrefroide.protocol.catalog.LawTable;
import com.populaire.projetguerrefroide.protocol.catalog.NamedTable;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.system.event.DecisionDefinition;
import com.populaire.projetguerrefroide.system.event.EventDefinition;
import com.populaire.projetguerrefroide.system.event.EventRegistry;
import com.populaire.projetguerrefroide.util.ColorUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;

import java.util.Arrays;
import java.util.List;

public final class CatalogBuilder {
    private static final String POSITION_INFIX = "_pos_";
    private static final String DEFAULT_POSITION = "default";
    private final World ecsWorld;
    private final EcsConstants ecsConstants;
    private final EventRegistry eventRegistry;

    public CatalogBuilder(SimulationContext simulationContext) {
        this.ecsWorld = simulationContext.getEcsWorld();
        this.ecsConstants = simulationContext.getEcsConstants();
        this.eventRegistry = simulationContext.getEventRegistry();
    }

    public Catalog build(WorldData worldData) {
        NamedTable regions = this.buildTagged(this.ecsConstants.regionTag(), true);
        NamedTable seaZones = this.buildTagged(this.ecsConstants.seaZoneTag(), true);
        NamedTable continents = this.buildTagged(this.ecsConstants.continentTag(), false);
        NamedTable countries = this.buildColored(this.ecsWorld.query().with(Country.class).build());
        NamedTable goods = this.buildColored(this.ecsWorld.query().with(Good.class).build());
        NamedTable terrains = this.buildTerrains();
        NamedTable modifiers = this.buildModifiers();
        NamedTable cultures = this.buildTagged(this.ecsConstants.cultureTag(), false);
        NamedTable religions = this.buildTagged(this.ecsConstants.religionTag(), false);
        IntList buildingTypeKinds = new IntList();
        NamedTable buildingTypes = this.buildBuildingTypes(buildingTypeKinds);
        NamedTable unitTypes = this.buildColored(this.ecsWorld.query().with(Unit.class).build());
        NamedTable governments = this.buildGovernments();
        ObjectList<String> ministerImages = new ObjectList<>();
        NamedTable ministers = this.buildMinisters(ministerImages);
        NamedTable ideologies = this.buildIdeologies();
        NamedTable lawGroups = this.buildLawGroups();
        IntList lawGroupIndexes = new IntList();
        NamedTable laws = this.buildLaws(lawGroups, lawGroupIndexes);
        LawTable lawTable = this.buildLawTable(lawGroups, laws, lawGroupIndexes.toArray(), ideologies.size());
        ProvinceTable provinces = this.buildProvinces(regions, seaZones, terrains, goods, buildingTypes);
        return new Catalog(provinces, regions, seaZones, this.buildSeaZoneByColor(seaZones), continents, countries, goods, buildingTypes, buildingTypeKinds.toArray(), unitTypes, terrains, modifiers, cultures, religions, governments, ministers, ministerImages.toArray(new String[0]), ideologies, lawGroups, laws, lawTable, this.buildEvents(), worldData.borders().pixels(),
            this.ecsWorld.obtainEntityView(this.ecsConstants.rebels()).<ColorView>getView(Color.class).value());
    }

    private EventTable buildEvents() {
        List<EventDefinition> events = this.eventRegistry.events();
        int eventCount = events.size();
        long[] eventIds = new long[eventCount];
        String[] titles = new String[eventCount];
        String[] descriptions = new String[eventCount];
        String[] pictures = new String[eventCount];
        boolean[] major = new boolean[eventCount];
        String[][] optionNames = new String[eventCount][];
        boolean[][] optionHistorical = new boolean[eventCount][];
        int[][] optionPendingEffects = new int[eventCount][];
        for (int e = 0; e < eventCount; e++) {
            EventDefinition event = events.get(e);
            eventIds[e] = event.entityId();
            titles[e] = event.title();
            descriptions[e] = event.description();
            pictures[e] = event.picture();
            major[e] = event.major();
            int optionCount = event.options().length;
            optionNames[e] = new String[optionCount];
            optionHistorical[e] = new boolean[optionCount];
            optionPendingEffects[e] = new int[optionCount];
            for (int o = 0; o < optionCount; o++) {
                optionNames[e][o] = event.options()[o].name();
                optionHistorical[e][o] = event.options()[o].historical();
                optionPendingEffects[e][o] = event.options()[o].pendingEffects();
            }
        }
        List<DecisionDefinition> decisions = this.eventRegistry.decisions();
        int decisionCount = decisions.size();
        long[] decisionIds = new long[decisionCount];
        String[] decisionNames = new String[decisionCount];
        String[] decisionCategories = new String[decisionCount];
        String[] decisionPictures = new String[decisionCount];
        int[] decisionPendingEffects = new int[decisionCount];
        for (int d = 0; d < decisionCount; d++) {
            DecisionDefinition decision = decisions.get(d);
            decisionIds[d] = decision.entityId();
            decisionNames[d] = decision.name();
            decisionCategories[d] = decision.category();
            decisionPictures[d] = decision.picture();
            decisionPendingEffects[d] = decision.pendingEffects();
        }
        String[] themes = events.stream().map(EventDefinition::theme).distinct().toArray(String[]::new);
        return new EventTable(themes, eventIds, titles, descriptions, pictures, major, optionNames, optionHistorical, optionPendingEffects,
            decisionIds, decisionNames, decisionCategories, decisionPictures, decisionPendingEffects);
    }

    private NamedTable buildTagged(long tag, boolean deterministicColor) {
        NamedTable.Builder builder = new NamedTable.Builder();
        Query query = this.ecsWorld.query().with(tag).build();
        query.each(entityId -> {
            EntityView entity = this.ecsWorld.obtainEntityView(entityId);
            String name = entity.name();
            int color;
            if (deterministicColor) {
                color = ColorUtils.getDeterministicRGBA(name);
            } else {
                color = entity.has(Color.class) ? entity.<ColorMutView>getMutView(Color.class).value() : 0;
            }
            builder.add(entityId, name, color);
        });
        query.destruct();
        return builder.build();
    }

    private IntIntMap buildSeaZoneByColor(NamedTable seaZones) {
        IntIntMap seaZoneByColor = new IntIntMap();
        seaZoneByColor.setDefaultValue(-1);
        Query query = this.ecsWorld.query().with(SeaZoneMember.class).with(Color.class).build();
        query.each(provinceId -> {
            EntityView province = this.ecsWorld.obtainEntityView(provinceId);
            seaZoneByColor.put(province.<ColorView>getView(Color.class).value(), seaZones.indexOf(province.<SeaZoneMemberView>getView(SeaZoneMember.class).zoneId()));
        });
        query.destruct();
        return seaZoneByColor;
    }

    private NamedTable buildColored(Query query) {
        NamedTable.Builder builder = new NamedTable.Builder();
        query.each(entityId -> {
            EntityView entity = this.ecsWorld.obtainEntityView(entityId);
            String name = entity.name();
            int color = entity.has(Color.class) ? entity.<ColorMutView>getMutView(Color.class).value() : 0;
            builder.add(entityId, name, color);
        });
        query.destruct();
        return builder.build();
    }

    private NamedTable buildTerrains() {
        NamedTable.Builder builder = new NamedTable.Builder();
        Query query = this.ecsWorld.query().with(Terrain.class).build();
        query.each(entityId -> {
            EntityView entity = this.ecsWorld.obtainEntityView(entityId);
            String name = entity.name();
            int color = entity.<TerrainMutView>getMutView(Terrain.class).color();
            builder.add(entityId, name, color);
        });
        query.destruct();
        return builder.build();
    }

    private NamedTable buildModifiers() {
        NamedTable.Builder builder = new NamedTable.Builder();
        Query query = this.ecsWorld.query().with(EventModifierType.class).build();
        query.each(entityId -> builder.add(entityId, this.ecsWorld.obtainEntityView(entityId).name(), 0));
        query.destruct();
        return builder.build();
    }

    private NamedTable buildBuildingTypes(IntList kinds) {
        NamedTable.Builder builder = new NamedTable.Builder();
        this.addBuildingTypes(builder, kinds, EconomyBuildingType.class, Catalog.ECONOMY_BUILDING);
        this.addBuildingTypes(builder, kinds, SpecialBuildingType.class, Catalog.SPECIAL_BUILDING);
        this.addBuildingTypes(builder, kinds, DevelopmentBuildingType.class, Catalog.DEVELOPMENT_BUILDING);
        return builder.build();
    }

    private void addBuildingTypes(NamedTable.Builder builder, IntList kinds, Class<?> typeComponent, int kind) {
        Query query = this.ecsWorld.query().with(typeComponent).with(Flecs.Prefab).build();
        query.each(entityId -> {
            builder.add(entityId, this.ecsWorld.obtainEntityView(entityId).name(), 0);
            kinds.add(kind);
        });
        query.destruct();
    }

    private NamedTable buildGovernments() {
        Query query = this.ecsWorld.query().with(GovernmentPolicy.class).build();
        long[] ids = new long[query.count()];
        query.each(governmentId -> ids[this.ecsWorld.obtainEntityView(governmentId).<GovernmentPolicyView>getView(GovernmentPolicy.class).index()] = governmentId);
        query.destruct();
        return this.buildIndexed(ids, null);
    }

    private NamedTable buildIdeologies() {
        Query query = this.ecsWorld.query().with(Ideology.class).build();
        long[] ids = new long[query.count()];
        int[] colors = new int[ids.length];
        query.each(ideologyId -> {
            IdeologyView ideology = this.ecsWorld.obtainEntityView(ideologyId).getView(Ideology.class);
            ids[ideology.index()] = ideologyId;
            colors[ideology.index()] = ideology.color();
        });
        query.destruct();
        return this.buildIndexed(ids, colors);
    }

    private NamedTable buildLawGroups() {
        Query query = this.ecsWorld.query().with(LawGroup.class).build();
        long[] ids = new long[query.count()];
        query.each(lawGroupId -> ids[this.ecsWorld.obtainEntityView(lawGroupId).<LawGroupView>getView(LawGroup.class).index()] = lawGroupId);
        query.destruct();
        return this.buildIndexed(ids, null);
    }

    private NamedTable buildLaws(NamedTable lawGroups, IntList lawGroupIndexes) {
        NamedTable.Builder builder = new NamedTable.Builder();
        for (int group = 0; group < lawGroups.size(); group++) {
            long lawGroupId = lawGroups.entityId(group);
            int groupIndex = group;
            Query query = this.ecsWorld.query().with(Law.class).build();
            query.each(lawId -> {
                if (this.ecsWorld.obtainEntityView(lawId).<LawView>getView(Law.class).lawGroupId() == lawGroupId) {
                    builder.add(lawId, this.ecsWorld.obtainEntityView(lawId).name(), 0);
                    lawGroupIndexes.add(groupIndex);
                }
            });
            query.destruct();
        }
        return builder.build();
    }

    private LawTable buildLawTable(NamedTable lawGroups, NamedTable laws, int[] groupIndexes, int ideologyCount) {
        int[] groupEnactmentDays = new int[lawGroups.size()];
        for (int group = 0; group < groupEnactmentDays.length; group++) {
            groupEnactmentDays[group] = this.ecsWorld.obtainEntityView(lawGroups.entityId(group)).<LawGroupView>getView(LawGroup.class).enactmentDuration();
        }
        Query technologyQuery = this.ecsWorld.query().with(Technology.class).build();
        String[] technologyNames = new String[technologyQuery.count()];
        technologyQuery.each(technologyId -> {
            EntityView technology = this.ecsWorld.obtainEntityView(technologyId);
            technologyNames[technology.<TechnologyView>getView(Technology.class).index()] = technology.name();
        });
        technologyQuery.destruct();
        int lawCount = laws.size();
        float[][] positions = new float[lawCount][ideologyCount];
        String[][] requirementNameIds = new String[lawCount][];
        String[][] modifierNameIds = new String[lawCount][];
        float[][] modifierValues = new float[lawCount][];
        boolean[][] modifierOverrides = new boolean[lawCount][];
        ObjectList<String> requirements = new ObjectList<>();
        ObjectList<String> names = new ObjectList<>();
        FloatList values = new FloatList();
        BooleanList overrides = new BooleanList();
        for (int lawIndex = 0; lawIndex < lawCount; lawIndex++) {
            EntityView lawEntity = this.ecsWorld.obtainEntityView(laws.entityId(lawIndex));
            LawView law = lawEntity.getView(Law.class);
            for (int k = 0; k < ideologyCount; k++) {
                positions[lawIndex][k] = law.ideologyPositions(k);
            }
            requirements.clear();
            for (int r = 0; r < law.requiredTechnologyIndexesLength(); r++) {
                int technologyIndex = law.requiredTechnologyIndexes(r);
                if (technologyIndex >= 0) {
                    requirements.add(technologyNames[technologyIndex]);
                }
            }
            requirementNameIds[lawIndex] = requirements.toArray(new String[0]);
            names.clear();
            values.clear();
            overrides.clear();
            ModifiersView modifiers = lawEntity.getView(Modifiers.class);
            for (int m = 0; m < modifiers.tagIdsLength() && modifiers.tagIds(m) > 0; m++) {
                names.add(this.ecsWorld.obtainEntityView(modifiers.tagIds(m)).name());
                values.add(modifiers.values(m));
                overrides.add(false);
            }
            OverridesView lawOverrides = lawEntity.getView(Overrides.class);
            for (int m = 0; m < lawOverrides.tagIdsLength() && lawOverrides.tagIds(m) > 0; m++) {
                names.add(this.ecsWorld.obtainEntityView(lawOverrides.tagIds(m)).name());
                values.add(lawOverrides.values(m));
                overrides.add(true);
            }
            modifierNameIds[lawIndex] = names.toArray(new String[0]);
            modifierValues[lawIndex] = values.toArray();
            modifierOverrides[lawIndex] = overrides.toArray();
        }
        return new LawTable(groupIndexes, groupEnactmentDays, positions, requirementNameIds, modifierNameIds, modifierValues, modifierOverrides);
    }

    private NamedTable buildIndexed(long[] ids, int[] colors) {
        NamedTable.Builder builder = new NamedTable.Builder();
        for (int index = 0; index < ids.length; index++) {
            builder.add(ids[index], this.ecsWorld.obtainEntityView(ids[index]).name(), colors != null ? colors[index] : 0);
        }
        return builder.build();
    }

    private NamedTable buildMinisters(ObjectList<String> images) {
        NamedTable.Builder builder = new NamedTable.Builder();
        Query query = this.ecsWorld.query().with(Minister.class).build();
        query.each(ministerId -> {
            Minister minister = this.ecsWorld.obtainEntity(ministerId).get(Minister.class);
            builder.add(ministerId, minister.name(), 0);
            images.add(minister.imageFileName());
        });
        query.destruct();
        return builder.build();
    }

    private ProvinceTable buildProvinces(NamedTable regions, NamedTable seaZones, NamedTable terrains, NamedTable goods, NamedTable buildingTypes) {
        NamedTable.Builder builder = new NamedTable.Builder();
        IntList regionIndexes = new IntList();
        IntList terrainIndexes = new IntList();
        IntList resourceGoodIndexes = new IntList();
        IntList borderStarts = new IntList();
        IntList borderEnds = new IntList();
        Query query = this.ecsWorld.query().with(Province.class).with(Color.class).build();
        query.each(provinceId -> {
            EntityView province = this.ecsWorld.obtainEntityView(provinceId);
            String name = province.name();
            int color = province.<ColorMutView>getMutView(Color.class).value();
            ProvinceView provinceData = province.getMutView(Province.class);
            regionIndexes.add(regions.indexOf(provinceData.regionId()));
            terrainIndexes.add(terrains.indexOf(provinceData.terrainId()));
            int resourceGoodIndex = -1;
            if (province.has(ResourceGathering.class)) {
                long goodId = province.<ResourceGatheringMutView>getMutView(ResourceGathering.class).goodId();
                if (goodId != -1 && goodId != 0) {
                    resourceGoodIndex = goods.indexOf(goodId);
                }
            }
            resourceGoodIndexes.add(resourceGoodIndex);
            if (province.has(Border.class)) {
                BorderView border = province.getMutView(Border.class);
                borderStarts.add(border.startIndex());
                borderEnds.add(border.endIndex());
            } else {
                borderStarts.add(0);
                borderEnds.add(0);
            }
            builder.add(provinceId, name, color);
        });
        query.destruct();
        NamedTable names = builder.build();
        int provinceCount = names.size();

        int[] adjacencyStarts = new int[provinceCount + 1];
        IntList adjacencies = new IntList();
        for (int index = 0; index < provinceCount; index++) {
            adjacencyStarts[index] = adjacencies.size();
            EntityView province = this.ecsWorld.obtainEntityView(names.entityId(index));
            if (!province.has(Adjacencies.class)) {
                continue;
            }
            AdjacenciesView adjacenciesView = province.getMutView(Adjacencies.class);
            for (int i = 0; i < adjacenciesView.provinceIdsLength(); i++) {
                long neighborId = adjacenciesView.provinceIds(i);
                if (neighborId == 0) {
                    continue;
                }
                int neighborIndex = names.indexOf(neighborId);
                if (neighborIndex >= 0) {
                    adjacencies.add(neighborIndex);
                }
            }
        }
        adjacencyStarts[provinceCount] = adjacencies.size();

        int[] positionsX = new int[provinceCount];
        int[] positionsY = new int[provinceCount];
        Arrays.fill(positionsX, -1);
        Arrays.fill(positionsY, -1);
        ObjectIntMap<String> buildingTypeByName = new ObjectIntMap<>();
        buildingTypeByName.setDefaultValue(-1);
        for (int index = 0; index < buildingTypes.size(); index++) {
            buildingTypeByName.put(buildingTypes.nameId(index), index);
        }
        int buildingTypeCount = buildingTypes.size();
        IntLongMap buildingPositions = new IntLongMap();
        LongIntMap seaIndexes = new LongIntMap();
        LongList seaIds = new LongList();
        IntList seaColors = new IntList();
        IntList seaZoneIndexes = new IntList();
        IntList seaPositionsX = new IntList();
        IntList seaPositionsY = new IntList();
        Query positionQuery = this.ecsWorld.query().with(Position.class).build();
        positionQuery.each(positionId -> {
            EntityView positionEntity = this.ecsWorld.obtainEntityView(positionId);
            String name = positionEntity.name();
            PositionView position = positionEntity.getMutView(Position.class);
            int provinceIndex = names.indexOf(position.provinceId());
            if (name != null && provinceIndex < 0 && name.endsWith(POSITION_INFIX + DEFAULT_POSITION)) {
                EntityView water = this.ecsWorld.obtainEntityView(position.provinceId());
                seaIndexes.put(position.provinceId(), seaIds.size());
                seaIds.add(position.provinceId());
                seaColors.add(water.<ColorView>getView(Color.class).value());
                seaZoneIndexes.add(water.has(SeaZoneMember.class) ? seaZones.indexOf(water.<SeaZoneMemberView>getView(SeaZoneMember.class).zoneId()) : -1);
                seaPositionsX.add(position.x());
                seaPositionsY.add(position.y());
                return;
            }
            if (name == null || provinceIndex < 0) {
                return;
            }
            int infix = name.indexOf(POSITION_INFIX);
            if (infix < 0) {
                return;
            }
            String suffix = name.substring(infix + POSITION_INFIX.length());
            if (suffix.equals(DEFAULT_POSITION)) {
                positionsX[provinceIndex] = position.x();
                positionsY[provinceIndex] = position.y();
                return;
            }
            int buildingTypeIndex = buildingTypeByName.get(suffix);
            if (buildingTypeIndex >= 0) {
                buildingPositions.put(ProvinceTable.buildingPositionKey(provinceIndex, buildingTypeIndex, buildingTypeCount), ProvinceTable.packPosition(position.x(), position.y()));
            }
        });
        positionQuery.destruct();

        return new ProvinceTable(names, regionIndexes.toArray(), terrainIndexes.toArray(), resourceGoodIndexes.toArray(), positionsX, positionsY, borderStarts.toArray(), borderEnds.toArray(), adjacencyStarts, adjacencies.toArray(), buildingPositions, buildingTypeCount, seaIndexes, seaIds.toArray(), seaColors.toArray(), seaZoneIndexes.toArray(), seaPositionsX.toArray(), seaPositionsY.toArray());
    }
}
