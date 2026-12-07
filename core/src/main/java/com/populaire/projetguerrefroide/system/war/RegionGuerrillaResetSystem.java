package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.RegionGuerrilla;
import com.populaire.projetguerrefroide.component.RegionGuerrillaMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class RegionGuerrillaResetSystem {
    private final EcsConstants ecsConstants;

    public RegionGuerrillaResetSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("RegionGuerrillaResetSystem")
            .kind(phaseId)
            .with(RegionGuerrilla.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        World world = iter.stage();
        if (PoliticsUtils.today(world, this.ecsConstants) % MILITARY_AI_DAYS != 0) {
            return;
        }
        Field<RegionGuerrilla> guerrillaField = iter.field(RegionGuerrilla.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            RegionGuerrillaMutView guerrilla = guerrillaField.getMutView(i);
            for (int k = 0; k < guerrilla.supportersLength(); k++) {
                guerrilla.supporters(k, 0f);
            }
            guerrilla.population(0L);
            guerrilla.controllerId(0L);
            guerrilla.contested(false);
            guerrilla.countryId(0L);
            guerrilla.occupierId(0L);
            guerrilla.provinceId(0L);
            guerrilla.guerrillaStrength(0f);
            guerrilla.occupierStrength(0f);
        }
    }
}
