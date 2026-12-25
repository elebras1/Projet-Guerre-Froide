package com.populaire.projetguerrefroide.simulation;

import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.SeaRoutes;
import com.populaire.projetguerrefroide.component.SeaRoutesView;
import com.populaire.projetguerrefroide.component.CountryRebellion;
import com.populaire.projetguerrefroide.component.CountryRebellionView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesView;
import com.populaire.projetguerrefroide.component.Terrain;
import com.populaire.projetguerrefroide.component.TerrainView;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import static com.populaire.projetguerrefroide.simulation.Constants.SEA_CONVOY_DISTANCE_PER_DAY;
import static com.populaire.projetguerrefroide.simulation.Constants.SEA_EMBARK_STRENGTH_PER_PORT_LEVEL;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

public final class RouteSearch {
    private final EcsConstants ecsConstants;
    private final LongIntMap accesses = new LongIntMap();
    private int[] days = new int[0];
    private int[] stamps = new int[0];
    private int[] heap = new int[0];
    private int[] heapPositions = new int[0];
    private int[] previous = new int[0];
    private long[] nodeIds = new long[0];
    private int[] boardingDays = new int[0];
    private int landCount;
    private boolean shipping;
    private float[] seaDistances = new float[0];
    private int heapSize;
    private int stamp;
    private int reached;
    private long reachedId;
    private long destinationId;

    public RouteSearch(EcsConstants ecsConstants) {
        this.ecsConstants = ecsConstants;
    }

    public void prepare(World world) {
        this.landCount = world.count(Routes.class);
        int provinceCount = this.landCount + world.count(SeaRoutes.class);
        if (this.days.length == provinceCount) {
            return;
        }
        this.days = new int[provinceCount];
        this.stamps = new int[provinceCount];
        this.heap = new int[provinceCount];
        this.heapPositions = new int[provinceCount];
        this.previous = new int[provinceCount];
        this.nodeIds = new long[provinceCount];
        this.boardingDays = new int[provinceCount];
        this.seaDistances = new float[provinceCount];
    }

    public int search(World world, long countryId, long fromId, long targetId, long formationId, boolean guerrilla) {
        this.destinationId = 0;
        return this.explore(world, countryId, fromId, targetId, formationId, guerrilla);
    }

    public int searchProvince(World world, long countryId, long fromId, long destinationId, long formationId, boolean guerrilla) {
        this.destinationId = destinationId;
        return this.explore(world, countryId, fromId, destinationId, formationId, guerrilla);
    }

    public long reachedId() {
        return this.reachedId;
    }

    public void appendRoute(LongList provinceIds) {
        int first = provinceIds.size();
        for (int province = this.reached; province >= 0; province = this.previous[province]) {
            provinceIds.add(this.nodeIds[province]);
        }
        for (int low = first, high = provinceIds.size() - 1; low < high; low++, high--) {
            long provinceId = provinceIds.get(low);
            provinceIds.set(low, provinceIds.get(high));
            provinceIds.set(high, provinceId);
        }
    }

