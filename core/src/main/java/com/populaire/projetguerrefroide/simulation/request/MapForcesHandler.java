package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongObjectMap;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.Unit;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.UnitView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.MapForces;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

public final class MapForcesHandler extends RequestHandler<MapForces> {
    private final FlecsSystem formationsSystem;
    private final FlecsSystem unitsSystem;
    private final LongIntMap formationPositions = new LongIntMap();
    private final LongObjectMap<String> formationNames = new LongObjectMap<>();
    private final LongObjectMap<String> typeNames = new LongObjectMap<>();
    private MapForces response;
    private int today;

    public MapForcesHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.formationsSystem = this.ecsWorld.system("MapForcesFormationsRequest")
            .kind(0)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class).optional()
            .with(FormationBattle.class).optional()
            .iter(this::collectFormations);
        this.unitsSystem = this.ecsWorld.system("MapForcesUnitsRequest")
            .kind(0)
            .with(UnitInstance.class)
            .iter(this::collectUnits);
    }

    @Override
    protected boolean fill(RequestParams params, MapForces response) {
        response.clear();
        this.response = response;
        this.today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        this.formationPositions.clear();
        this.formationsSystem.run();
        this.unitsSystem.run();
        this.response = null;
        return true;
    }

    private void collectFormations(Iter iter) {
        boolean assigned = iter.isSet(2);
        boolean fighting = iter.isSet(3);
        long landForceTag = this.ecsConstants.landForceTag();
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            FormationView formation = formationField.getMutView(i);
            FormationStrengthView strength = strengthField.getMutView(i);
            if (formation.forceTypeTagId() != landForceTag || strength.units() == 0) {
                continue;
            }
            long formationId = iter.entity(i);
            long provinceId = formation.provinceId();
            int countryIndex = this.countryIndex(formation.countryId());
            String nameId = this.formationNames.get(formationId);
            if (nameId == null) {
                nameId = formation.nameId();
                this.formationNames.put(formationId, nameId);
            }
            int activity = MapForces.NONE;
            EntityView entity = this.ecsWorld.obtainEntityView(formationId);
            if (entity.has(this.ecsConstants.formationRouted())) {
                activity = MapForces.ROUTED;
            } else if (fighting) {
                activity = MapForces.BATTLE;
            } else if (assigned) {
                FormationAssignmentView assignment = entity.getView(FormationAssignment.class);
                if (!WarUtils.arrived(assignment, provinceId, this.today)) {
                    activity = MapForces.MOVING;
                } else if (assignment.order() == WarUtils.ORDER_ADVANCE) {
                    activity = MapForces.ADVANCING;
                } else if (this.ecsWorld.obtainEntityView(assignment.targetId()).has(Front.class)) {
                    activity = MapForces.HOLDING;
                }
            }
            int position = this.response.addFormation(formationId, nameId, this.catalog.provinces().indexOf(provinceId), countryIndex, activity);
            this.formationPositions.put(formationId, position);
        }
    }

    private void collectUnits(Iter iter) {
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            int position = this.formationPositions.getOrDefault(unit.formationId(), -1);
            if (position < 0) {
                continue;
            }
            long typeId = unit.typeId();
            String typeName = this.typeNames.get(typeId);
            if (typeName == null) {
                typeName = this.ecsWorld.obtainEntityView(typeId).name();
                this.typeNames.put(typeId, typeName);
            }
            UnitView type = this.ecsWorld.obtainEntityView(typeId).getView(Unit.class);
            this.response.offerType(position, typeName, type.priority());
        }
    }
}
