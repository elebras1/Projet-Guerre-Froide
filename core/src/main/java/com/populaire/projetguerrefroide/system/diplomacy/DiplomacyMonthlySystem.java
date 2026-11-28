package com.populaire.projetguerrefroide.system.diplomacy;

import com.populaire.projetguerrefroide.component.CountryDiplomacy;
import com.populaire.projetguerrefroide.component.CountryDiplomacyMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_INFLUENCE;
import static com.populaire.projetguerrefroide.simulation.Constants.MONTHLY_INFLUENCE;

public class DiplomacyMonthlySystem {
    private final EcsConstants ecsConstants;

    public DiplomacyMonthlySystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("DiplomacyMonthlySystem")
            .kind(phaseId)
            .with(CountryDiplomacy.class)
            .iter(this::update);
    }

    private void update(Iter iter) {
        World world = iter.stage();
        if (!PoliticsUtils.isPoliticsDay(world, this.ecsConstants)) {
            return;
        }
        Field<CountryDiplomacy> diplomacyField = iter.field(CountryDiplomacy.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            if (!DiplomacyUtils.sovereign(world, this.ecsConstants, iter.entity(i))) {
                continue;
            }
            CountryDiplomacyMutView diplomacy = diplomacyField.getMutView(i);
            diplomacy.influence(Math.min(diplomacy.influence() + MONTHLY_INFLUENCE, MAX_INFLUENCE));
        }
    }
}
