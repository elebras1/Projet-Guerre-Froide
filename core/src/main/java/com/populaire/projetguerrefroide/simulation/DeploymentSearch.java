package com.populaire.projetguerrefroide.simulation;

import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.LongSet;
import com.populaire.projetguerrefroide.component.*;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.callback.IterCallback;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;

public final class DeploymentSearch {

    private final World ecsWorld;
    private final EcsConstants ecsConstants;
    private final Query developmentQuery;
    private final IterCallback baseReader = this::readBases;
    private final LongIntMap baseLevels = new LongIntMap();
    private final LongSet visited = new LongSet();
    private LongList ring = new LongList();
    private LongList next = new LongList();
    private long countryId;
    private long baseTypeId;

    public DeploymentSearch(World ecsWorld, EcsConstants ecsConstants) {
        this.ecsWorld = ecsWorld;
        this.ecsConstants = ecsConstants;
        this.developmentQuery = ecsWorld.query().with(Building.class).with(DevelopmentBuildingType.class).build();
    }

    public long province(long countryId, long forceTypeTagId) {
        long capitalId = this.ecsWorld.obtainEntityView(countryId).<CountryView>getView(Country.class).capitalId();
        if (capitalId == 0 || !this.controls(countryId, capitalId)) {
            return 0;
        }
        if (forceTypeTagId == this.ecsConstants.landForceTag()) {
            return capitalId;
        }
        GlobalMilitaryFacilitiesView facilities = this.ecsWorld.obtainEntityView(this.ecsConstants.globalMilitaryFacilities()).getView(GlobalMilitaryFacilities.class);
        return this.nearestBase(countryId, capitalId, forceTypeTagId == this.ecsConstants.seaForceTag() ? facilities.navalBaseTypeId() : facilities.airBaseTypeId());
    }

    private long nearestBase(long countryId, long capitalId, long baseTypeId) {
        this.countryId = countryId;
        this.baseTypeId = baseTypeId;
        this.baseLevels.clear();
        this.developmentQuery.iter(this.baseReader);
        this.ring.clear();
        this.visited.clear();
        this.ring.add(capitalId);
        this.visited.add(capitalId);
        while (!this.ring.isEmpty()) {
            long nearestId = 0;
            int nearestLevel = 0;
            this.next.clear();
            for (int r = 0; r < this.ring.size(); r++) {
                long provinceId = this.ring.get(r);
                int level = this.baseLevels.get(provinceId);
                if (level > nearestLevel && this.controls(countryId, provinceId)) {
                    nearestId = provinceId;
                    nearestLevel = level;
                }
                this.spread(provinceId);
            }
            if (nearestId != 0) {
                return nearestId;
            }
            LongList swap = this.ring;
            this.ring = this.next;
            this.next = swap;
        }
        return 0;
    }

    private void readBases(Iter iter) {
        if (iter.src(1) != this.baseTypeId) {
            return;
        }
        Field<Building> buildingField = iter.field(Building.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            if (building.countryId() == this.countryId && building.size() > 0) {
                this.baseLevels.put(building.parentId(), building.size());
            }
        }
    }

    private void spread(long provinceId) {
        EntityView province = this.ecsWorld.obtainEntityView(provinceId);
        if (!province.has(Adjacencies.class)) {
            return;
        }
        AdjacenciesView adjacencies = province.getView(Adjacencies.class);
        for (int a = 0; a < adjacencies.provinceIdsLength(); a++) {
            long adjacentId = adjacencies.provinceIds(a);
            if (adjacentId != 0 && this.visited.add(adjacentId)) {
                this.next.add(adjacentId);
            }
        }
    }

    private boolean controls(long countryId, long provinceId) {
        return this.ecsWorld.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).controllerId() == countryId;
    }
}
