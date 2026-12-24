package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceCapture;
import com.populaire.projetguerrefroide.component.ProvinceCaptureView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_ROUTES;

public class ProvinceCaptureSystem {
    private static final int ENTRY_SIZE = 5;

    private final EcsConstants ecsConstants;
    private final LongList requests = new LongList();
    private final LongIntMap sides = new LongIntMap();
    private long[] provinceIds = new long[0];
    private long[] controllerIds = new long[0];
    private long[] ownerIds = new long[0];
    private long[] regionIds = new long[0];
    private long[] populations = new long[0];
    private int[] neighbours = new int[0];
    private int[] neighbourCounts = new int[0];
    private int[] stamps = new int[0];
    private int[] layer = new int[0];
    private int[] nextLayer = new int[0];
    private int stamp;

    public ProvinceCaptureSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("ProvinceCaptureSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(Routes.class)
            .with(ProvinceCapture.class).optional()
            .write(ProvinceCapture.class)
            .run(this::capture);
    }

    private void capture(Iter iter) {
        World world = iter.stage();
        boolean active = world.count(ProvinceCapture.class) > 0;
        if (active) {
            this.fit(world.count(Routes.class));
            this.requests.clear();
        }
        while (iter.next()) {
            if (active) {
                this.collect(iter);
            }
        }
        if (!active) {
            return;
        }
        for (int r = 0; r < this.requests.size(); r += ENTRY_SIZE) {
            int start = (int) this.requests.get(r);
            this.take(world, start, this.requests.get(r + 1), (int) this.requests.get(r + 2), this.requests.get(r + 3), Float.intBitsToFloat((int) this.requests.get(r + 4)));
            world.obtainEntity(this.provinceIds[start]).remove(ProvinceCapture.class);
        }
    }

    private void fit(int provinceCount) {
        if (this.provinceIds.length == provinceCount) {
            return;
        }
        this.provinceIds = new long[provinceCount];
        this.controllerIds = new long[provinceCount];
        this.ownerIds = new long[provinceCount];
        this.regionIds = new long[provinceCount];
        this.populations = new long[provinceCount];
        this.neighbours = new int[provinceCount * MAX_ROUTES];
        this.neighbourCounts = new int[provinceCount];
        this.stamps = new int[provinceCount];
        this.layer = new int[provinceCount];
        this.nextLayer = new int[provinceCount];
    }

    private void collect(Iter iter) {
        boolean requested = iter.isSet(2);
        Field<Province> provinceField = iter.field(Province.class, 0);
        Field<Routes> routesField = iter.field(Routes.class, 1);
        Field<ProvinceCapture> captureField = requested ? iter.field(ProvinceCapture.class, 2) : null;
        for (int i = 0; i < iter.count(); i++) {
            RoutesView routes = routesField.getMutView(i);
            int index = routes.index();
            ProvinceView province = provinceField.getMutView(i);
            this.provinceIds[index] = iter.entity(i);
            this.controllerIds[index] = province.controllerId();
            this.ownerIds[index] = province.ownerId();
            this.regionIds[index] = province.regionId();
            this.populations[index] = (long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount();
            int count = 0;
            for (int k = 0; k < routes.count(); k++) {
                if (routes.throughIds(k) == 0) {
                    this.neighbours[index * MAX_ROUTES + count++] = routes.provinceIndexes(k);
                }
            }
            this.neighbourCounts[index] = count;
            if (requested) {
                ProvinceCaptureView capture = captureField.getMutView(i);
                this.requests.add(index);
                this.requests.add(capture.warId());
                this.requests.add(capture.side());
                this.requests.add(capture.countryId());
                this.requests.add(Float.floatToRawIntBits(capture.share()));
            }
        }
    }

    private void take(World world, int start, long warId, int side, long countryId, float share) {
        if (!world.isAlive(warId)) {
            return;
        }
        this.sides.clear();
        long regionId = this.regionIds[start];
        int regionProvinces = 0;
        for (int p = 0; p < this.provinceIds.length; p++) {
            if (this.regionIds[p] == regionId) {
                regionProvinces++;
            }
        }
        int remaining = (int) Math.ceil(share * regionProvinces);
        int losingSide = WarUtils.opposite(side);
        this.stamp++;
        this.stamps[start] = this.stamp;
        int layerSize = 1;
        this.layer[0] = start;
        while (layerSize > 0 && remaining > 0) {
            this.sortByPopulation(layerSize);
            int nextSize = 0;
            for (int l = 0; l < layerSize; l++) {
                int current = this.layer[l];
                if (remaining > 0 && this.side(world, current, warId) == losingSide) {
                    this.seize(world, current, warId, side, countryId);
                    remaining--;
                }
                for (int k = 0; k < this.neighbourCounts[current]; k++) {
                    int next = this.neighbours[current * MAX_ROUTES + k];
                    if (this.stamps[next] != this.stamp && this.regionIds[next] == regionId && this.side(world, next, warId) == losingSide) {
                        this.stamps[next] = this.stamp;
                        this.nextLayer[nextSize++] = next;
                    }
                }
            }
            int[] swap = this.layer;
            this.layer = this.nextLayer;
            this.nextLayer = swap;
            layerSize = nextSize;
        }
    }

    private int side(World world, int province, long warId) {
        long controllerId = this.controllerIds[province];
        if (controllerId == 0 || controllerId == this.ecsConstants.rebels()) {
            return WarUtils.NO_SIDE;
        }
        int side = this.sides.getOrDefault(controllerId, -1);
        if (side < 0) {
            side = WarUtils.side(world, this.ecsConstants, controllerId, warId);
            this.sides.put(controllerId, side);
        }
        return side;
    }

    private void seize(World world, int province, long warId, int side, long countryId) {
        long ownerId = this.ownerIds[province];
        boolean liberation = ownerId == countryId || WarUtils.side(world, this.ecsConstants, ownerId, warId) == side;
        long controllerId = liberation ? ownerId : countryId;
        WarUtils.occupy(world, this.ecsConstants, this.provinceIds[province], controllerId);
        this.controllerIds[province] = controllerId;
        world.obtainEntityView(warId).<WarMutView>getMutView(War.class).frontDay(PoliticsUtils.today(world, this.ecsConstants));
    }

    private void sortByPopulation(int size) {
        for (int a = 1; a < size; a++) {
            int province = this.layer[a];
            int b = a - 1;
            while (b >= 0 && this.populations[this.layer[b]] < this.populations[province]) {
                this.layer[b + 1] = this.layer[b];
                b--;
            }
            this.layer[b + 1] = province;
        }
    }
}
