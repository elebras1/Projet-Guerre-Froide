package com.populaire.projetguerrefroide.system.event;

import com.populaire.projetguerrefroide.component.CountryModifierEffects;
import com.populaire.projetguerrefroide.component.CountryModifierEffectsMutView;
import com.populaire.projetguerrefroide.component.EventModifier;
import com.populaire.projetguerrefroide.component.EventModifierType;
import com.populaire.projetguerrefroide.component.EventModifierTypeView;
import com.populaire.projetguerrefroide.component.EventModifierView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class CountryModifierSystem {
    private final EcsConstants ecsConstants;
    private final long eventModifierId;

    public CountryModifierSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.eventModifierId = ecsWorld.component(EventModifier.class);
        ecsWorld.system("CountryModifierSystem")
            .kind(phaseId)
            .with(CountryModifierEffects.class)
            .iter(this::sum);
    }

    private void sum(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        Field<CountryModifierEffects> effectsField = iter.field(CountryModifierEffects.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            long countryId = iter.entity(i);
            float organisation = 0f;
            float exhaustionMilitancy = 0f;
            for (int m = 0; ; m++) {
                EntityView country = world.obtainEntityView(countryId);
                long modifierId = country.target(this.eventModifierId, m);
                if (modifierId == 0) {
                    break;
                }
                int remainingDays = country.<EventModifierView>getView(EventModifier.class, modifierId).endDay() - today;
                EntityView modifier = world.obtainEntityView(modifierId);
                if (!modifier.has(EventModifierType.class)) {
                    continue;
                }
                EventModifierTypeView type = modifier.getView(EventModifierType.class);
                float share = CountryModifierUtils.share(remainingDays, type.fadeDays());
                organisation += type.organisation() * share;
                exhaustionMilitancy += type.exhaustionMilitancy() * share;
            }
            CountryModifierEffectsMutView effects = effectsField.getMutView(i);
            effects.organisation(organisation);
            effects.exhaustionMilitancy(exhaustionMilitancy);
        }
    }
}
