package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.FloatList;
import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongObjectMap;
import com.github.tommyettinger.ds.LongOrderedSet;
import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.AirWingView;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleView;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryMilitary;
import com.populaire.projetguerrefroide.component.CountryMilitaryView;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.FleetPatrol;
import com.populaire.projetguerrefroide.component.FleetPatrolView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationOrderView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryMutView;
import com.populaire.projetguerrefroide.component.RegionGuerrilla;
import com.populaire.projetguerrefroide.component.RegionGuerrillaView;
import com.populaire.projetguerrefroide.component.Unit;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.UnitView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.protocol.command.ArmyOrder;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.MilitaryOverview;
import com.populaire.projetguerrefroide.simulation.SeaSearch;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

public final class MilitaryOverviewHandler extends RequestHandler<MilitaryOverview> {
    private static final ArmyOrder[] ARMY_ORDERS = ArmyOrder.values();
    private final FlecsSystem formationsSystem;
    private final FlecsSystem battlesSystem;
    private final FlecsSystem frontProvincesSystem;
    private final FlecsSystem mannedFormationsSystem;
    private final FlecsSystem unitsSystem;
    private final FlecsSystem wingsSystem;
    private final FlecsSystem portsSystem;
    private final SeaSearch seaSearch;
    private final SeaControl seaControl;
    private final LongOrderedSet mannedFormations = new LongOrderedSet();
    private final LongIntMap formationPositions = new LongIntMap();
    private final LongObjectMap<String> formationNames = new LongObjectMap<>();
    private final LongObjectMap<String> unitNames = new LongObjectMap<>();
    private final LongObjectMap<String> typeNames = new LongObjectMap<>();
    private final FloatList sumsX = new FloatList();
    private final FloatList sumsY = new FloatList();
    private final FloatList counts = new FloatList();
    private final FloatList bestDistances = new FloatList();
    private MilitaryOverview response;
    private long countryId;
    private int today;
    private boolean centring;

