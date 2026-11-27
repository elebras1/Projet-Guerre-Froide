package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryPolitics;
import com.populaire.projetguerrefroide.component.CountryPoliticsMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.LAW_GROUP_COUNT;

public class LawEnactmentSystem {
    private final EcsConstants ecsConstants;
    private final long[] lawIds = new long[LAW_GROUP_COUNT];

    public LawEnactmentSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("LawEnactmentSystem")
            .kind(phaseId)
            .with(Country.class)
            .with(CountryPolitics.class)
            .iter(this::resolve);
    }

    private void resolve(Iter iter) {
        World world = iter.stage();
        if (!PoliticsUtils.isPoliticsDay(world, this.ecsConstants)) {
            return;
        }
        int today = PoliticsUtils.today(world, this.ecsConstants);
        Field<CountryPolitics> politicsField = iter.field(CountryPolitics.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            CountryPoliticsMutView politics = politicsField.getMutView(i);
            politics.pendingOppositionLawId(0);
            long lawId = politics.enactingLawId();
            if (lawId == 0 || today < politics.enactmentEndDay()) {
                continue;
            }
            boolean passed = politics.lawSupport() > 0f;
            politics.enactingLawId(0);
            politics.lastEnactedLawId(lawId);
            politics.lastEnactmentPassed(passed);
            politics.lastEnactmentDay(today);
            politics.lastEnactmentSupport(politics.lawSupport());
            if (passed) {
                politics.pendingOppositionLawId(lawId);
                PoliticsUtils.enact(world, this.ecsConstants, iter.entity(i), lawId, this.lawIds);
            }
        }
    }
}
