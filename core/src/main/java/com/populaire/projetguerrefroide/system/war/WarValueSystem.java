package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryExhaustion;
import com.populaire.projetguerrefroide.component.CountryExhaustionMutView;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarMutView;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.CAPITAL_PROVINCE_VALUE;

public class WarValueSystem {
    private final EcsConstants ecsConstants;

    public WarValueSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("WarValueSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(ProvinceMilitary.class)
            .iter(this::value);
    }

    private void value(Iter iter) {
        World world = iter.stage();
        if (world.count(War.class) == 0) {
            return;
        }
        Field<Province> provinceField = iter.field(Province.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ProvinceView province = provinceField.getMutView(i);
            long ownerId = province.ownerId();
            if (!WarUtils.atWar(world, this.ecsConstants, ownerId)) {
                continue;
            }
            long provinceId = iter.entity(i);
            long controllerId = province.controllerId();
            long capitalId = world.obtainEntityView(ownerId).<CountryView>getView(Country.class).capitalId();
            float value = (float) ((long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount());
            if (capitalId == provinceId) {
                value *= CAPITAL_PROVINCE_VALUE;
            }
            CountryExhaustionMutView exhaustion = world.obtainEntityView(ownerId).getMutView(CountryExhaustion.class);
            exhaustion.ownedValue(exhaustion.ownedValue() + value);
            if (controllerId != ownerId && WarUtils.atWar(world, this.ecsConstants, ownerId, controllerId)) {
                exhaustion.occupiedValue(exhaustion.occupiedValue() + value);
            }
            for (int w = 0; ; w++) {
                long warId = WarUtils.war(world, this.ecsConstants, ownerId, w);
                if (warId == 0) {
                    break;
                }
                this.count(world, warId, provinceField.getMutView(i), ownerId, controllerId, value);
            }
        }
    }

    private void count(World world, long warId, ProvinceView province, long ownerId, long controllerId, float value) {
        int controllerSide = controllerId == 0 ? WarUtils.NO_SIDE : WarUtils.side(world, this.ecsConstants, controllerId, warId);
        WarMutView war = world.obtainEntityView(warId).getMutView(War.class);
        if (war.attackerId() == ownerId) {
            war.attackerValue(war.attackerValue() + value);
            if (controllerSide == WarUtils.DEFENDER) {
                war.attackerOccupied(war.attackerOccupied() + value);
            }
        }
        if (war.defenderId() == ownerId) {
            war.defenderValue(war.defenderValue() + value);
            if (controllerSide == WarUtils.ATTACKER) {
                war.defenderOccupied(war.defenderOccupied() + value);
            }
        }
        WarGoal goal = WarUtils.goal(war.goalType());
        if (goal == WarGoal.CEDE_CORES && ownerId == war.goalTargetId() && WarUtils.hasCore(province, war.attackerId())) {
            war.goalValue(war.goalValue() + value);
        } else if (goal == WarGoal.LIBERATE) {
            if (ownerId == war.goalSubjectId()) {
                war.goalValue(war.goalValue() + value);
            }
            if (DiplomacyUtils.overlord(world, this.ecsConstants, ownerId) == war.goalTargetId()) {
                war.dependentsValue(war.dependentsValue() + value);
            }
        }
    }
}
