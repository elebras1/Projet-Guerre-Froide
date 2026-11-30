package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.CountryMilitary;
import com.populaire.projetguerrefroide.component.CountryMilitaryView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_CALENDAR_MONTH;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_ALLIED_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_CONTROLLED_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_HOME_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_HOSTILE_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_SPEED;

public class UnitReinforcementSystem {
    private final EcsConstants ecsConstants;

    public UnitReinforcementSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("UnitReinforcementSystem")
            .kind(phaseId)
            .with(UnitInstance.class)
            .without(AirWing.class)
            .iter(this::reinforce);
    }

    private void reinforce(Iter iter) {
        World world = iter.stage();
        long landForceTag = this.ecsConstants.landForceTag();
        long routed = this.ecsConstants.formationRouted();
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        long formationId = 0;
        float daily = 0f;
        float ceiling = 0f;
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceMutView unit = unitField.getMutView(i);
            if (unit.formationId() != formationId) {
                formationId = unit.formationId();
                EntityView formationEntity = world.obtainEntityView(formationId);
                FormationView formation = formationEntity.getView(Formation.class);
                daily = 0f;
                if (formation.forceTypeTagId() == landForceTag && !formationEntity.has(FormationBattle.class) && !formationEntity.has(routed)) {
                    long countryId = formation.countryId();
                    ProvinceView province = world.obtainEntityView(formation.provinceId()).getView(Province.class);
                    float location = this.location(world, countryId, province.controllerId(), province.ownerId());
                    CountryMilitaryView countryMilitary = world.obtainEntityView(countryId).getView(CountryMilitary.class);
                    ceiling = MilitaryUtils.fillRatio(countryMilitary);
                    daily = (float) (REINFORCE_SPEED * location * Math.clamp(countryMilitary.supplySatisfaction(), 0f, 1f) / DAYS_PER_CALENDAR_MONTH);
                }
            }
            float strength = unit.strength();
            if (daily == 0f || strength >= ceiling) {
                continue;
            }
            float reinforced = Math.min(ceiling, strength + daily);
            unit.experience(unit.experience() * strength / reinforced);
            unit.strength(reinforced);
        }
    }

    private float location(World world, long countryId, long controllerId, long ownerId) {
        if (controllerId == countryId) {
            return ownerId == countryId ? REINFORCE_HOME_FACTOR : REINFORCE_CONTROLLED_FACTOR;
        }
        if ((WarUtils.access(world, this.ecsConstants, countryId, controllerId, ownerId) & WarUtils.SAFE) != 0) {
            return REINFORCE_ALLIED_FACTOR;
        }
        return REINFORCE_HOSTILE_FACTOR;
    }
}
