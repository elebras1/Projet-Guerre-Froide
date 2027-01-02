package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongFloatMap;
import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongObjectMap;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontView;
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
    private final LongIntMap formationPriorities = new LongIntMap();
    private final LongObjectMap<String> formationTypes = new LongObjectMap<>();
    private final LongObjectMap<String> formationNames = new LongObjectMap<>();
    private final LongObjectMap<String> typeNames = new LongObjectMap<>();
    private final LongFloatMap formationMen = new LongFloatMap();
    private final LongIntMap countryCamps = new LongIntMap();
    private final LongIntMap frontIndexes = new LongIntMap();
    private MapForces response;
    private long playerId;
    private int today;

    public MapForcesHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.formationsSystem = this.ecsWorld.system("MapForcesFormationsRequest")
            .kind(0)
            .with(Formation.class)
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
        this.playerId = this.state.playerCountryId();
        if (this.playerId == 0) {
            return false;
        }
        this.response = response;
        this.today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        this.formationPriorities.clear();
        this.formationTypes.clear();
        this.formationMen.clear();
        this.countryCamps.clear();
        this.frontIndexes.clear();
        this.unitsSystem.run();
        this.formationsSystem.run();
        this.response = null;
        return true;
    }

    private void collectFormations(Iter iter) {
        boolean assigned = iter.isSet(1);
        boolean fighting = iter.isSet(2);
        long landForceTag = this.ecsConstants.landForceTag();
        long seaForceTag = this.ecsConstants.seaForceTag();
        Field<Formation> formationField = iter.field(Formation.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            FormationView formation = formationField.getMutView(i);
            long formationId = iter.entity(i);
            String type = this.formationTypes.get(formationId);
            boolean fleet = formation.forceTypeTagId() == seaForceTag;
            if ((formation.forceTypeTagId() != landForceTag && !fleet) || type == null) {
                continue;
            }
            long provinceId = formation.provinceId();
            long countryId = formation.countryId();
            int camp = this.camp(countryId);
            if (camp < 0) {
                continue;
            }
            int front = fleet ? MapForces.NO_FRONT : this.front(provinceId, countryId);
            if (camp == MapForces.ENEMY_CAMP && front == MapForces.NO_FRONT && !(fighting && this.playerBattle(provinceId))) {
                continue;
            }
            int countryIndex = this.countryIndex(countryId);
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
            this.response.addFormation(formationId, nameId, this.catalog.provinces().mapIndexOf(provinceId), countryIndex, activity, type, this.formationPriorities.get(formationId), camp, front, fleet, this.formationMen.get(formationId));
        }
    }

    private int camp(long countryId) {
        int camp = this.countryCamps.getOrDefault(countryId, Integer.MIN_VALUE);
        if (camp != Integer.MIN_VALUE) {
            return camp;
        }
        camp = countryId == this.playerId ? MapForces.OWN_CAMP : -1;
        for (int w = 0; ; w++) {
            long warId = WarUtils.war(this.ecsWorld, this.ecsConstants, this.playerId, w);
            if (warId == 0) {
                break;
            }
            int side = WarUtils.side(this.ecsWorld, this.ecsConstants, countryId, warId);
            if (side == WarUtils.NO_SIDE) {
                continue;
            }
            if (side != WarUtils.side(this.ecsWorld, this.ecsConstants, this.playerId, warId)) {
                camp = MapForces.ENEMY_CAMP;
                break;
            }
            camp = MapForces.OWN_CAMP;
        }
        this.countryCamps.put(countryId, camp);
        return camp;
    }

    private int front(long provinceId, long countryId) {
        for (int k = 0; ; k++) {
            long frontId = this.ecsWorld.obtainEntityView(provinceId).target(this.ecsConstants.onFront(), k);
            if (frontId == 0) {
                return MapForces.NO_FRONT;
            }
            long warId = this.ecsWorld.obtainEntityView(frontId).<FrontView>getView(Front.class).warId();
            if (WarUtils.side(this.ecsWorld, this.ecsConstants, this.playerId, warId) == WarUtils.NO_SIDE
                || WarUtils.side(this.ecsWorld, this.ecsConstants, countryId, warId) == WarUtils.NO_SIDE) {
                continue;
            }
            int front = this.frontIndexes.getOrDefault(frontId, this.frontIndexes.size());
            this.frontIndexes.put(frontId, front);
            return front;
        }
    }

    private boolean playerBattle(long provinceId) {
        EntityView province = this.ecsWorld.obtainEntityView(provinceId);
        if (!province.has(Battle.class)) {
            return false;
        }
        long warId = province.<BattleView>getView(Battle.class).warId();
        return WarUtils.side(this.ecsWorld, this.ecsConstants, this.playerId, warId) != WarUtils.NO_SIDE;
    }

    private void collectUnits(Iter iter) {
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            long typeId = unit.typeId();
            String typeName = this.typeNames.get(typeId);
            if (typeName == null) {
                typeName = this.ecsWorld.obtainEntityView(typeId).name();
                this.typeNames.put(typeId, typeName);
            }
            UnitView type = this.ecsWorld.obtainEntityView(typeId).getView(Unit.class);
            long formationId = unit.formationId();
            float crew = 0f;
            for (int c = 0; c < type.crewAmountsLength(); c++) {
                crew += type.crewAmounts(c);
            }
            this.formationMen.put(formationId, this.formationMen.getOrDefault(formationId, 0f) + crew * unit.strength());
            if (type.priority() > this.formationPriorities.getOrDefault(formationId, Integer.MIN_VALUE)) {
                this.formationPriorities.put(formationId, type.priority());
                this.formationTypes.put(formationId, typeName);
            }
        }
    }
}