    private int explore(World world, long countryId, long fromId, long targetId, long formationId, boolean guerrilla) {
        this.stamp++;
        this.heapSize = 0;
        this.accesses.clear();
        this.shipping = WarUtils.canShip(world, this.ecsConstants, countryId);
        boolean front = world.obtainEntityView(targetId).has(Front.class);
        CountryRebellionView rebellion = world.obtainEntityView(countryId).getView(CountryRebellion.class);
        boolean rebels = !front && !guerrilla && rebellion.provinces() > 0 && rebellion.regionId() == targetId;
        int from = world.obtainEntityView(fromId).<RoutesView>getView(Routes.class).index();
        this.visit(from, fromId, 0, -1);
        this.push(from);
        while (this.heapSize > 0) {
            int current = this.pop();
            long currentId = this.nodeIds[current];
            if (current >= this.landCount) {
                this.sail(world, countryId, current, currentId);
                continue;
            }
            if (this.reached(world, countryId, currentId, targetId, front, rebels, guerrilla)) {
                this.reachedId = currentId;
                this.reached = current;
                return this.days[current];
            }
            if (current != from && !this.passable(world, countryId, currentId, guerrilla)) {
                continue;
            }
            EntityView province = world.obtainEntityView(currentId);
            RoutesView routes = province.getView(Routes.class);
            float infrastructure = province.<ProvinceMilitaryView>getView(ProvinceMilitary.class).infrastructure();
            int currentDays = this.days[current];
            for (int k = 0; k < routes.count(); k++) {
                long nextId = routes.provinceIds(k);
                int next = routes.provinceIndexes(k);
                float distance = routes.distances(k);
                if (this.stamps[next] == this.stamp && this.heapPositions[next] < 0) {
                    continue;
                }
                ProvinceView neighbor = world.obtainEntityView(nextId).getView(Province.class);
                long controllerId = neighbor.controllerId();
                long ownerId = neighbor.ownerId();
                int terrain = world.obtainEntityView(neighbor.terrainId()).<TerrainView>getView(Terrain.class).index();
                if ((this.access(world, countryId, controllerId, ownerId) & WarUtils.ENTER) == 0) {
                    continue;
                }
                float speed = world.obtainEntityView(formationId).<FormationStrengthView>getView(FormationStrength.class).speeds(terrain);
                int nextDays = currentDays + WarUtils.stepDays(distance, speed, infrastructure);
                this.relax(next, nextId, nextDays, current, 0, 0f);
            }
            this.embark(world, countryId, current, currentId, formationId);
        }
        return WarUtils.UNREACHABLE;
    }

    private void embark(World world, long countryId, int current, long currentId, long formationId) {
        EntityView province = world.obtainEntityView(currentId);
        int portLevel = province.<ProvinceMilitaryView>getView(ProvinceMilitary.class).portLevel();
        if (!this.shipping || portLevel <= 0 || !province.has(SeaRoutes.class) || !this.safePort(world, countryId, currentId)) {
            return;
        }
        float strength = world.obtainEntityView(formationId).<FormationStrengthView>getView(FormationStrength.class).strength();
        int boarded = this.days[current] + Math.max(1, (int) Math.ceil(strength / (portLevel * SEA_EMBARK_STRENGTH_PER_PORT_LEVEL)));
        SeaRoutesView routes = world.obtainEntityView(currentId).getView(SeaRoutes.class);
        for (int k = 0; k < routes.count(); k++) {
            float distance = routes.distances(k);
            this.relax(routes.provinceIndexes(k), routes.provinceIds(k), boarded + (int) Math.ceil(distance / SEA_CONVOY_DISTANCE_PER_DAY), current, boarded, distance);
        }
    }

    private void sail(World world, long countryId, int current, long currentId) {
        int boarded = this.boardingDays[current];
        SeaRoutesView routes = world.obtainEntityView(currentId).getView(SeaRoutes.class);
        for (int k = 0; k < routes.count(); k++) {
            long nextId = routes.provinceIds(k);
            int next = routes.provinceIndexes(k);
            float distance = this.seaDistances[current] + routes.distances(k);
            if (next < this.landCount
                && (world.obtainEntityView(nextId).<ProvinceMilitaryView>getView(ProvinceMilitary.class).portLevel() <= 0 || !this.safePort(world, countryId, nextId))) {
                continue;
            }
            this.relax(next, nextId, boarded + (int) Math.ceil(distance / SEA_CONVOY_DISTANCE_PER_DAY), current, boarded, distance);
        }
    }

    private boolean safePort(World world, long countryId, long provinceId) {
        ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
        return (this.access(world, countryId, province.controllerId(), province.ownerId()) & WarUtils.SAFE) != 0;
    }

