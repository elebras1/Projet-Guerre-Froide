package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationOrderView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.SeaZone;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.FormationRoutes;
import com.populaire.projetguerrefroide.simulation.RouteSearch;
import com.populaire.projetguerrefroide.simulation.SeaSearch;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

public final class FormationRoutesHandler extends RequestHandler<FormationRoutes> {
    private final FlecsSystem formationsSystem;
    private final RouteSearch routeSearch;
    private final SeaSearch seaSearch;
    private final LongList provinceIds = new LongList();
    private final LongIntMap knownRoutes = new LongIntMap();
    private FormationRoutes current = new FormationRoutes();
    private FormationRoutes known = new FormationRoutes();
    private long countryId;
    private int today;

    public FormationRoutesHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.routeSearch = new RouteSearch(this.ecsConstants);
        this.seaSearch = new SeaSearch(this.ecsConstants);
        this.formationsSystem = this.ecsWorld.system("FormationRoutesRequest")
            .kind(0)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class).optional()
            .with(FormationOrder.class).optional()
            .without(FormationBattle.class)
            .without(this.ecsConstants.formationRouted())
            .iter(this::collectFormations);
    }

    @Override
    protected boolean fill(RequestParams params, FormationRoutes response) {
        response.clear();
        this.countryId = this.state.playerCountryId();
        if (this.countryId == 0) {
            return false;
        }
        FormationRoutes previous = this.known;
        this.known = this.current;
        this.current = previous;
        this.current.clear();
        this.knownRoutes.clear();
        for (int route = 0; route < this.known.count(); route++) {
            this.knownRoutes.put(this.known.formationId(route), route);
        }
        this.today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        this.routeSearch.prepare(this.ecsWorld);
        this.formationsSystem.run();
        response.copyFrom(this.current);
        return true;
    }

    private void collectFormations(Iter iter) {
        boolean assigned = iter.isSet(2);
        boolean ordered = iter.isSet(3);
        if (!assigned && !ordered) {
            return;
        }
        long landForceTag = this.ecsConstants.landForceTag();
        long seaForceTag = this.ecsConstants.seaForceTag();
        Field<Formation> formationField = iter.field(Formation.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            FormationView formation = formationField.getMutView(i);
            long forceTypeTagId = formation.forceTypeTagId();
            if (formation.countryId() != this.countryId || (forceTypeTagId != landForceTag && forceTypeTagId != seaForceTag)) {
                continue;
            }
            long formationId = iter.entity(i);
            long fromId = formation.provinceId();
            long targetId = 0;
            long destinationId = 0;
            int arrivalDay = WarUtils.PENDING;
            int order = WarUtils.ORDER_HOLD;
            EntityView entity = this.ecsWorld.obtainEntityView(formationId);
            if (assigned) {
                FormationAssignmentView assignment = entity.getView(FormationAssignment.class);
                targetId = assignment.targetId();
                destinationId = assignment.destinationId();
                arrivalDay = assignment.arrivalDay();
                order = assignment.order();
            }
            if (ordered) {
                FormationOrderView pending = entity.getView(FormationOrder.class);
                order = pending.order();
                if (pending.targetId() != targetId) {
                    targetId = pending.targetId();
                    arrivalDay = WarUtils.PENDING;
                }
            }
            if (forceTypeTagId == seaForceTag) {
                this.addSeaRoute(formationId, fromId, arrivalDay == WarUtils.PENDING || destinationId != formation.baseId() ? targetId : destinationId, arrivalDay);
            } else if (arrivalDay == WarUtils.PENDING) {
                this.addRoute(formationId, fromId, targetId, false, WarUtils.PENDING, order);
            } else if (destinationId != fromId) {
                this.addRoute(formationId, fromId, destinationId, true, arrivalDay, order);
            }
        }
    }

    private void addRoute(long formationId, long fromId, long goalId, boolean province, int arrivalDay, int order) {
        boolean advancing = order == WarUtils.ORDER_ADVANCE;
        if (this.keepRoute(formationId, fromId, goalId, advancing, province ? arrivalDay : WarUtils.PENDING)) {
            return;
        }
        if (!this.ecsWorld.isAlive(goalId)) {
            return;
        }
        boolean guerrilla = order == WarUtils.ORDER_GUERRILLA;
        int days = province
            ? this.routeSearch.searchProvince(this.ecsWorld, this.countryId, fromId, goalId, formationId, guerrilla)
            : this.routeSearch.search(this.ecsWorld, this.countryId, fromId, goalId, formationId, guerrilla);
        boolean reachable = days < WarUtils.UNREACHABLE;
        if ((!reachable && !province) || (reachable && this.routeSearch.reachedId() == fromId)) {
            return;
        }
        this.provinceIds.clear();
        if (reachable) {
            this.routeSearch.appendRoute(this.provinceIds);
        } else {
            days = arrivalDay - this.today;
            this.provinceIds.add(fromId);
            this.provinceIds.add(goalId);
        }
        this.writeRoute(formationId, goalId, advancing, days, province ? arrivalDay : WarUtils.PENDING);
    }

    private void addSeaRoute(long formationId, long fromId, long goalId, int arrivalDay) {
        if (this.keepRoute(formationId, fromId, goalId, false, arrivalDay)) {
            return;
        }
        float distance = this.ecsWorld.obtainEntityView(goalId).has(SeaZone.class)
            ? this.seaSearch.zone(this.ecsWorld, this.countryId, fromId, goalId)
            : this.seaSearch.port(this.ecsWorld, this.countryId, fromId, goalId);
        if (distance == SeaSearch.UNREACHABLE || this.seaSearch.reachedId() == fromId) {
            return;
        }
        this.provinceIds.clear();
        this.seaSearch.appendRoute(this.provinceIds);
        this.skipCanal(this.provinceIds.size() - 2);
        this.skipCanal(1);
        float speed = this.ecsWorld.obtainEntityView(formationId).<FormationStrengthView>getView(FormationStrength.class).speeds(0);
        this.writeRoute(formationId, goalId, false, WarUtils.sailingDays(distance, speed), arrivalDay);
    }

    private void skipCanal(int position) {
        if (this.provinceIds.size() > 2 && this.ecsWorld.obtainEntityView(this.provinceIds.get(position)).has(this.ecsConstants.seaCanalTag())) {
            this.provinceIds.removeAt(position);
        }
    }

    private boolean keepRoute(long formationId, long fromId, long goalId, boolean advancing, int arrivalDay) {
        int route = this.knownRoutes.getOrDefault(formationId, -1);
        if (route < 0 || this.known.goalId(route) != goalId || this.known.origin(route) != this.catalog.provinces().mapIndexOf(fromId)) {
            return false;
        }
        this.current.begin(formationId, goalId, advancing);
        for (int position = this.known.start(route); position < this.known.end(route); position++) {
            this.current.addProvince(this.known.province(position));
        }
        this.endRoute(this.known.days(route), arrivalDay);
        return true;
    }

    private void writeRoute(long formationId, long goalId, boolean advancing, int days, int arrivalDay) {
        this.current.begin(formationId, goalId, advancing);
        for (int i = 0; i < this.provinceIds.size(); i++) {
            this.current.addProvince(this.catalog.provinces().mapIndexOf(this.provinceIds.get(i)));
        }
        this.endRoute(days, arrivalDay);
    }

    private void endRoute(int days, int arrivalDay) {
        this.current.end(days, arrivalDay == WarUtils.PENDING ? this.today + days : arrivalDay, this.today);
    }
}
