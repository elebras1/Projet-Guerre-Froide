package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.Unit;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.UnitView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_TERRAINS;

public class FormationStrengthSystem {

    public FormationStrengthSystem(World ecsWorld, long phaseId, boolean initial) {
        ecsWorld.system(initial ? "FormationStrengthInitializationSystem" : "FormationStrengthSystem")
            .kind(phaseId)
            .with(UnitInstance.class)
            .without(AirWing.class)
            .iter(this::spread);
    }

    private void spread(Iter iter) {
        World world = iter.stage();
        long formationId = 0;
        FormationStrengthMutView formation = null;
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            if (unit.formationId() != formationId) {
                formationId = unit.formationId();
                formation = world.obtainEntityView(formationId).getMutView(FormationStrength.class);
            }
            UnitView type = world.obtainEntityView(unit.typeId()).getView(Unit.class);
            boolean first = formation.units() == 0;
            for (int t = 0; t < MAX_TERRAINS; t++) {
                float speed = type.maximumSpeed() * (1f + type.terrainMovement(t));
                formation.speeds(t, first ? speed : Math.min(formation.speeds(t), speed));
            }
            float strength = unit.strength();
            formation.units(formation.units() + 1);
            formation.strength(formation.strength() + strength);
            formation.organisation(formation.organisation() + unit.organisation());
            formation.attack(formation.attack() + strength * type.attack());
            formation.defence(formation.defence() + strength * type.defence());
        }
    }
}
