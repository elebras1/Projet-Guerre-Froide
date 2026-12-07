package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import com.populaire.projetguerrefroide.component.FrontView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.component.WarLedgerView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_ROUTES;

public class FrontBuildSystem {
    private static final int OLD_ENTRY_SIZE = 3;
    private static final int MATCH_ENTRY_SIZE = 3;
    private static final int STATS_ENTRY_SIZE = 4;
    private static final int NOT_ON_FRONT = -2;
    private static final int UNLABELLED = -1;

    private final EcsConstants ecsConstants;
    private final LongList wars = new LongList();
    private final LongIntMap sides = new LongIntMap();
    private final LongIntMap seenControllers = new LongIntMap();
    private final LongList oldPairs = new LongList();
    private final LongList matches = new LongList();
    private final LongList usedFronts = new LongList();
    private final LongList componentFronts = new LongList();
    private final LongList componentStats = new LongList();
    private long[] provinceIds = new long[0];
    private long[] controllerIds = new long[0];
    private long[] populations = new long[0];
    private long[] oldFronts = new long[0];
    private int[] neighbours = new int[0];
    private int[] neighbourCounts = new int[0];
    private int[] provinceSides = new int[0];
    private int[] components = new int[0];
    private int[] oldStamps = new int[0];
    private int[] queue = new int[0];
    private int stamp;

