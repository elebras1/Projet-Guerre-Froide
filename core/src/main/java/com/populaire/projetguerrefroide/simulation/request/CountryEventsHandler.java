package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.PendingEvent;
import com.populaire.projetguerrefroide.component.PendingEventView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.CountryEvents;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.event.DecisionDefinition;
import com.populaire.projetguerrefroide.system.event.EventEngine;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

import java.util.List;

public final class CountryEventsHandler extends RequestHandler<CountryEvents> {
    private final EventEngine eventEngine;
    private final FlecsSystem pendingSystem;
    private CountryEvents response;
    private long countryId;

    public CountryEventsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header, EventEngine eventEngine) {
        super(simulationContext, state, header);
        this.eventEngine = eventEngine;
        this.pendingSystem = this.ecsWorld.system("CountryEventsRequest")
            .kind(0)
            .with(PendingEvent.class)
            .iter(this::collect);
    }

    @Override
    protected boolean fill(RequestParams params, CountryEvents response) {
        response.clear();
        this.countryId = this.state.playerCountryId();
        if (this.countryId == 0 || !this.state.economyInitialized()) {
            return false;
        }
        this.response = response;
        this.pendingSystem.run();
        List<DecisionDefinition> decisions = this.eventEngine.registry().decisions();
        for (int d = 0; d < decisions.size(); d++) {
            DecisionDefinition decision = decisions.get(d);
            int decisionState = this.eventEngine.decisionState(this.countryId, decision);
            if (decisionState != EventEngine.DECISION_HIDDEN) {
                response.addDecision(this.catalog.events().decisionIndexOf(decision.entityId()), decisionState);
            }
        }
        return true;
    }

    private void collect(Iter iter) {
        Field<PendingEvent> pendingField = iter.field(PendingEvent.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            PendingEventView pending = pendingField.getMutView(i);
            if (pending.waiting() && pending.countryId() == this.countryId) {
                this.response.addPending(iter.entity(i), this.catalog.events().eventIndexOf(pending.eventId()), this.countryIndex(pending.fromCountryId()), pending.day(),
                    pending.deadlineDay(), pending.defaultOption(), pending.resolved());
            }
        }
    }
}
