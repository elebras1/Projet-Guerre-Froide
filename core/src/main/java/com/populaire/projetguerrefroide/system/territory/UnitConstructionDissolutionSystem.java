package com.populaire.projetguerrefroide.system.territory;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;

import static com.populaire.projetguerrefroide.simulation.Constants.STATE_OWNER;

public class UnitConstructionDissolutionSystem {

    public UnitConstructionDissolutionSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("UnitConstructionDissolutionSystem")
            .kind(phaseId)
            .with(UnitConstruction.class)
            .read(CountryDissolution.class)
            .iter(this::cancel);
    }

    private void cancel(Iter iter) {
        World world = iter.stage();
        if (world.count(CountryDissolution.class) == 0) {
            return;
        }
        Field<UnitConstruction> constructionField = iter.field(UnitConstruction.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitConstructionView construction = constructionField.getMutView(i);
            EntityView country = world.obtainEntityView(construction.countryId());
            if (!country.has(CountryDissolution.class)) {
                continue;
            }
            CountryInvestmentMutView investment = country.getMutView(CountryInvestment.class);
            investment.committed(STATE_OWNER, Math.max(0.0, investment.committed(STATE_OWNER) - construction.committedCost()));
            world.obtainEntityView(iter.entity(i)).destruct();
        }
    }
}
