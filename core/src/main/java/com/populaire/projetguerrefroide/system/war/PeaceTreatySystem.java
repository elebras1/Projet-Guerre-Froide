package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.PeaceTreatyView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class PeaceTreatySystem {
    private final EcsConstants ecsConstants;

    public PeaceTreatySystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("PeaceTreatySystem")
            .kind(phaseId)
            .with(War.class)
            .with(PeaceTreaty.class)
            .iter(this::apply);
    }

    private void apply(Iter iter) {
        World world = iter.stage();
        Field<War> warField = iter.field(War.class, 0);
        Field<PeaceTreaty> treatyField = iter.field(PeaceTreaty.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            WarView war = warField.getMutView(i);
            PeaceTreatyView treaty = treatyField.getMutView(i);
            switch (WarUtils.goal(treaty.goalType())) {
                case LIBERATE -> DiplomacyUtils.free(world, this.ecsConstants, treaty.subjectId());
                case PROTECTORATE -> DiplomacyUtils.makeProtectorate(world, this.ecsConstants, war.attackerId(), war.defenderId());
                case CEDE_CORES, STATUS_QUO, CIVIL_WAR, ARMISTICE -> { }
            }
        }
    }
}