    private void relax(int next, long nextId, int nextDays, int current, int boarded, float distance) {
        if (this.stamps[next] != this.stamp) {
            this.visit(next, nextId, nextDays, current);
            this.boardingDays[next] = boarded;
            this.seaDistances[next] = distance;
            this.push(next);
        } else if (this.heapPositions[next] >= 0 && (nextDays < this.days[next] || (nextDays == this.days[next] && distance < this.seaDistances[next]))) {
            this.days[next] = nextDays;
            this.previous[next] = current;
            this.boardingDays[next] = boarded;
            this.seaDistances[next] = distance;
            this.siftUp(this.heapPositions[next]);
        }
    }

    private boolean reached(World world, long countryId, long provinceId, long targetId, boolean front, boolean rebels, boolean guerrilla) {
        if (this.destinationId != 0) {
            return provinceId == this.destinationId;
        }
        EntityView entity = world.obtainEntityView(provinceId);
        ProvinceView province = entity.getView(Province.class);
        long controllerId = province.controllerId();
        if (rebels) {
            return province.regionId() == targetId && controllerId == this.ecsConstants.rebels();
        }
        if (guerrilla) {
            return province.regionId() == targetId && (this.access(world, countryId, controllerId, province.ownerId()) & WarUtils.ENTER) != 0;
        }
        if ((this.access(world, countryId, controllerId, province.ownerId()) & WarUtils.SAFE) == 0) {
            return false;
        }
        return front ? world.obtainEntityView(provinceId).has(this.ecsConstants.onFront(), targetId) : province.regionId() == targetId;
    }

    private boolean passable(World world, long countryId, long provinceId, boolean guerrilla) {
        ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
        long controllerId = province.controllerId();
        int access = this.access(world, countryId, controllerId, province.ownerId());
        return (access & WarUtils.SAFE) != 0 || (access == WarUtils.ENTER && (guerrilla || controllerId == this.ecsConstants.rebels()));
    }

    private int access(World world, long countryId, long controllerId, long ownerId) {
        long key = controllerId != 0 && controllerId != this.ecsConstants.rebels() ? controllerId : -ownerId;
        int access = this.accesses.getOrDefault(key, -1);
        if (access < 0) {
            access = WarUtils.access(world, this.ecsConstants, countryId, controllerId, ownerId);
            this.accesses.put(key, access);
        }
        return access;
    }

    private void visit(int province, long provinceId, int days, int previous) {
        this.stamps[province] = this.stamp;
        this.nodeIds[province] = provinceId;
        this.days[province] = days;
        this.previous[province] = previous;
        this.heapPositions[province] = -1;
        this.boardingDays[province] = 0;
        this.seaDistances[province] = 0f;
    }

    private void push(int province) {
        int index = this.heapSize++;
        this.heap[index] = province;
        this.heapPositions[province] = index;
        this.siftUp(index);
    }

    private int pop() {
        int top = this.heap[0];
        this.heapPositions[top] = -2;
        int last = this.heap[--this.heapSize];
        if (this.heapSize > 0) {
            this.heap[0] = last;
            this.heapPositions[last] = 0;
            this.siftDown(0);
        }
        return top;
    }

    private void siftUp(int index) {
        int province = this.heap[index];
        while (index > 0) {
            int parentIndex = (index - 1) >> 1;
            int parent = this.heap[parentIndex];
            if (!this.less(province, parent)) {
                break;
            }
            this.heap[index] = parent;
            this.heapPositions[parent] = index;
            index = parentIndex;
        }
        this.heap[index] = province;
        this.heapPositions[province] = index;
    }

    private void siftDown(int index) {
        int province = this.heap[index];
        while (true) {
            int child = (index << 1) + 1;
            if (child >= this.heapSize) {
                break;
            }
            int right = child + 1;
            if (right < this.heapSize && this.less(this.heap[right], this.heap[child])) {
                child = right;
            }
            int childProvince = this.heap[child];
            if (!this.less(childProvince, province)) {
                break;
            }
            this.heap[index] = childProvince;
            this.heapPositions[childProvince] = index;
            index = child;
        }
        this.heap[index] = province;
        this.heapPositions[province] = index;
    }

    private boolean less(int a, int b) {
        return this.days[a] < this.days[b] || (this.days[a] == this.days[b] && a < b);
    }
}
