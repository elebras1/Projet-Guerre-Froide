package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.CountryRebellion;
import com.populaire.projetguerrefroide.component.CountryRebellionView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationOrderView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesView;
import com.populaire.projetguerrefroide.component.Terrain;
import com.populaire.projetguerrefroide.component.TerrainView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationAssignmentSystem {
    private static final int ENTRY_SIZE = 5;

    private final EcsConstants ecsConstants;
    private final LongList requests = new LongList();
    private final LongIntMap accesses = new LongIntMap();
    private int[] days = new int[0];
    private int[] stamps = new int[0];
    private int[] heap = new int[0];
    private int[] heapPositions = new int[0];
    private long[] nodeIds = new long[0];
    private int heapSize;
    private int stamp;
    private long reachedId;

    public FormationAssignmentSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FormationAssignmentSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationOrder.class).optional()
            .with(FormationAssignment.class).optional()
            .write(FormationOrder.class)
            .write(FormationAssignment.class)
            .run(this::assign);
    }

    private void assign(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        this.requests.clear();
        while (iter.next()) {
            boolean ordered = iter.isSet(1);
            boolean assigned = iter.isSet(2);
            if (!ordered && !assigned) {
                continue;
            }
            Field<Formation> formationField = iter.field(Formation.class, 0);
            Field<FormationOrder> orderField = ordered ? iter.field(FormationOrder.class, 1) : null;
            Field<FormationAssignment> assignmentField = assigned ? iter.field(FormationAssignment.class, 2) : null;
            for (int i = 0; i < iter.count(); i++) {
                long formationId = iter.entity(i);
                FormationView formation = formationField.getMutView(i);
                if (ordered) {
                    FormationOrderView order = orderField.getMutView(i);
                    long targetId = order.targetId();
                    int kind = order.order();
                    world.obtainEntity(formationId).remove(FormationOrder.class);
                    if (assigned && assignmentField.<FormationAssignmentMutView>getMutView(i).targetId() == targetId) {
                        assignmentField.<FormationAssignmentMutView>getMutView(i).order(kind);
                        continue;
                    }
                    this.request(formationId, formation, targetId, kind);
                    continue;
                }
                FormationAssignmentMutView assignment = assignmentField.getMutView(i);
                if (assignment.arrivalDay() == WarUtils.PENDING) {
                    this.request(formationId, formation, assignment.targetId(), assignment.order());
                }
            }
        }
        if (this.requests.isEmpty()) {
            return;
        }
        this.fit(world.count(Routes.class));
        long previousCountryId = 0;
        long previousFromId = 0;
        long previousTargetId = 0;
        long previousSlowest = 0;
        int previousKind = WarUtils.ORDER_HOLD;
        int previousDays = WarUtils.UNREACHABLE;
        long previousDestinationId = 0;
        for (int r = 0; r < this.requests.size(); r += ENTRY_SIZE) {
            long formationId = this.requests.get(r);
            long countryId = this.requests.get(r + 1);
            long fromId = this.requests.get(r + 2);
            long targetId = this.requests.get(r + 3);
            int kind = (int) this.requests.get(r + 4);
            FormationStrengthView strength = world.obtainEntityView(formationId).getView(FormationStrength.class);
            long slowest = this.slowestKey(strength);
            boolean guerrilla = kind == WarUtils.ORDER_GUERRILLA;
            if (countryId != previousCountryId || fromId != previousFromId || targetId != previousTargetId || slowest != previousSlowest || guerrilla != (previousKind == WarUtils.ORDER_GUERRILLA)) {
                previousDays = this.search(world, countryId, fromId, targetId, formationId, guerrilla);
                previousDestinationId = this.reachedId;
                previousCountryId = countryId;
                previousFromId = fromId;
                previousTargetId = targetId;
                previousSlowest = slowest;
                previousKind = kind;
            }
            if (previousDays >= WarUtils.UNREACHABLE) {
                world.obtainEntity(formationId).remove(FormationAssignment.class);
                continue;
            }
            FormationAssignmentMutView assignment = world.obtainEntityView(formationId).ensure(FormationAssignment.class);
            assignment.targetId(targetId);
            assignment.order(kind);
            assignment.arrivalDay(today + previousDays);
            assignment.destinationId(previousDestinationId);
        }
    }

    private void request(long formationId, FormationView formation, long targetId, int kind) {
        this.requests.add(formationId);
        this.requests.add(formation.countryId());
        this.requests.add(formation.provinceId());
        this.requests.add(targetId);
        this.requests.add(kind);
    }

    private long slowestKey(FormationStrengthView strength) {
        long key = 0;
        for (int t = 0; t < strength.speedsLength(); t++) {
            key = key * 31L + Float.floatToRawIntBits(strength.speeds(t));
        }
        return key;
    }

    private void fit(int provinceCount) {
        if (this.days.length == provinceCount) {
            return;
        }
        this.days = new int[provinceCount];
        this.stamps = new int[provinceCount];
        this.heap = new int[provinceCount];
        this.heapPositions = new int[provinceCount];
        this.nodeIds = new long[provinceCount];
    }

    private int search(World world, long countryId, long fromId, long targetId, long formationId, boolean guerrilla) {
        this.stamp++;
        this.heapSize = 0;
        this.accesses.clear();
        boolean front = world.obtainEntityView(targetId).has(Front.class);
        CountryRebellionView rebellion = world.obtainEntityView(countryId).getView(CountryRebellion.class);
        boolean rebels = !front && !guerrilla && rebellion.provinces() > 0 && rebellion.regionId() == targetId;
        int from = world.obtainEntityView(fromId).<RoutesView>getView(Routes.class).index();
        this.visit(from, fromId, 0);
        this.push(from);
        while (this.heapSize > 0) {
            int current = this.pop();
            long currentId = this.nodeIds[current];
            if (this.reached(world, countryId, currentId, targetId, front, rebels, guerrilla)) {
                this.reachedId = currentId;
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
                if (this.stamps[next] != this.stamp) {
                    this.visit(next, nextId, nextDays);
                    this.push(next);
                } else if (nextDays < this.days[next]) {
                    this.days[next] = nextDays;
                    this.siftUp(this.heapPositions[next]);
                }
            }
        }
        return WarUtils.UNREACHABLE;
    }

    private boolean reached(World world, long countryId, long provinceId, long targetId, boolean front, boolean rebels, boolean guerrilla) {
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

    private void visit(int province, long provinceId, int days) {
        this.stamps[province] = this.stamp;
        this.nodeIds[province] = provinceId;
        this.days[province] = days;
        this.heapPositions[province] = -1;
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
