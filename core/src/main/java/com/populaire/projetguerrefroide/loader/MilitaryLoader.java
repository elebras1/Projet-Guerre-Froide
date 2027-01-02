package com.populaire.projetguerrefroide.loader;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.json.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.event.Reinforcement;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class MilitaryLoader {
    private final WorldLoadingContext context;
    private final World ecsWorld;
    private final EcsConstants ecsConstants;

    public MilitaryLoader(WorldLoadingContext context) {
        this.context = context;
        this.ecsWorld = context.ecsWorld();
        this.ecsConstants = context.ecsConstants();
    }

    public void loadTraits(Map<String, Map<String, Double>> traits) {
        try {
            for(var traitEntry : traits.entrySet()) {
                var modifierEntry = traitEntry.getValue().entrySet().iterator().next();
                long modifierTagId = this.ecsWorld.entity(modifierEntry.getKey());
                long traitEntityId = this.ecsWorld.entity(traitEntry.getKey());
                EntityView traitEntity = this.ecsWorld.obtainEntityView(traitEntityId);
                float[] modifierValues = new float[MAX_MODIFIERS];
                long[] modifierTagIds = new long[MAX_MODIFIERS];
                Arrays.fill(modifierTagIds, -1);
                modifierValues[0] = modifierEntry.getValue().floatValue();
                modifierTagIds[0] = modifierTagId;
                traitEntity.set(new Modifiers(modifierValues, modifierTagIds));
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadUnits(Map<String, UnitJson> units) {
        try {
            for (Map.Entry<String, UnitJson> unit : units.entrySet()) {
                this.loadUnit(unit.getKey(), unit.getValue());
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private void loadUnit(String unitName, UnitJson unitJson) {
        try {
            long unitId = this.ecsWorld.entity(unitName);
            EntityView unit = this.ecsWorld.obtainEntityView(unitId);

            long forceTypeId = this.ecsConstants.getForceTypeTag(unitJson.type());
            long unitTypeId = this.ecsWorld.entity(unitJson.unitType());

            int[] buildCostGoodIndexes = new int[MAX_GOODS];
            Arrays.fill(buildCostGoodIndexes, -1);
            float[] buildCostAmounts = new float[MAX_GOODS];
            this.context.fillGoods(unitJson.buildCost(), buildCostGoodIndexes, new long[MAX_GOODS], buildCostAmounts);
            int[] supplyCostGoodIndexes = new int[MAX_GOODS];
            Arrays.fill(supplyCostGoodIndexes, -1);
            long[] supplyCostsIds = new long[MAX_GOODS];
            Arrays.fill(supplyCostsIds, -1);
            float[] supplyCostsAmounts = new float[MAX_GOODS];
            this.context.fillGoods(unitJson.supplyCost(), supplyCostGoodIndexes, supplyCostsIds, supplyCostsAmounts);
            for(int i = 0; i < unitJson.supplyCost().size(); i++) {
                if(supplyCostGoodIndexes[i] == -1) {
                    throw new IllegalArgumentException("Unknown supply good for unit " + unitName);
                }
            }

            int[] crewPopTypeIndexes = new int[MAX_CREW_TYPES];
            Arrays.fill(crewPopTypeIndexes, -1);
            float[] crewAmounts = new float[MAX_CREW_TYPES];
            if (unitJson.crew() != null) {
                int k = 0;
                for (Map.Entry<String, Double> crew : unitJson.crew().entrySet()) {
                    int popTypeIndex = this.context.getPopulationTypeIndex(this.ecsWorld.lookup(crew.getKey()));
                    if (popTypeIndex < 0) {
                        throw new IllegalArgumentException("Unknown crew population type for unit " + unitName + ": " + crew.getKey());
                    }
                    crewPopTypeIndexes[k] = popTypeIndex;
                    crewAmounts[k] = crew.getValue().floatValue();
                    k++;
                }
            }

            unit.set(new Unit(forceTypeId, unitTypeId, (float) unitJson.attack(), (float) unitJson.defence(), (int) unitJson.priority(), (int) unitJson.defaultOrganisation(), (int) unitJson.supplyConsumption(), (int) unitJson.weightedValue(), (int) unitJson.buildTime(), (float) unitJson.maximumSpeed(), (float) unitJson.endurance(), (float) unitJson.detectionRange(), (float) unitJson.maxStrength(), buildCostGoodIndexes, buildCostAmounts, supplyCostGoodIndexes, supplyCostsIds, supplyCostsAmounts, crewPopTypeIndexes, crewAmounts, new float[MAX_TERRAINS], new float[MAX_TERRAINS], new float[MAX_TERRAINS], new float[MAX_TERRAINS], 0f, 0f));
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadUnitTerrains(Map<String, UnitJson> units) {
        for (Map.Entry<String, UnitJson> unitEntry : units.entrySet()) {
            Map<String, TerrainModifierJson> terrains = unitEntry.getValue().terrain();
            if (terrains == null) {
                continue;
            }
            UnitMutView unit = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(unitEntry.getKey())).getMutView(Unit.class);
            for (Map.Entry<String, TerrainModifierJson> terrainEntry : terrains.entrySet()) {
                TerrainModifierJson modifier = terrainEntry.getValue();
                String terrainName = terrainEntry.getKey();
                if (FORT_TERRAIN.equals(terrainName)) {
                    unit.fortAttack((float) modifier.attack());
                    unit.fortDefence((float) modifier.defence());
                    continue;
                }
                if (RIVER_TERRAIN.equals(terrainName) || AMPHIBIOUS_TERRAIN.equals(terrainName)) {
                    continue;
                }
                long terrainId = this.ecsWorld.lookup(terrainName);
                if (terrainId == 0 || !this.ecsWorld.obtainEntityView(terrainId).has(Terrain.class)) {
                    throw new IllegalArgumentException("Unknown terrain " + terrainName + " for unit " + unitEntry.getKey());
                }
                int index = this.ecsWorld.obtainEntityView(terrainId).<TerrainView>getView(Terrain.class).index();
                unit.terrainAttack(index, (float) modifier.attack());
                unit.terrainDefence(index, (float) modifier.defence());
                unit.terrainMovement(index, (float) modifier.movement());
                unit.terrainAttrition(index, (float) modifier.attrition());
            }
        }
    }

    public void loadLeaders(List<LeadersJson> leaders) {
        try {
            for (LeadersJson leadersJson : leaders) {
                this.loadLeader(leadersJson);
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private void loadLeader(LeadersJson leaders) {
        try {
            long countryEntityId = this.ecsWorld.lookup(leaders.country());
            for(LeaderJson leader : leaders.leaders()) {
                int skill = (byte) leader.skill();
                long forceTypeTagId = this.ecsConstants.getForceTypeTag(leader.forceType());
                long traitId = this.ecsWorld.lookup(leader.trait());
                long leaderEntityId = this.ecsWorld.entity();
                EntityView leaderEntity = this.ecsWorld.obtainEntityView(leaderEntityId);
                leaderEntity.set(new Leader(leader.name(), skill, forceTypeTagId, traitId, countryEntityId));
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadForces(Map<String, CountryHistoryJson> countriesHistory) {
        try {
            for(var countryHistoryEntry : countriesHistory.entrySet()) {
                this.loadCountryForces(countryHistoryEntry.getKey(), countryHistoryEntry.getValue());
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private void loadCountryForces(String countryNameId, CountryHistoryJson countryHistory) {
        long countryId = this.ecsWorld.lookup(countryNameId);
        if(countryId == 0) {
            throw new IllegalArgumentException("Unknown country " + countryNameId);
        }
        long landForceTag = this.ecsConstants.landForceTag();
        long seaForceTag = this.ecsConstants.seaForceTag();
        long airForceTag = this.ecsConstants.airForceTag();

        if(countryHistory.armies() != null) {
            for(ArmyJson army : countryHistory.armies()) {
                long provinceId = this.lookupProvince(army.province(), army.nameId());
                long armyId = MilitaryUtils.createFormation(this.ecsWorld, countryId, landForceTag, provinceId, 0, army.nameId());
                for(UnitInstanceJson regiment : army.regiments()) {
                    this.createUnitInstance(armyId, landForceTag, regiment.type(), regiment.strength(), regiment.experience(), regiment.nameId());
                }
            }
        }

        if(countryHistory.navies() != null) {
            for(NavyJson navy : countryHistory.navies()) {
                long provinceId = this.lookupProvince(navy.province(), navy.nameId());
                long baseId = this.lookupProvince(navy.base(), navy.nameId());
                long navyId = MilitaryUtils.createFormation(this.ecsWorld, countryId, seaForceTag, provinceId, baseId, navy.nameId());
                for(UnitInstanceJson ship : navy.ships()) {
                    this.createUnitInstance(navyId, seaForceTag, ship.type(), ship.strength(), ship.experience(), ship.nameId());
                }
            }
        }

        if(countryHistory.airWings() != null) {
            for(AirWingJson airWing : countryHistory.airWings()) {
                long baseId = this.lookupProvince(airWing.base(), airWing.nameId());
                long airWingId = this.createUnitInstance(0, airForceTag, airWing.type(), airWing.strength(), airWing.experience(), airWing.nameId());
                this.ecsWorld.obtainEntityView(airWingId).set(new AirWing(countryId, baseId));
            }
        }
    }

    public Map<String, Reinforcement> reinforcements(Map<String, ReinforcementJson> reinforcements) {
        Map<String, Reinforcement> byName = new LinkedHashMap<>();
        for (Map.Entry<String, ReinforcementJson> entry : reinforcements.entrySet()) {
            byName.put(entry.getKey(), this.reinforcement(entry.getValue()));
        }
        return byName;
    }

    private Reinforcement reinforcement(ReinforcementJson json) {
        long landForceTag = this.ecsConstants.landForceTag();
        long seaForceTag = this.ecsConstants.seaForceTag();
        List<Reinforcement.Force> forces = new ArrayList<>();
        if (json.armies() != null) {
            for (ArmyJson army : json.armies()) {
                forces.add(new Reinforcement.Force(landForceTag, this.lookupProvince(army.province(), army.nameId()), 0L, army.nameId(), this.troops(army.regiments(), landForceTag)));
            }
        }
        if (json.navies() != null) {
            for (NavyJson navy : json.navies()) {
                forces.add(new Reinforcement.Force(seaForceTag, this.lookupProvince(navy.province(), navy.nameId()), this.lookupProvince(navy.base(), navy.nameId()), navy.nameId(), this.troops(navy.ships(), seaForceTag)));
            }
        }
        List<Reinforcement.Wing> wings = new ArrayList<>();
        if (json.airWings() != null) {
            for (AirWingJson airWing : json.airWings()) {
                wings.add(new Reinforcement.Wing(this.lookupProvince(airWing.base(), airWing.nameId()),
                    this.troop(airWing.type(), this.ecsConstants.airForceTag(), airWing.strength(), airWing.experience(), airWing.nameId())));
            }
        }
        return new Reinforcement(forces.toArray(new Reinforcement.Force[0]), wings.toArray(new Reinforcement.Wing[0]));
    }

    private Reinforcement.Troop[] troops(List<UnitInstanceJson> units, long forceTypeTagId) {
        Reinforcement.Troop[] troops = new Reinforcement.Troop[units.size()];
        for (int u = 0; u < troops.length; u++) {
            UnitInstanceJson unit = units.get(u);
            troops[u] = this.troop(unit.type(), forceTypeTagId, unit.strength(), unit.experience(), unit.nameId());
        }
        return troops;
    }

    private Reinforcement.Troop troop(String typeName, long forceTypeTagId, double strength, double experience, String nameId) {
        long typeId = this.ecsWorld.lookup(typeName);
        Unit unit = this.unit(typeId, typeName, forceTypeTagId, nameId);
        return new Reinforcement.Troop(typeId, (float) strength, unit.defaultOrganisation(), (float) experience, nameId);
    }

    public void loadWars(WarsJson wars) {
        this.ecsWorld.obtainEntityView(this.ecsConstants.warLedger()).set(new WarLedger(0, 0, 0, 0, 0L, 0, 0L, false, 0, 0L, 0L, 0, 0L, 0L, 0, 0, 0L, 0, 0, -1));
        for (WarHistoryJson war : wars.wars()) {
            long attackerId = this.lookupCountry(war.attackers().getFirst());
            long defenderId = this.lookupCountry(war.defenders().getFirst());
            int startDay = (int) LocalDate.parse(war.startDate(), this.context.dateFormatter()).toEpochDay();
            long warId = WarUtils.create(this.ecsWorld, attackerId, defenderId, startDay, WarGoal.STATUS_QUO, 0L, war.id());
            for (String attacker : war.attackers()) {
                WarUtils.join(this.ecsWorld, this.ecsConstants, warId, this.lookupCountry(attacker), WarUtils.ATTACKER);
            }
            for (String defender : war.defenders()) {
                WarUtils.join(this.ecsWorld, this.ecsConstants, warId, this.lookupCountry(defender), WarUtils.DEFENDER);
            }
        }
    }

    private long lookupCountry(String countryNameId) {
        long countryId = this.ecsWorld.lookup(countryNameId);
        if (countryId == 0 || !this.ecsWorld.obtainEntityView(countryId).has(Country.class)) {
            throw new IllegalArgumentException("Unknown country " + countryNameId);
        }
        return countryId;
    }

    private long createUnitInstance(long formationId, long forceTypeTagId, String typeName, double strength, double experience, String nameId) {
        long typeId = this.ecsWorld.lookup(typeName);
        Unit unit = this.unit(typeId, typeName, forceTypeTagId, nameId);
        return MilitaryUtils.createUnit(this.ecsWorld, formationId, typeId, (float) strength, unit.defaultOrganisation(), (float) experience, nameId);
    }

    private Unit unit(long typeId, String typeName, long forceTypeTagId, String nameId) {
        if(typeId == 0) {
            throw new IllegalArgumentException("Unknown unit type " + typeName + " for " + nameId);
        }
        Unit unit = this.ecsWorld.obtainEntityView(typeId).get(Unit.class);
        if(unit.forceTypeTagId() != forceTypeTagId) {
            throw new IllegalArgumentException("Unit type " + typeName + " does not belong to the force of " + nameId);
        }
        return unit;
    }

    private long lookupProvince(long provinceNameId, String nameId) {
        long provinceId = this.ecsWorld.lookup(String.valueOf(provinceNameId));
        if(provinceId == 0) {
            throw new IllegalArgumentException("Unknown province " + provinceNameId + " for " + nameId);
        }
        return provinceId;
    }
}
