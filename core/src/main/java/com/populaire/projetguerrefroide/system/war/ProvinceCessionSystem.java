package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.PeaceTreatyView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesMutView;
import com.populaire.projetguerrefroide.component.RoutesView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.territory.TerritoryUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class ProvinceCessionSystem {
    private static final int ENTRY_SIZE = 3;
    private final EcsConstants ecsConstants;
    private final LongList civilWars = new LongList();
    private final LongList cessible = new LongList();
    private final LongList queue = new LongList();
    private int[] marks = new int[0];
    private int stamp;

    public ProvinceCessionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("ProvinceCessionSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(Routes.class)
            .write(ProvinceTransfer.class)
            .run(this::cede);
    }

    private void cede(Iter iter) {
        World world = iter.stage();
        boolean active = world.count(PeaceTreaty.class) > 0;
        this.civilWars.clear();
        this.cessible.clear();
        this.queue.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            Field<Province> provinceField = iter.field(Province.class, 0);
            Field<Routes> routesField = iter.field(Routes.class, 1);
            for (int i = 0; i < iter.count(); i++) {
                ProvinceView province = provinceField.getMutView(i);
                long provinceId = iter.entity(i);
                long ownerId = province.ownerId();
                long controllerId = province.controllerId();
                for (int w = 0; ; w++) {
                    long warId = WarUtils.war(world, this.ecsConstants, ownerId, w);
                    if (warId == 0) {
                        break;
                    }
                    EntityView war = world.obtainEntityView(warId);
                    if (!war.has(PeaceTreaty.class)) {
                        continue;
                    }
                    PeaceTreatyView treaty = war.getView(PeaceTreaty.class);
                    WarGoal goal = WarUtils.goal(treaty.goalType());
                    if (goal == WarGoal.CIVIL_WAR) {
                        this.collect(world, warId, treaty.subjectId(), provinceId, routesField.<RoutesMutView>getMutView(i).index(), province, ownerId, controllerId);
                        break;
                    }
                    if (goal == WarGoal.ARMISTICE) {
                        int ownerSide = WarUtils.side(world, this.ecsConstants, ownerId, warId);
                        if (controllerId != 0 && WarUtils.side(world, this.ecsConstants, controllerId, warId) == WarUtils.opposite(ownerSide)) {
                            TerritoryUtils.transfer(world, provinceId, controllerId);
                            break;
                        }
                        continue;
                    }
                    WarView data = war.getView(War.class);
                    if (goal == WarGoal.CEDE_CORES && ownerId == data.defenderId() && WarUtils.hasCore(province, data.attackerId()) && controllerId != 0
                        && WarUtils.side(world, this.ecsConstants, controllerId, warId) == WarUtils.ATTACKER) {
                        TerritoryUtils.transfer(world, provinceId, data.attackerId());
                        break;
                    }
                }
            }
        }
        if (this.civilWars.isEmpty()) {
            return;
        }
        int provinceCount = world.count(Routes.class);
        if (this.marks.length != provinceCount) {
            this.marks = new int[provinceCount];
        }
        for (int c = 0; c < this.civilWars.size(); c += 2) {
            this.cedeConnected(world, this.civilWars.get(c), this.civilWars.get(c + 1));
        }
    }

    private void collect(World world, long warId, long winnerId, long provinceId, int routesIndex, ProvinceView province, long ownerId, long controllerId) {
        if (this.civilWars.indexOf(warId) < 0) {
            this.civilWars.add(warId);
            this.civilWars.add(winnerId);
        }
        int winnerSide = WarUtils.side(world, this.ecsConstants, winnerId, warId);
        if (WarUtils.side(world, this.ecsConstants, ownerId, warId) == winnerSide || !WarUtils.hasCore(province, winnerId)) {
            return;
        }
        boolean held = controllerId != 0 && WarUtils.side(world, this.ecsConstants, controllerId, warId) == winnerSide;
        this.cessible.add(provinceId);
        this.cessible.add(warId);
        this.cessible.add(((long) routesIndex << 1) | (held ? 1L : 0L));
    }

    private void cedeConnected(World world, long warId, long winnerId) {
        this.stamp += 2;
        int cessibleMark = this.stamp - 1;
        int reachedMark = this.stamp;
        this.queue.clear();
        for (int e = 0; e < this.cessible.size(); e += ENTRY_SIZE) {
            if (this.cessible.get(e + 1) != warId) {
                continue;
            }
            long packed = this.cessible.get(e + 2);
            this.marks[(int) (packed >>> 1)] = cessibleMark;
        }
        for (int e = 0; e < this.cessible.size(); e += ENTRY_SIZE) {
            if (this.cessible.get(e + 1) == warId && (this.cessible.get(e + 2) & 1L) != 0L) {
                this.marks[(int) (this.cessible.get(e + 2) >>> 1)] = reachedMark;
                this.queue.add(this.cessible.get(e));
            }
        }
        int winnerSide = WarUtils.side(world, this.ecsConstants, winnerId, warId);
        for (int e = 0; e < this.cessible.size(); e += ENTRY_SIZE) {
            if (this.cessible.get(e + 1) != warId || this.marks[(int) (this.cessible.get(e + 2) >>> 1)] != cessibleMark) {
                continue;
            }
            RoutesView routes = world.obtainEntityView(this.cessible.get(e)).getView(Routes.class);
            for (int k = 0; k < routes.count(); k++) {
                if (routes.throughIds(k) == 0 && this.heldBy(world, routes.provinceIds(k), warId, winnerSide)) {
                    this.marks[(int) (this.cessible.get(e + 2) >>> 1)] = reachedMark;
                    this.queue.add(this.cessible.get(e));
                    break;
                }
            }
        }
        for (int head = 0; head < this.queue.size(); head++) {
            long provinceId = this.queue.get(head);
            TerritoryUtils.transfer(world, provinceId, winnerId);
            RoutesView routes = world.obtainEntityView(provinceId).getView(Routes.class);
            for (int k = 0; k < routes.count(); k++) {
                int next = routes.provinceIndexes(k);
                if (routes.throughIds(k) == 0 && this.marks[next] == cessibleMark) {
                    this.marks[next] = reachedMark;
                    this.queue.add(routes.provinceIds(k));
                }
            }
        }
    }

    private boolean heldBy(World world, long provinceId, long warId, int winnerSide) {
        long controllerId = world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).controllerId();
        return controllerId != 0 && WarUtils.side(world, this.ecsConstants, controllerId, warId) == winnerSide;
    }
}