    public MilitaryOverviewHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.seaSearch = new SeaSearch(this.ecsConstants);
        this.seaControl = new SeaControl(this.ecsConstants);
        this.formationsSystem = this.ecsWorld.system("MilitaryOverviewFormationsRequest")
            .kind(0)
            .with(Formation.class)
            .iter(this::collectFormations);
        this.battlesSystem = this.ecsWorld.system("MilitaryOverviewBattlesRequest")
            .kind(0)
            .with(Battle.class)
            .iter(this::collectBattles);
        this.frontProvincesSystem = this.ecsWorld.system("MilitaryOverviewFrontProvincesRequest")
            .kind(0)
            .with(Province.class)
            .with(this.ecsConstants.onFront(), Flecs.Wildcard)
            .iter(this::collectFrontProvinces);
        this.mannedFormationsSystem = this.ecsWorld.system("MilitaryOverviewMannedFormationsRequest")
            .kind(0)
            .with(UnitInstance.class)
            .iter(this::collectMannedFormations);
        this.unitsSystem = this.ecsWorld.system("MilitaryOverviewUnitsRequest")
            .kind(0)
            .with(UnitInstance.class)
            .iter(this::collectUnits);
        this.wingsSystem = this.ecsWorld.system("MilitaryOverviewWingsRequest")
            .kind(0)
            .with(UnitInstance.class)
            .with(AirWing.class)
            .iter(this::collectWings);
        this.portsSystem = this.ecsWorld.system("MilitaryOverviewPortsRequest")
            .kind(0)
            .with(Province.class)
            .with(ProvinceMilitary.class)
            .iter(this::collectPorts);
    }

    @Override
    protected boolean fill(RequestParams params, MilitaryOverview response) {
        response.fitProvinces(this.catalog.provinces().size());
        response.fitRegions(this.catalog.regions().size());
        response.fitZones(this.catalog.seaZones().size());
        response.clear();
        long countryId = this.state.playerCountryId();
        if (countryId == 0) {
            return false;
        }
        this.response = response;
        this.countryId = countryId;
        this.today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        CountryMilitaryView countryMilitary = this.ecsWorld.obtainEntityView(countryId).getView(CountryMilitary.class);
        response.setReinforcement(Math.clamp(countryMilitary.supplySatisfaction(), 0f, 1f), MilitaryUtils.fillRatio(countryMilitary));
        this.collectFronts();
        this.collectGuerrillas();
        this.collectZones();
        if (response.frontCount() > 0) {
            this.sumsX.clear();
            this.sumsY.clear();
            this.counts.clear();
            this.bestDistances.clear();
            for (int f = 0; f < response.frontCount(); f++) {
                this.sumsX.add(0f);
                this.sumsY.add(0f);
                this.counts.add(0f);
                this.bestDistances.add(Float.MAX_VALUE);
            }
            this.centring = false;
            this.frontProvincesSystem.run();
            this.centring = true;
            this.frontProvincesSystem.run();
        }
        this.battlesSystem.run();
        this.formationPositions.clear();
        this.mannedFormations.clear();
        this.mannedFormationsSystem.run();
        this.formationsSystem.run();
        this.unitsSystem.run();
        this.wingsSystem.run();
        if (response.fleetCount() > 0) {
            this.portsSystem.run();
        }
        this.response = null;
        return true;
    }

    private void collectFronts() {
        for (int w = 0; ; w++) {
            long warId = WarUtils.war(this.ecsWorld, this.ecsConstants, this.countryId, w);
            if (warId == 0) {
                break;
            }
            boolean attacker = WarUtils.side(this.ecsWorld, this.ecsConstants, this.countryId, warId) == WarUtils.ATTACKER;
            int enemyIndex = this.countryIndex(WarUtils.enemyLeader(this.ecsWorld, this.ecsConstants, warId, this.countryId));
            for (int k = 0; ; k++) {
                long frontId = this.ecsWorld.obtainEntityView(warId).target(this.ecsConstants.warFront(), k);
                if (frontId == 0) {
                    break;
                }
                FrontView front = this.ecsWorld.obtainEntityView(frontId).getView(Front.class);
                if (front.mergedIntoId() != 0 || front.attackerProvinces() + front.defenderProvinces() == 0) {
                    continue;
                }
                this.response.addFront(frontId, enemyIndex,
                    attacker ? front.attackerStrength() : front.defenderStrength(),
                    attacker ? front.defenderStrength() : front.attackerStrength(),
                    attacker ? front.attackerProgress() : front.defenderProgress(),
                    attacker ? front.defenderProgress() : front.attackerProgress(),
                    attacker ? front.attackerProvinces() : front.defenderProvinces(),
                    attacker ? front.defenderProvinces() : front.attackerProvinces(),
                    front.battleCount());
            }
        }
    }

    private void collectGuerrillas() {
        if (!WarUtils.atWar(this.ecsWorld, this.ecsConstants, this.countryId)) {
            return;
        }
        int ideology = this.ecsConstants.ideologyIndex(this.ecsWorld.obtainEntityView(this.countryId).<CountryView>getView(Country.class).ideologyId());
        for (int region = 0; region < this.catalog.regions().size(); region++) {
            RegionGuerrillaView guerrilla = this.ecsWorld.obtainEntityView(this.catalog.regions().entityId(region)).getView(RegionGuerrilla.class);
            if (WarUtils.guerrillaAllowed(this.ecsWorld, this.ecsConstants, this.countryId, ideology, guerrilla)) {
                this.response.setRegionGuerrilla(region, MilitaryOverview.REGION_GUERRILLA_ALLOWED, WarUtils.guerrillaSupport(guerrilla, ideology));
            } else if (WarUtils.guerrillaHostile(this.ecsWorld, this.ecsConstants, this.countryId, guerrilla)) {
                this.response.setRegionGuerrilla(region, MilitaryOverview.REGION_GUERRILLA_HOSTILE, 0f);
            }
        }
    }

    private void collectZones() {
        this.seaControl.collect(this.ecsWorld, this.catalog.seaZones(), this.countryId);
        for (int zone = 0; zone < this.catalog.seaZones().size(); zone++) {
            this.response.setZone(zone, this.seaControl.ownForce(zone), this.seaControl.enemyForce(zone), this.seaControl.ownCoverage(zone), this.seaControl.enemyCoverage(zone));
        }
    }

    private void collectFrontProvinces(Iter iter) {
        ProvinceTable provinces = this.catalog.provinces();
        long onFront = this.ecsConstants.onFront();
        for (int i = 0; i < iter.count(); i++) {
            long provinceId = iter.entity(i);
            int provinceIndex = provinces.indexOf(provinceId);
            if (provinceIndex < 0) {
                continue;
            }
            float x = provinces.positionX(provinceIndex);
            float y = provinces.positionY(provinceIndex);
            for (int k = 0; ; k++) {
                long frontId = this.ecsWorld.obtainEntityView(provinceId).target(onFront, k);
                if (frontId == 0) {
                    break;
                }
                int front = this.response.indexOfFront(frontId);
                if (front < 0) {
                    continue;
                }
                if (!this.centring) {
                    this.response.setProvinceFront(provinceIndex, front);
                    this.sumsX.set(front, this.sumsX.get(front) + x);
                    this.sumsY.set(front, this.sumsY.get(front) + y);
                    this.counts.set(front, this.counts.get(front) + 1f);
                    continue;
                }
                float dx = x - this.sumsX.get(front) / this.counts.get(front);
                float dy = y - this.sumsY.get(front) / this.counts.get(front);
                float distance = dx * dx + dy * dy;
                if (distance < this.bestDistances.get(front)) {
                    this.bestDistances.set(front, distance);
                    this.response.setFrontProvince(front, provinceIndex);
                }
            }
        }
    }

    private void collectBattles(Iter iter) {
        Field<Battle> battleField = iter.field(Battle.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            BattleView battle = battleField.getMutView(i);
            int side = WarUtils.side(this.ecsWorld, this.ecsConstants, this.countryId, battle.warId());
            if (side == WarUtils.NO_SIDE) {
                continue;
            }
            boolean playerAttacks = (side == WarUtils.ATTACKER) == battle.warAttackerAttacks();
            this.response.addBattle(this.catalog.provinces().mapIndexOf(iter.entity(i)), this.countryIndex(battle.attackerId()), this.countryIndex(battle.defenderId()), battle.attackerStrength(), battle.defenderStrength(),
                battle.startDay(), playerAttacks);
        }
    }

    private void collectFormations(Iter iter) {
        Field<Formation> formationField = iter.field(Formation.class, 0);
        long seaForceTag = this.ecsConstants.seaForceTag();
        for (int i = 0; i < iter.count(); i++) {
            FormationView formation = formationField.getMutView(i);
            long formationId = iter.entity(i);
            if (formation.countryId() != this.countryId || !this.mannedFormations.contains(formationId)) {
                continue;
            }
            long provinceId = formation.provinceId();
            long baseId = formation.baseId();
            boolean sea = formation.forceTypeTagId() == seaForceTag;
            String name = this.formationNames.get(formationId);
            if (name == null) {
                name = formation.nameId();
                this.formationNames.put(formationId, name);
            }
            EntityView entity = this.ecsWorld.obtainEntityView(formationId);
            if (sea) {
                this.addFleet(formationId, name, provinceId, baseId, entity);
                continue;
            }
            int state = MilitaryOverview.GARRISON;
            int armyOrder = WarUtils.ORDER_HOLD;
            int front = -1;
            int regionIndex = -1;
            int arrivalDay = 0;
            if (entity.has(this.ecsConstants.formationRouted())) {
                state = MilitaryOverview.ROUTED;
            } else if (entity.has(FormationAssignment.class)) {
                FormationAssignmentView assignment = entity.getView(FormationAssignment.class);
                long targetId = assignment.targetId();
                armyOrder = assignment.order();
                arrivalDay = assignment.arrivalDay();
                front = this.response.indexOfFront(targetId);
                regionIndex = front < 0 ? this.catalog.regions().indexOf(targetId) : -1;
                boolean arrived = WarUtils.arrived(assignment, provinceId, this.today);
                if (armyOrder == WarUtils.ORDER_GUERRILLA) {
                    state = MilitaryOverview.GUERRILLA;
                } else if (!arrived) {
                    state = MilitaryOverview.EN_ROUTE;
                } else {
                    state = front >= 0 ? MilitaryOverview.ON_FRONT : MilitaryOverview.IN_REGION;
                }
            }
            boolean ordered = front >= 0 || regionIndex >= 0;
            if (state == MilitaryOverview.GARRISON) {
                front = this.provinceFront(provinceId);
            }
            if (entity.has(FormationOrder.class)) {
                ordered = true;
                FormationOrderView order = entity.getView(FormationOrder.class);
                armyOrder = order.order();
                front = this.response.indexOfFront(order.targetId());
                regionIndex = front < 0 ? this.catalog.regions().indexOf(order.targetId()) : -1;
            }
            if (entity.has(FormationBattle.class)) {
                state = MilitaryOverview.IN_BATTLE;
            }
            this.formationPositions.put(formationId, this.response.formationCount());
            this.response.addFormation(formationId, name, this.catalog.provinces().indexOf(provinceId), state, ARMY_ORDERS[armyOrder], front, regionIndex, arrivalDay, ordered);
        }
    }

    private void addFleet(long formationId, String name, long provinceId, long baseId, EntityView entity) {
        int state = MilitaryOverview.GARRISON;
        int order = WarUtils.ORDER_HOLD;
        int arrivalDay = 0;
        int zone = -1;
        float presence = 0f;
        long portId = baseId;
        if (entity.has(FormationAssignment.class)) {
            FormationAssignmentView assignment = entity.getView(FormationAssignment.class);
            order = assignment.order();
            if (!WarUtils.arrived(assignment, provinceId, this.today)) {
                state = MilitaryOverview.EN_ROUTE;
                arrivalDay = assignment.arrivalDay();
            } else {
                state = provinceId == baseId ? MilitaryOverview.IN_REPAIR : MilitaryOverview.AT_SEA;
            }
        }
        if (entity.has(FleetPatrol.class)) {
            FleetPatrolView patrol = entity.getView(FleetPatrol.class);
            zone = this.catalog.seaZones().indexOf(patrol.zoneId());
            presence = WarUtils.presence(entity.getView(FormationStrength.class), patrol.distance());
        }
        if (entity.has(FormationOrder.class)) {
            FormationOrderView pending = entity.getView(FormationOrder.class);
            order = pending.order();
            zone = this.catalog.seaZones().indexOf(pending.targetId());
            presence = 0f;
            portId = zone < 0 ? pending.targetId() : baseId;
            state = portId == provinceId && zone < 0 ? MilitaryOverview.GARRISON : state;
        }
        if (entity.has(FormationBattle.class)) {
            state = MilitaryOverview.IN_BATTLE;
        }
        int fleet = this.response.formationCount();
        this.formationPositions.put(formationId, fleet);
        this.response.addFormation(formationId, name, this.catalog.provinces().mapIndexOf(provinceId), state, ARMY_ORDERS[order], -1, -1, arrivalDay, zone >= 0 || portId != provinceId);
        this.response.setFleet(fleet, this.catalog.provinces().indexOf(portId), zone, presence);
    }

    private void collectPorts(Iter iter) {
        Field<ProvinceMilitary> militaryField = iter.field(ProvinceMilitary.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            if (militaryField.<ProvinceMilitaryMutView>getMutView(i).portLevel() > 0 && this.seaSearch.harbour(this.ecsWorld, this.countryId, iter.entity(i))) {
                this.response.addPort(this.catalog.provinces().indexOf(iter.entity(i)));
            }
        }
    }

    private float crew(UnitView type) {
        float crew = 0f;
        for (int c = 0; c < type.crewAmountsLength(); c++) {
            crew += type.crewAmounts(c);
        }
        return crew;
    }

    private int provinceFront(long provinceId) {
        for (int k = 0; ; k++) {
            long frontId = this.ecsWorld.obtainEntityView(provinceId).target(this.ecsConstants.onFront(), k);
            if (frontId == 0) {
                return -1;
            }
            int front = this.response.indexOfFront(frontId);
            if (front >= 0) {
                return front;
            }
        }
    }

    private void collectMannedFormations(Iter iter) {
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            this.mannedFormations.add(unit.formationId());
        }
    }

    private void collectWings(Iter iter) {
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        Field<AirWing> wingField = iter.field(AirWing.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            AirWingView wing = wingField.getMutView(i);
            if (wing.countryId() != this.countryId) {
                continue;
            }
            long provinceId = wing.baseId();
            this.response.addWing(this.unitName(iter.entity(i), unitField.getMutView(i)), this.catalog.provinces().indexOf(provinceId));
        }
    }

    private String unitName(long unitId, UnitInstanceView unit) {
        String name = this.unitNames.get(unitId);
        if (name == null) {
            name = unit.nameId();
            this.unitNames.put(unitId, name);
        }
        return name;
    }

    private void collectUnits(Iter iter) {
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            int position = this.formationPositions.getOrDefault(unit.formationId(), -1);
            if (position < 0) {
                continue;
            }
            float organisation = unit.organisation();
            UnitView type = this.ecsWorld.obtainEntityView(unit.typeId()).getView(Unit.class);
            int maximum = type.defaultOrganisation();
            float share = maximum == 0 ? 1f : organisation / maximum;
            long typeId = unit.typeId();
            String typeName = this.typeNames.get(typeId);
            if (typeName == null) {
                typeName = this.ecsWorld.obtainEntityView(typeId).name();
                this.typeNames.put(typeId, typeName);
            }
            this.response.addFormationUnit(position, typeName, this.unitName(iter.entity(i), unit), unit.strength(), share, unit.experience(), this.crew(type), type.attack(), type.defence(), type.maximumSpeed());
        }
    }
}
