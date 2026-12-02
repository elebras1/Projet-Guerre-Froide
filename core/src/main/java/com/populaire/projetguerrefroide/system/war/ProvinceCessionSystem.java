package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.PeaceTreatyView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.ProvinceView;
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
    private final EcsConstants ecsConstants;

    public ProvinceCessionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("ProvinceCessionSystem")
            .kind(phaseId)
            .with(Province.class)
            .write(ProvinceTransfer.class)
            .iter(this::cede);
    }

    private void cede(Iter iter) {
        World world = iter.stage();
        if (world.count(PeaceTreaty.class) == 0) {
            return;
        }
        Field<Province> provinceField = iter.field(Province.class, 0);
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
                WarView data = war.getView(War.class);
                if (WarUtils.goal(treaty.goalType()) == WarGoal.CEDE_CORES && ownerId == data.defenderId() && WarUtils.hasCore(province, data.attackerId()) && controllerId != 0
                    && WarUtils.side(world, this.ecsConstants, controllerId, warId) == WarUtils.ATTACKER) {
                    TerritoryUtils.transfer(world, provinceId, data.attackerId());
                    break;
                }
            }
        }
    }
}