    public FrontBuildSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FrontBuildSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(Routes.class)
            .with(ecsConstants.onFront(), Flecs.Wildcard).optional()
            .with(ecsConstants.onFront(), Flecs.Wildcard).inoutStage(Flecs.Out)
            .with(ecsConstants.warFront(), Flecs.Wildcard).inoutStage(Flecs.Out)
            .write(Front.class)
            .run(this::build);
    }

    private void build(Iter iter) {
        World world = iter.stage();
        WarLedgerView ledger = world.obtainEntityView(this.ecsConstants.warLedger()).getView(WarLedger.class);
        int controlChanges = ledger.controlChanges();
        int ownershipChanges = ledger.ownershipChanges();
        int participations = world.count(War.class) * 65536 + world.count(this.ecsConstants.warAttacker(), Flecs.Wildcard) * 256 + world.count(this.ecsConstants.warDefender(), Flecs.Wildcard);
        boolean active = controlChanges != ledger.frontControlChanges() || ownershipChanges != ledger.frontOwnershipChanges() || participations != ledger.frontParticipations();
        if (active) {
            this.fit(world.count(Routes.class));
            this.stamp++;
            this.oldPairs.clear();
        }
        while (iter.next()) {
            if (active) {
                this.collect(iter);
            }
        }
        if (!active) {
            return;
        }
        for (int p = 0; p < this.oldPairs.size(); p += OLD_ENTRY_SIZE) {
            long frontId = this.oldPairs.get(p + 1);
            this.oldPairs.set(p + 2, world.isAlive(frontId) ? world.obtainEntityView(frontId).<FrontView>getView(Front.class).warId() : 0L);
        }
        this.collectWars(world);
        for (int w = 0; w < this.wars.size(); w++) {
            this.buildWar(world, this.wars.get(w));
        }
        this.removeStalePairs(world);
        WarLedgerMutView ledgerUpdate = world.obtainEntityView(this.ecsConstants.warLedger()).getMutView(WarLedger.class);
        ledgerUpdate.frontControlChanges(controlChanges);
        ledgerUpdate.frontOwnershipChanges(ownershipChanges);
        ledgerUpdate.frontParticipations(participations);
    }

    private void fit(int provinceCount) {
        if (this.provinceIds.length == provinceCount) {
            return;
        }
        this.provinceIds = new long[provinceCount];
        this.controllerIds = new long[provinceCount];
        this.populations = new long[provinceCount];
        this.oldFronts = new long[provinceCount];
        this.neighbours = new int[provinceCount * MAX_ROUTES];
        this.neighbourCounts = new int[provinceCount];
        this.provinceSides = new int[provinceCount];
        this.components = new int[provinceCount];
        this.oldStamps = new int[provinceCount];
        this.queue = new int[provinceCount];
    }

    private void collect(Iter iter) {
        World world = iter.stage();
        boolean paired = iter.isSet(2);
        Field<Province> provinceField = iter.field(Province.class, 0);
        Field<Routes> routesField = iter.field(Routes.class, 1);
        long onFront = this.ecsConstants.onFront();
        for (int i = 0; i < iter.count(); i++) {
            RoutesView routes = routesField.getMutView(i);
            int index = routes.index();
            long provinceId = iter.entity(i);
            ProvinceView province = provinceField.getMutView(i);
            this.provinceIds[index] = provinceId;
            long controllerId = province.controllerId();
            long guerrillaId = world.obtainEntityView(provinceId).<ProvinceMilitaryView>getView(ProvinceMilitary.class).guerrillaId();
            this.controllerIds[index] = WarUtils.guerrillaHeld(guerrillaId, controllerId) ? 0L : controllerId;
            this.populations[index] = (long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount();
            int count = 0;
            for (int k = 0; k < routes.count(); k++) {
                if (routes.throughIds(k) == 0) {
                    this.neighbours[index * MAX_ROUTES + count++] = routes.provinceIndexes(k);
                }
            }
            this.neighbourCounts[index] = count;
            if (paired && this.oldStamps[index] != this.stamp) {
                this.oldStamps[index] = this.stamp;
                EntityView entity = world.obtainEntityView(provinceId);
                for (int k = 0; ; k++) {
                    long frontId = entity.target(onFront, k);
                    if (frontId == 0) {
                        break;
                    }
                    this.oldPairs.add(index);
                    this.oldPairs.add(frontId);
                    this.oldPairs.add(0L);
                }
            }
        }
    }

    private void collectWars(World world) {
        this.wars.clear();
        this.seenControllers.clear();
        long rebels = this.ecsConstants.rebels();
        for (int p = 0; p < this.provinceIds.length; p++) {
            long controllerId = this.controllerIds[p];
            if (controllerId == 0 || controllerId == rebels || this.seenControllers.containsKey(controllerId)) {
                continue;
            }
            this.seenControllers.put(controllerId, 1);
            for (int w = 0; ; w++) {
                long warId = WarUtils.war(world, this.ecsConstants, controllerId, w);
                if (warId == 0) {
                    break;
                }
                if (!this.wars.contains(warId)) {
                    this.wars.add(warId);
                }
            }
        }
    }

    private void buildWar(World world, long warId) {
        this.label(world, warId);
        int componentCount = this.componentFronts.size();
        this.matches.clear();
        for (int p = 0; p < this.oldPairs.size(); p += OLD_ENTRY_SIZE) {
            if (this.oldPairs.get(p + 2) != warId) {
                continue;
            }
            int index = (int) this.oldPairs.get(p);
            long frontId = this.oldPairs.get(p + 1);
            this.oldFronts[index] = frontId;
            if (this.components[index] >= 0) {
                this.vote(this.components[index], frontId);
            }
        }
        this.sortMatches();
        this.usedFronts.clear();
        for (int m = 0; m < this.matches.size(); m += MATCH_ENTRY_SIZE) {
            int component = (int) this.matches.get(m);
            long frontId = this.matches.get(m + 1);
            if (this.componentFronts.get(component) == 0 && !this.usedFronts.contains(frontId)) {
                this.componentFronts.set(component, frontId);
                this.usedFronts.add(frontId);
            }
        }
        for (int c = 0; c < componentCount; c++) {
            int s = c * STATS_ENTRY_SIZE;
            int attackerProvinces = (int) this.componentStats.get(s);
            int defenderProvinces = (int) this.componentStats.get(s + 1);
            long attackerPopulation = this.componentStats.get(s + 2);
            long defenderPopulation = this.componentStats.get(s + 3);
            long frontId = this.componentFronts.get(c);
            if (frontId == 0) {
                frontId = world.entity();
                world.obtainEntityView(frontId).set(new Front(warId, attackerProvinces, defenderProvinces, attackerPopulation, defenderPopulation, 0f, 0f, 0f, 0f, 0f, 0f, 0, 0,
                    WarUtils.NO_SIDE, 0, 0L, 0L));
                world.obtainEntity(warId).add(this.ecsConstants.warFront(), frontId);
                this.componentFronts.set(c, frontId);
                continue;
            }
            FrontMutView front = world.obtainEntityView(frontId).getMutView(Front.class);
            front.attackerProvinces(attackerProvinces);
            front.defenderProvinces(defenderProvinces);
            front.attackerPopulation(attackerPopulation);
            front.defenderPopulation(defenderPopulation);
            front.mergedIntoId(0L);
        }
        this.dissolveUnused(world, warId);
        this.applyPairs(world, warId);
    }

    private void label(World world, long warId) {
        long rebels = this.ecsConstants.rebels();
        this.sides.clear();
        int provinceCount = this.provinceIds.length;
        for (int p = 0; p < provinceCount; p++) {
            long controllerId = this.controllerIds[p];
            int side = WarUtils.NO_SIDE;
            if (controllerId != 0 && controllerId != rebels) {
                side = this.sides.getOrDefault(controllerId, -1);
                if (side < 0) {
                    side = WarUtils.side(world, this.ecsConstants, controllerId, warId);
                    this.sides.put(controllerId, side);
                }
            }
            this.provinceSides[p] = side;
        }
        for (int p = 0; p < provinceCount; p++) {
            int side = this.provinceSides[p];
            this.components[p] = NOT_ON_FRONT;
            if (side == WarUtils.NO_SIDE) {
                continue;
            }
            int opposite = WarUtils.opposite(side);
            for (int k = 0; k < this.neighbourCounts[p]; k++) {
                if (this.provinceSides[this.neighbours[p * MAX_ROUTES + k]] == opposite) {
                    this.components[p] = UNLABELLED;
                    break;
                }
            }
        }
        this.componentFronts.clear();
        this.componentStats.clear();
        for (int p = 0; p < provinceCount; p++) {
            if (this.components[p] != UNLABELLED) {
                continue;
            }
            int component = this.componentFronts.size();
            this.componentFronts.add(0L);
            this.componentStats.add(0L);
            this.componentStats.add(0L);
            this.componentStats.add(0L);
            this.componentStats.add(0L);
            int head = 0;
            int tail = 0;
            this.components[p] = component;
            this.queue[tail++] = p;
            while (head < tail) {
                int current = this.queue[head++];
                int s = component * STATS_ENTRY_SIZE + (this.provinceSides[current] == WarUtils.ATTACKER ? 0 : 1);
                this.componentStats.set(s, this.componentStats.get(s) + 1);
                this.componentStats.set(s + 2, this.componentStats.get(s + 2) + this.populations[current]);
                for (int k = 0; k < this.neighbourCounts[current]; k++) {
                    int next = this.neighbours[current * MAX_ROUTES + k];
                    if (this.components[next] == UNLABELLED) {
                        this.components[next] = component;
                        this.queue[tail++] = next;
                    }
                }
            }
        }
    }

    private void vote(int component, long frontId) {
        for (int m = 0; m < this.matches.size(); m += MATCH_ENTRY_SIZE) {
            if (this.matches.get(m) == component && this.matches.get(m + 1) == frontId) {
                this.matches.set(m + 2, this.matches.get(m + 2) + 1);
                return;
            }
        }
        this.matches.add(component);
        this.matches.add(frontId);
        this.matches.add(1L);
    }

    private void sortMatches() {
        for (int a = MATCH_ENTRY_SIZE; a < this.matches.size(); a += MATCH_ENTRY_SIZE) {
            for (int b = a; b > 0 && this.matches.get(b + 2) > this.matches.get(b - MATCH_ENTRY_SIZE + 2); b -= MATCH_ENTRY_SIZE) {
                for (int k = 0; k < MATCH_ENTRY_SIZE; k++) {
                    long swap = this.matches.get(b + k);
                    this.matches.set(b + k, this.matches.get(b - MATCH_ENTRY_SIZE + k));
                    this.matches.set(b - MATCH_ENTRY_SIZE + k, swap);
                }
            }
        }
    }

    private void dissolveUnused(World world, long warId) {
        EntityView war = world.obtainEntityView(warId);
        for (int k = 0; ; k++) {
            long frontId = war.target(this.ecsConstants.warFront(), k);
            if (frontId == 0) {
                return;
            }
            if (this.componentFronts.contains(frontId)) {
                continue;
            }
            long mergedIntoId = 0L;
            for (int m = 0; m < this.matches.size(); m += MATCH_ENTRY_SIZE) {
                if (this.matches.get(m + 1) == frontId) {
                    mergedIntoId = this.componentFronts.get((int) this.matches.get(m));
                    break;
                }
            }
            this.dissolve(world, frontId, mergedIntoId);
            world.obtainEntity(warId).remove(this.ecsConstants.warFront(), frontId);
            war = world.obtainEntityView(warId);
        }
    }

    private void dissolve(World world, long frontId, long mergedIntoId) {
        FrontMutView front = world.obtainEntityView(frontId).getMutView(Front.class);
        front.attackerProvinces(0);
        front.defenderProvinces(0);
        front.mergedIntoId(mergedIntoId);
    }

    private void applyPairs(World world, long warId) {
        long onFront = this.ecsConstants.onFront();
        for (int p = 0; p < this.provinceIds.length; p++) {
            int component = this.components[p];
            long oldFrontId = this.oldFronts[p];
            long frontId = component >= 0 ? this.componentFronts.get(component) : 0L;
            if (oldFrontId == frontId) {
                continue;
            }
            if (oldFrontId != 0) {
                world.obtainEntity(this.provinceIds[p]).remove(onFront, oldFrontId);
            }
            if (frontId != 0) {
                world.obtainEntity(this.provinceIds[p]).add(onFront, frontId);
            }
        }
        for (int p = 0; p < this.oldPairs.size(); p += OLD_ENTRY_SIZE) {
            if (this.oldPairs.get(p + 2) == warId) {
                this.oldFronts[(int) this.oldPairs.get(p)] = 0L;
                this.oldPairs.set(p + 2, -1L);
            }
        }
    }

    private void removeStalePairs(World world) {
        long onFront = this.ecsConstants.onFront();
        for (int p = 0; p < this.oldPairs.size(); p += OLD_ENTRY_SIZE) {
            if (this.oldPairs.get(p + 2) == -1L) {
                continue;
            }
            long frontId = this.oldPairs.get(p + 1);
            world.obtainEntity(this.provinceIds[(int) this.oldPairs.get(p)]).remove(onFront, frontId);
            if (world.isAlive(frontId)) {
                this.dissolve(world, frontId, 0L);
            }
        }
    }
}
