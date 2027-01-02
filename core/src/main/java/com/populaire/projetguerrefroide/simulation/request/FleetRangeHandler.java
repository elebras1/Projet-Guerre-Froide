package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.FloatList;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.SeaZone;
import com.populaire.projetguerrefroide.component.SeaZoneView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.FleetRange;
import com.populaire.projetguerrefroide.simulation.SeaSearch;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;

public final class FleetRangeHandler extends RequestHandler<FleetRange> {
    private final SeaSearch seaSearch;
    private final FloatList distances = new FloatList();

    public FleetRangeHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.seaSearch = new SeaSearch(this.ecsConstants);
    }

    @Override
    protected boolean fill(RequestParams params, FleetRange response) {
        int zoneCount = this.catalog.seaZones().size();
        response.clear(params.id(), zoneCount);
        long formationId = params.id();
        if (formationId == 0 || !this.ecsWorld.isAlive(formationId)) {
            return false;
        }
        EntityView formation = this.ecsWorld.obtainEntityView(formationId);
        if (!formation.has(FormationStrength.class) || formation.<FormationView>getView(Formation.class).forceTypeTagId() != this.ecsConstants.seaForceTag()) {
            return false;
        }
        FormationStrengthView strength = formation.getView(FormationStrength.class);
        if (strength.units() == 0) {
            return false;
        }
        this.distances.clear();
        for (int zone = 0; zone < zoneCount; zone++) {
            this.distances.add(SeaSearch.UNREACHABLE);
        }
        this.seaSearch.zones(this.ecsWorld, this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).baseId(), this.distances);
        for (int zone = 0; zone < zoneCount; zone++) {
            float distance = this.distances.get(this.ecsWorld.obtainEntityView(this.catalog.seaZones().entityId(zone)).<SeaZoneView>getView(SeaZone.class).index());
            if (distance != SeaSearch.UNREACHABLE) {
                response.setZone(zone, WarUtils.presence(strength, distance), WarUtils.sailingDays(distance, strength.speeds(0)));
            }
        }
        return true;
    }
}
