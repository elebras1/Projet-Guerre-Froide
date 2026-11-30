package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.FloatList;
import com.github.tommyettinger.ds.IntList;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.CountryRebellion;
import com.populaire.projetguerrefroide.component.CountryRebellionView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationOrderMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.util.collection.LongObjectSlotMap;
import com.populaire.projetguerrefroide.util.collection.ObjectPool;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.AI_ADVANCE_RATIO;
import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class FrontAiSystem {
    private final EcsConstants ecsConstants;
    private final LongObjectSlotMap<LongList> formationsByCountry = new LongObjectSlotMap<>();
    private final ObjectPool<LongList> formationListPool = new ObjectPool<>(LongList::new, LongList::clear);
    private final LongList frontIds = new LongList();
    private final FloatList weights = new FloatList();
    private final FloatList desired = new FloatList();
    private final FloatList allocated = new FloatList();
    private final IntList orders = new IntList();
    private final LongList targets = new LongList();

    public FrontAiSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FrontAiSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .without(ecsConstants.formationRouted())
            .write(FormationOrder.class)
            .run(this::command);
    }

    private void command(Iter iter) {
        World world = iter.stage();
        boolean active = PoliticsUtils.today(world, this.ecsConstants) % MILITARY_AI_DAYS == 0;
        long landForceTag = this.ecsConstants.landForceTag();
        this.formationListPool.releaseAll();
        this.formationsByCountry.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            Field<Formation> formationField = iter.field(Formation.class, 0);
            Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
            for (int i = 0; i < iter.count(); i++) {
                FormationView formation = formationField.getMutView(i);
                if (formation.forceTypeTagId() != landForceTag || strengthField.<FormationStrengthMutView>getMutView(i).units() == 0) {
                    continue;
                }
                long countryId = formation.countryId();
                LongList formations = this.formationsByCountry.get(countryId);
                if (formations == null) {
                    formations = this.formationListPool.obtain();
                    this.formationsByCountry.put(countryId, formations);
                }
                formations.add(iter.entity(i));
            }
        }
        if (!active) {
            return;
        }
        for (int slot = 0; slot < this.formationsByCountry.slotCount(); slot++) {
            long countryId = this.formationsByCountry.slotKey(slot);
            if (countryId == 0) {
                continue;
            }
            LongList formations = this.formationsByCountry.slotValue(slot);
            if (WarUtils.atWar(world, this.ecsConstants, countryId)) {
                this.distribute(world, countryId, formations);
            } else {
                this.suppress(world, countryId, formations);
            }
        }
    }

    private void distribute(World world, long countryId, LongList formations) {
        this.collectFronts(world, countryId);
        int frontCount = this.frontIds.size();
        if (frontCount == 0) {
            return;
        }
        long garrisonId = this.garrison(world, countryId, formations);
        long capitalRegionId = garrisonId == 0 ? 0L : WarUtils.capitalRegion(world, countryId);
        this.targets.clear();
        for (int i = 0; i < formations.size(); i++) {
            this.targets.add(formations.get(i) == garrisonId ? capitalRegionId : 0L);
        }
        float total = 0f;
        float weightSum = 0f;
        for (int f = 0; f < frontCount; f++) {
            weightSum += this.weights.get(f);
        }
        for (int i = 0; i < formations.size(); i++) {
            if (this.targets.get(i) == 0) {
                total += this.strength(world, formations.get(i));
            }
        }
        this.desired.clear();
        this.allocated.clear();
        for (int f = 0; f < frontCount; f++) {
            this.desired.add(total * this.weights.get(f) / weightSum);
            this.allocated.add(0f);
        }
        for (int i = 0; i < formations.size(); i++) {
            if (this.targets.get(i) != 0) {
                continue;
            }
            long formationId = formations.get(i);
            int front = this.currentFront(world, formationId);
            boolean engaged = world.obtainEntityView(formationId).has(FormationBattle.class);
            if (front >= 0 && (engaged || this.allocated.get(front) < this.desired.get(front))) {
                this.allocated.set(front, this.allocated.get(front) + this.strength(world, formationId));
                this.targets.set(i, this.frontIds.get(front));
            }
        }
        for (int i = 0; i < formations.size(); i++) {
            long formationId = formations.get(i);
            if (this.targets.get(i) != 0 || world.obtainEntityView(formationId).has(FormationBattle.class)) {
                continue;
            }
            int best = 0;
            for (int f = 1; f < frontCount; f++) {
                if (this.desired.get(f) - this.allocated.get(f) > this.desired.get(best) - this.allocated.get(best)) {
                    best = f;
                }
            }
            this.allocated.set(best, this.allocated.get(best) + this.strength(world, formationId));
            this.targets.set(i, this.frontIds.get(best));
        }
        for (int i = 0; i < formations.size(); i++) {
            long formationId = formations.get(i);
            long target = this.targets.get(i);
            int front = this.frontIds.indexOf(target);
            this.order(world, formationId, target, front >= 0 ? this.orders.get(front) : WarUtils.ORDER_HOLD);
        }
    }

    private void collectFronts(World world, long countryId) {
        this.frontIds.clear();
        this.weights.clear();
        this.orders.clear();
        float enemyStrengthSum = 0f;
        for (int w = 0; ; w++) {
            long warId = WarUtils.war(world, this.ecsConstants, countryId, w);
            if (warId == 0) {
                break;
            }
            int side = WarUtils.side(world, this.ecsConstants, countryId, warId);
            for (int k = 0; ; k++) {
                long frontId = world.obtainEntityView(warId).target(this.ecsConstants.warFront(), k);
                if (frontId == 0) {
                    break;
                }
                FrontView front = world.obtainEntityView(frontId).getView(Front.class);
                boolean attacker = side == WarUtils.ATTACKER;
                float ownStrength = attacker ? front.attackerStrength() : front.defenderStrength();
                float enemyStrength = attacker ? front.defenderStrength() : front.attackerStrength();
                int enemyProvinces = attacker ? front.defenderProvinces() : front.attackerProvinces();
                if (enemyProvinces == 0) {
                    continue;
                }
                this.frontIds.add(frontId);
                this.weights.add(enemyStrength);
                this.orders.add(ownStrength > AI_ADVANCE_RATIO * enemyStrength ? WarUtils.ORDER_ADVANCE : WarUtils.ORDER_HOLD);
                enemyStrengthSum += enemyStrength;
            }
        }
        if (enemyStrengthSum > 0f) {
            return;
        }
        for (int f = 0; f < this.frontIds.size(); f++) {
            FrontView front = world.obtainEntityView(this.frontIds.get(f)).getView(Front.class);
            int side = WarUtils.side(world, this.ecsConstants, countryId, front.warId());
            front = world.obtainEntityView(this.frontIds.get(f)).getView(Front.class);
            this.weights.set(f, side == WarUtils.ATTACKER ? front.defenderProvinces() : front.attackerProvinces());
        }
    }

    private long garrison(World world, long countryId, LongList formations) {
        long capitalRegionId = WarUtils.capitalRegion(world, countryId);
        if (capitalRegionId == 0 || formations.size() < 2) {
            return 0L;
        }
        long smallestId = 0L;
        float smallest = Float.MAX_VALUE;
        for (int i = 0; i < formations.size(); i++) {
            long formationId = formations.get(i);
            EntityView formation = world.obtainEntityView(formationId);
            if (formation.has(FormationBattle.class)) {
                continue;
            }
            if (formation.has(FormationAssignment.class) && formation.<FormationAssignmentView>getView(FormationAssignment.class).targetId() == capitalRegionId) {
                return formationId;
            }
            float strength = this.strength(world, formationId);
            if (strength < smallest) {
                smallest = strength;
                smallestId = formationId;
            }
        }
        return smallestId;
    }

    private void suppress(World world, long countryId, LongList formations) {
        CountryRebellionView rebellion = world.obtainEntityView(countryId).getView(CountryRebellion.class);
        long regionId = rebellion.regionId();
        if (rebellion.provinces() == 0 || regionId == 0) {
            return;
        }
        long freeId = 0L;
        for (int i = 0; i < formations.size(); i++) {
            long formationId = formations.get(i);
            EntityView formation = world.obtainEntityView(formationId);
            if (formation.has(FormationAssignment.class)) {
                FormationAssignmentView assignment = formation.getView(FormationAssignment.class);
                if (assignment.targetId() == regionId) {
                    return;
                }
            } else if (freeId == 0L) {
                freeId = formationId;
            }
        }
        if (freeId != 0L) {
            this.order(world, freeId, regionId, WarUtils.ORDER_HOLD);
        }
    }

    private int currentFront(World world, long formationId) {
        EntityView formation = world.obtainEntityView(formationId);
        if (!formation.has(FormationAssignment.class)) {
            return -1;
        }
        return this.frontIds.indexOf(formation.<FormationAssignmentView>getView(FormationAssignment.class).targetId());
    }

    private float strength(World world, long formationId) {
        return world.obtainEntityView(formationId).<FormationStrengthView>getView(FormationStrength.class).strength();
    }

    private void order(World world, long formationId, long targetId, int order) {
        if (targetId == 0) {
            return;
        }
        EntityView formation = world.obtainEntityView(formationId);
        if (formation.has(FormationAssignment.class)) {
            FormationAssignmentView assignment = formation.getView(FormationAssignment.class);
            if (assignment.targetId() == targetId && assignment.order() == order) {
                return;
            }
        }
        FormationOrderMutView formationOrder = world.obtainEntityView(formationId).ensure(FormationOrder.class);
        formationOrder.targetId(targetId);
        formationOrder.order(order);
    }
}
