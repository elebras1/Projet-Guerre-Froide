package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.CountryMilitary;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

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
        long seaForceTag = this.ecsConstants.seaForceTag();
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
                long forceTypeTagId = formation.forceTypeTagId();
                long countryId = formation.countryId();
                long provinceId = formation.provinceId();
                boolean supplied = forceTypeTagId == landForceTag || (forceTypeTagId == seaForceTag && world.obtainEntityView(provinceId).has(Province.class));
                if (supplied && !formationEntity.has(FormationBattle.class) && !formationEntity.has(routed)) {
                    ceiling = MilitaryUtils.fillRatio(world.obtainEntityView(countryId).getView(CountryMilitary.class));
                    daily = WarUtils.dailyReinforcement(world, this.ecsConstants, countryId, provinceId);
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
}
