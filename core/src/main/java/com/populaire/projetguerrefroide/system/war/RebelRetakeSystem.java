package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class RebelRetakeSystem {
    private final EcsConstants ecsConstants;

    public RebelRetakeSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("RebelRetakeSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .without(FormationBattle.class)
            .iter(this::retake);
    }

    private void retake(Iter iter) {
        World world = iter.stage();
        long rebels = this.ecsConstants.rebels();
        long landForceTag = this.ecsConstants.landForceTag();
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            FormationView formation = formationField.getMutView(i);
            if (formation.forceTypeTagId() != landForceTag || strengthField.<FormationStrengthMutView>getMutView(i).strength() <= 0f) {
                continue;
            }
            long provinceId = formation.provinceId();
            ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
            long ownerId = province.ownerId();
            if (province.controllerId() == rebels && WarUtils.access(world, this.ecsConstants, formation.countryId(), rebels, ownerId) == WarUtils.ENTER) {
                WarUtils.occupy(world, this.ecsConstants, provinceId, ownerId);
            }
        }
    }
}
