package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.CountryWarSupport;
import com.populaire.projetguerrefroide.component.CountryWarSupportMutView;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.CAPITULATION_WAR_SUPPORT;

public class WarCapitulationSystem {
    private final EcsConstants ecsConstants;

    public WarCapitulationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("WarCapitulationSystem")
            .kind(phaseId)
            .with(CountryWarSupport.class)
            .write(PeaceTreaty.class)
            .iter(this::capitulate);
    }

    private void capitulate(Iter iter) {
        World world = iter.stage();
        Field<CountryWarSupport> supportField = iter.field(CountryWarSupport.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            if (supportField.<CountryWarSupportMutView>getMutView(i).value() > CAPITULATION_WAR_SUPPORT) {
                continue;
            }
            long countryId = iter.entity(i);
            for (int w = 0; ; w++) {
                long warId = WarUtils.war(world, this.ecsConstants, countryId, w);
                if (warId == 0) {
                    break;
                }
                EntityView warEntity = world.obtainEntityView(warId);
                if (warEntity.has(PeaceTreaty.class)) {
                    continue;
                }
                WarView war = warEntity.getView(War.class);
                boolean leader = war.defenderId() == countryId || war.attackerId() == countryId;
                if (leader && WarUtils.civilWar(war)) {
                    continue;
                }
                if (war.defenderId() == countryId) {
                    WarUtils.sign(world, warId, war.goalType(), war.goalSubjectId());
                } else if (war.attackerId() == countryId) {
                    WarUtils.sign(world, warId, WarGoal.STATUS_QUO.ordinal(), 0L);
                } else {
                    WarUtils.withdraw(world, this.ecsConstants, warId, countryId);
                }
            }
        }
    }
}
