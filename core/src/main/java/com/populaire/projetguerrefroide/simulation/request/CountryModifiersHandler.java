package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.EventModifier;
import com.populaire.projetguerrefroide.component.EventModifierType;
import com.populaire.projetguerrefroide.component.EventModifierTypeView;
import com.populaire.projetguerrefroide.component.EventModifierView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.CountryModifiers;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.event.CountryModifierUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

public final class CountryModifiersHandler extends RequestHandler<CountryModifiers> {
    private final long eventModifierId;

    public CountryModifiersHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.eventModifierId = simulationContext.getEcsWorld().component(EventModifier.class);
    }

    @Override
    protected boolean fill(RequestParams params, CountryModifiers response) {
        response.clear();
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || !this.state.economyInitialized()) {
            return false;
        }
        World world = this.ecsWorld;
        int today = PoliticsUtils.today(world, this.ecsConstants);
        for (int m = 0; ; m++) {
            EntityView country = world.obtainEntityView(countryId);
            long modifierId = country.target(this.eventModifierId, m);
            if (modifierId == 0) {
                break;
            }
            int endDay = country.<EventModifierView>getView(EventModifier.class, modifierId).endDay();
            EntityView modifier = world.obtainEntityView(modifierId);
            if (!modifier.has(EventModifierType.class)) {
                continue;
            }
            EventModifierTypeView type = modifier.getView(EventModifierType.class);
            float share = CountryModifierUtils.share(endDay - today, type.fadeDays());
            response.add(this.catalog.modifiers().indexOf(modifierId), endDay, type.organisation() * share, type.exhaustionMilitancy() * share);
        }
        return true;
    }
}
