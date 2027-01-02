package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.command.ArmyOrder;
import com.populaire.projetguerrefroide.protocol.request.Response;

import java.util.Arrays;

public final class MilitaryOverview extends Response {
    public static final int GARRISON = 0;
    public static final int EN_ROUTE = 1;
    public static final int ON_FRONT = 2;
    public static final int IN_REGION = 3;
    public static final int IN_BATTLE = 4;
    public static final int ROUTED = 5;
    public static final int GUERRILLA = 6;
    public static final int AT_SEA = 7;
    public static final int IN_REPAIR = 8;
    public static final int REGION_NONE = 0;
    public static final int REGION_GUERRILLA_ALLOWED = 1;
    public static final int REGION_GUERRILLA_HOSTILE = 2;
    private long[] frontIds = new long[4];
    private int[] frontEnemies = new int[4];
    private int[] frontProvinces = new int[4];
    private float[] frontOwnStrengths = new float[4];
    private float[] frontEnemyStrengths = new float[4];
    private float[] frontOwnProgresses = new float[4];
    private float[] frontEnemyProgresses = new float[4];
    private int[] frontOwnProvinceCounts = new int[4];
    private int[] frontEnemyProvinceCounts = new int[4];
    private int[] frontBattles = new int[4];
    private int frontCount;
    private int[] battleProvinces = new int[4];
    private int[] battleAttackers = new int[4];
    private int[] battleDefenders = new int[4];
    private float[] battleAttackerStrengths = new float[4];
    private float[] battleDefenderStrengths = new float[4];
    private int[] battleStartDays = new int[4];
    private boolean[] battlePlayerAttacks = new boolean[4];
    private int battleCount;
    private long[] formationIds = new long[16];
    private String[] formationNames = new String[16];
    private int[] formationProvinces = new int[16];
    private int[] formationStates = new int[16];
    private int[] formationOrders = new int[16];
    private int[] formationFronts = new int[16];
    private int[] formationRegions = new int[16];
    private int[] formationArrivalDays = new int[16];
    private int[] formationUnits = new int[16];
    private float[] formationStrengths = new float[16];
    private float[] formationOrganisations = new float[16];
    private float[] formationAttacks = new float[16];
    private float[] formationDefences = new float[16];
    private float[] formationSpeeds = new float[16];
    private boolean[] formationOrdered = new boolean[16];
    private float[] formationMen = new float[16];
    private float[] formationFullMen = new float[16];
    private float[] formationExperiences = new float[16];
    private int formationCount;
    private int[] unitFormations = new int[32];
    private String[] unitTypes = new String[32];
    private String[] unitNames = new String[32];
    private float[] unitStrengths = new float[32];
    private float[] unitOrganisations = new float[32];
    private float[] unitExperiences = new float[32];
    private float[] unitMen = new float[32];
    private int unitCount;
    private boolean[] formationFleets = new boolean[16];
    private int[] formationBases = new int[16];
    private int[] formationZones = new int[16];
    private float[] formationPresences = new float[16];
    private int fleetCount;
    private int[] ports = new int[16];
    private int portCount;
    private String[] wingNames = new String[16];
    private int[] wingProvinces = new int[16];
    private int wingCount;
    private float supply;
    private float recruits;
    private int[] provinceFronts = new int[0];
    private int[] regionGuerrillas = new int[0];
    private float[] regionSupports = new float[0];
    private float[] zoneOwnForces = new float[0];
    private float[] zoneEnemyForces = new float[0];
    private float[] zoneOwnCoverages = new float[0];
    private float[] zoneEnemyCoverages = new float[0];

    public void clear() {
        this.frontCount = 0;
        this.battleCount = 0;
        this.formationCount = 0;
        this.unitCount = 0;
        this.fleetCount = 0;
        this.portCount = 0;
        this.wingCount = 0;
        Arrays.fill(this.provinceFronts, -1);
        Arrays.fill(this.regionGuerrillas, REGION_NONE);
    }

    public void fitProvinces(int provinceCount) {
        if (this.provinceFronts.length != provinceCount) {
            this.provinceFronts = new int[provinceCount];
            Arrays.fill(this.provinceFronts, -1);
        }
    }

    public void fitRegions(int regionCount) {
        if (this.regionGuerrillas.length != regionCount) {
            this.regionGuerrillas = new int[regionCount];
            this.regionSupports = new float[regionCount];
        }
    }

    public void fitZones(int zoneCount) {
        if (this.zoneOwnForces.length != zoneCount) {
            this.zoneOwnForces = new float[zoneCount];
            this.zoneEnemyForces = new float[zoneCount];
            this.zoneOwnCoverages = new float[zoneCount];
            this.zoneEnemyCoverages = new float[zoneCount];
        }
    }

    public void setZone(int zone, float ownForce, float enemyForce, float ownCoverage, float enemyCoverage) {
        this.zoneOwnForces[zone] = ownForce;
        this.zoneEnemyForces[zone] = enemyForce;
        this.zoneOwnCoverages[zone] = ownCoverage;
        this.zoneEnemyCoverages[zone] = enemyCoverage;
    }

    public float zoneOwnForce(int zone) {
        return this.zoneOwnForces[zone];
    }

    public float zoneEnemyForce(int zone) {
        return this.zoneEnemyForces[zone];
    }

    public float zoneOwnCoverage(int zone) {
        return this.zoneOwnCoverages[zone];
    }

    public float zoneEnemyCoverage(int zone) {
        return this.zoneEnemyCoverages[zone];
    }

    public void setRegionGuerrilla(int regionIndex, int guerrilla, float support) {
        this.regionGuerrillas[regionIndex] = guerrilla;
        this.regionSupports[regionIndex] = support;
    }

    public int regionGuerrilla(int regionIndex) {
        return this.regionGuerrillas[regionIndex];
    }

    public float regionSupport(int regionIndex) {
        return this.regionSupports[regionIndex];
    }

    public void setProvinceFront(int provinceIndex, int front) {
        this.provinceFronts[provinceIndex] = front;
    }

    public int provinceFront(int provinceIndex) {
        return provinceIndex < 0 || provinceIndex >= this.provinceFronts.length ? -1 : this.provinceFronts[provinceIndex];
    }

    public int addFront(long frontId, int enemyIndex, float ownStrength, float enemyStrength, float ownProgress, float enemyProgress, int ownProvinces, int enemyProvinces, int battles) {
        int size = this.frontCount + 1;
        this.frontIds = Columns.fit(this.frontIds, size);
        this.frontEnemies = Columns.fit(this.frontEnemies, size);
        this.frontProvinces = Columns.fit(this.frontProvinces, size);
        this.frontOwnStrengths = Columns.fit(this.frontOwnStrengths, size);
        this.frontEnemyStrengths = Columns.fit(this.frontEnemyStrengths, size);
        this.frontOwnProgresses = Columns.fit(this.frontOwnProgresses, size);
        this.frontEnemyProgresses = Columns.fit(this.frontEnemyProgresses, size);
        this.frontOwnProvinceCounts = Columns.fit(this.frontOwnProvinceCounts, size);
        this.frontEnemyProvinceCounts = Columns.fit(this.frontEnemyProvinceCounts, size);
        this.frontBattles = Columns.fit(this.frontBattles, size);
        int position = this.frontCount;
        this.frontIds[position] = frontId;
        this.frontEnemies[position] = enemyIndex;
        this.frontProvinces[position] = -1;
        this.frontOwnStrengths[position] = ownStrength;
        this.frontEnemyStrengths[position] = enemyStrength;
        this.frontOwnProgresses[position] = ownProgress;
        this.frontEnemyProgresses[position] = enemyProgress;
        this.frontOwnProvinceCounts[position] = ownProvinces;
        this.frontEnemyProvinceCounts[position] = enemyProvinces;
        this.frontBattles[position] = battles;
        this.frontCount++;
        return position;
    }

    public void setFrontProvince(int front, int provinceIndex) {
        this.frontProvinces[front] = provinceIndex;
    }

    public void addBattle(int provinceIndex, int attackerIndex, int defenderIndex, float attackerStrength, float defenderStrength, int startDay, boolean playerAttacks) {
        int size = this.battleCount + 1;
        this.battleProvinces = Columns.fit(this.battleProvinces, size);
        this.battleAttackers = Columns.fit(this.battleAttackers, size);
        this.battleDefenders = Columns.fit(this.battleDefenders, size);
        this.battleAttackerStrengths = Columns.fit(this.battleAttackerStrengths, size);
        this.battleDefenderStrengths = Columns.fit(this.battleDefenderStrengths, size);
        this.battleStartDays = Columns.fit(this.battleStartDays, size);
        this.battlePlayerAttacks = Columns.fit(this.battlePlayerAttacks, size);
        int position = this.battleCount;
        this.battleProvinces[position] = provinceIndex;
        this.battleAttackers[position] = attackerIndex;
        this.battleDefenders[position] = defenderIndex;
        this.battleAttackerStrengths[position] = attackerStrength;
        this.battleDefenderStrengths[position] = defenderStrength;
        this.battleStartDays[position] = startDay;
        this.battlePlayerAttacks[position] = playerAttacks;
        this.battleCount++;
    }

    public void addFormation(long formationId, String nameId, int provinceIndex, int state, ArmyOrder order, int front, int regionIndex, int arrivalDay, boolean ordered) {
        int size = this.formationCount + 1;
        this.formationIds = Columns.fit(this.formationIds, size);
        this.formationNames = Columns.fit(this.formationNames, size);
        this.formationProvinces = Columns.fit(this.formationProvinces, size);
        this.formationStates = Columns.fit(this.formationStates, size);
        this.formationOrders = Columns.fit(this.formationOrders, size);
        this.formationFronts = Columns.fit(this.formationFronts, size);
        this.formationRegions = Columns.fit(this.formationRegions, size);
        this.formationArrivalDays = Columns.fit(this.formationArrivalDays, size);
        this.formationUnits = Columns.fit(this.formationUnits, size);
        this.formationStrengths = Columns.fit(this.formationStrengths, size);
        this.formationOrganisations = Columns.fit(this.formationOrganisations, size);
        this.formationAttacks = Columns.fit(this.formationAttacks, size);
        this.formationDefences = Columns.fit(this.formationDefences, size);
        this.formationSpeeds = Columns.fit(this.formationSpeeds, size);
        this.formationOrdered = Columns.fit(this.formationOrdered, size);
        this.formationFleets = Columns.fit(this.formationFleets, size);
        this.formationBases = Columns.fit(this.formationBases, size);
        this.formationZones = Columns.fit(this.formationZones, size);
        this.formationPresences = Columns.fit(this.formationPresences, size);
        this.formationMen = Columns.fit(this.formationMen, size);
        this.formationFullMen = Columns.fit(this.formationFullMen, size);
        this.formationExperiences = Columns.fit(this.formationExperiences, size);
        int position = this.formationCount;
        this.formationIds[position] = formationId;
        this.formationNames[position] = nameId;
        this.formationProvinces[position] = provinceIndex;
        this.formationStates[position] = state;
        this.formationOrders[position] = order.ordinal();
        this.formationFronts[position] = front;
        this.formationRegions[position] = regionIndex;
        this.formationArrivalDays[position] = arrivalDay;
        this.formationOrdered[position] = ordered;
        this.formationFleets[position] = false;
        this.formationBases[position] = -1;
        this.formationZones[position] = -1;
        this.formationPresences[position] = 0f;
        this.formationUnits[position] = 0;
        this.formationStrengths[position] = 0f;
        this.formationOrganisations[position] = 0f;
        this.formationMen[position] = 0f;
        this.formationFullMen[position] = 0f;
        this.formationExperiences[position] = 0f;
        this.formationAttacks[position] = 0f;
        this.formationDefences[position] = 0f;
        this.formationSpeeds[position] = Float.MAX_VALUE;
        this.formationCount++;
    }

    public void addFormationUnit(int formation, String type, String name, float strength, float organisationShare, float experience, float fullMen, float attack, float defence, float speed) {
        int size = this.unitCount + 1;
        this.unitFormations = Columns.fit(this.unitFormations, size);
        this.unitTypes = Columns.fit(this.unitTypes, size);
        this.unitNames = Columns.fit(this.unitNames, size);
        this.unitStrengths = Columns.fit(this.unitStrengths, size);
        this.unitOrganisations = Columns.fit(this.unitOrganisations, size);
        this.unitExperiences = Columns.fit(this.unitExperiences, size);
        this.unitMen = Columns.fit(this.unitMen, size);
        int position = this.unitCount;
        this.unitFormations[position] = formation;
        this.unitTypes[position] = type;
        this.unitNames[position] = name;
        this.unitStrengths[position] = strength;
        this.unitOrganisations[position] = organisationShare;
        this.unitExperiences[position] = experience;
        this.unitMen[position] = fullMen * strength;
        this.unitCount++;
        this.formationUnits[formation]++;
        this.formationStrengths[formation] += strength;
        this.formationOrganisations[formation] += organisationShare;
        this.formationMen[formation] += fullMen * strength;
        this.formationFullMen[formation] += fullMen;
        this.formationExperiences[formation] += experience;
        this.formationAttacks[formation] += attack;
        this.formationDefences[formation] += defence;
        this.formationSpeeds[formation] = Math.min(this.formationSpeeds[formation], speed);
    }

    public void setFleet(int formation, int baseIndex, int zoneIndex, float presence) {
        this.formationFleets[formation] = true;
        this.formationBases[formation] = baseIndex;
        this.formationZones[formation] = zoneIndex;
        this.formationPresences[formation] = presence;
        this.fleetCount++;
    }

    public boolean formationFleet(int formation) {
        return this.formationFleets[formation];
    }

    public int formationBase(int formation) {
        return this.formationBases[formation];
    }

    public int formationZone(int formation) {
        return this.formationZones[formation];
    }

    public float formationPresence(int formation) {
        return this.formationPresences[formation];
    }

    public boolean formationRaiding(int formation) {
        return this.formationOrders[formation] == ArmyOrder.RAID.ordinal();
    }

    public void addPort(int provinceIndex) {
        this.ports = Columns.fit(this.ports, this.portCount + 1);
        this.ports[this.portCount++] = provinceIndex;
    }

    public int portCount() {
        return this.portCount;
    }

    public int port(int position) {
        return this.ports[position];
    }

    public boolean isPort(int provinceIndex) {
        for (int position = 0; position < this.portCount; position++) {
            if (this.ports[position] == provinceIndex) {
                return true;
            }
        }
        return false;
    }

    public void addWing(String nameId, int provinceIndex) {
        this.wingNames = Columns.fit(this.wingNames, this.wingCount + 1);
        this.wingProvinces = Columns.fit(this.wingProvinces, this.wingCount + 1);
        this.wingNames[this.wingCount] = nameId;
        this.wingProvinces[this.wingCount] = provinceIndex;
        this.wingCount++;
    }

    public int fleetCount() {
        return this.fleetCount;
    }

    public int wingCount() {
        return this.wingCount;
    }

    public String wingName(int wing) {
        return this.wingNames[wing];
    }

    public int wingProvince(int wing) {
        return this.wingProvinces[wing];
    }

    public int unitCount() {
        return this.unitCount;
    }

    public int unitFormation(int unit) {
        return this.unitFormations[unit];
    }

    public String unitType(int unit) {
        return this.unitTypes[unit];
    }

    public String unitName(int unit) {
        return this.unitNames[unit];
    }

    public float unitStrength(int unit) {
        return this.unitStrengths[unit];
    }

    public float unitOrganisation(int unit) {
        return this.unitOrganisations[unit];
    }

    public float unitExperience(int unit) {
        return this.unitExperiences[unit];
    }

    public float formationAttack(int formation) {
        return this.formationAttacks[formation];
    }

    public float formationDefence(int formation) {
        return this.formationDefences[formation];
    }

    public float formationSpeed(int formation) {
        return this.formationSpeeds[formation];
    }

    public int frontCount() {
        return this.frontCount;
    }

    public int indexOfFront(long frontId) {
        for (int i = 0; i < this.frontCount; i++) {
            if (this.frontIds[i] == frontId) {
                return i;
            }
        }
        return -1;
    }

    public long frontId(int front) {
        return this.frontIds[front];
    }

    public int frontEnemy(int front) {
        return this.frontEnemies[front];
    }

    public int frontProvince(int front) {
        return this.frontProvinces[front];
    }

    public float frontOwnStrength(int front) {
        return this.frontOwnStrengths[front];
    }

    public float frontEnemyStrength(int front) {
        return this.frontEnemyStrengths[front];
    }

    public float frontOwnProgress(int front) {
        return this.frontOwnProgresses[front];
    }

    public float frontEnemyProgress(int front) {
        return this.frontEnemyProgresses[front];
    }

    public int frontOwnProvinceCount(int front) {
        return this.frontOwnProvinceCounts[front];
    }

    public int frontEnemyProvinceCount(int front) {
        return this.frontEnemyProvinceCounts[front];
    }

    public int frontBattles(int front) {
        return this.frontBattles[front];
    }

    public int battleCount() {
        return this.battleCount;
    }

    public int battleProvince(int battle) {
        return this.battleProvinces[battle];
    }

    public int battleAttacker(int battle) {
        return this.battleAttackers[battle];
    }

    public int battleDefender(int battle) {
        return this.battleDefenders[battle];
    }

    public float battleAttackerStrength(int battle) {
        return this.battleAttackerStrengths[battle];
    }

    public float battleDefenderStrength(int battle) {
        return this.battleDefenderStrengths[battle];
    }

    public int battleStartDay(int battle) {
        return this.battleStartDays[battle];
    }

    public boolean battlePlayerAttacks(int battle) {
        return this.battlePlayerAttacks[battle];
    }

    public int formationCount() {
        return this.formationCount;
    }

    public int indexOfFormation(long formationId) {
        for (int i = 0; i < this.formationCount; i++) {
            if (this.formationIds[i] == formationId) {
                return i;
            }
        }
        return -1;
    }

    public long formationId(int formation) {
        return this.formationIds[formation];
    }

    public String formationName(int formation) {
        return this.formationNames[formation];
    }

    public int formationProvince(int formation) {
        return this.formationProvinces[formation];
    }

    public int formationState(int formation) {
        return this.formationStates[formation];
    }

    public boolean formationAdvancing(int formation) {
        return this.formationOrders[formation] == ArmyOrder.ADVANCE.ordinal();
    }

    public boolean formationGuerrilla(int formation) {
        return this.formationOrders[formation] == ArmyOrder.GUERRILLA.ordinal();
    }

    public int formationFront(int formation) {
        return this.formationFronts[formation];
    }

    public int formationRegion(int formation) {
        return this.formationRegions[formation];
    }

    public int formationArrivalDay(int formation) {
        return this.formationArrivalDays[formation];
    }

    public int formationUnits(int formation) {
        return this.formationUnits[formation];
    }

    public float formationStrength(int formation) {
        return this.formationStrengths[formation];
    }

    public float formationOrganisation(int formation) {
        return this.unitAverage(formation, this.formationOrganisations[formation]);
    }

    public float formationExperience(int formation) {
        return this.unitAverage(formation, this.formationExperiences[formation]);
    }

    public float formationMen(int formation) {
        return this.formationMen[formation];
    }

    public float formationFullMen(int formation) {
        return this.formationFullMen[formation];
    }

    public boolean formationOrdered(int formation) {
        return this.formationOrdered[formation];
    }

    public float unitMen(int unit) {
        return this.unitMen[unit];
    }

    public void setReinforcement(float supply, float recruits) {
        this.supply = supply;
        this.recruits = recruits;
    }

    public float supply() {
        return this.supply;
    }

    public float recruits() {
        return this.recruits;
    }

    private float unitAverage(int formation, float sum) {
        int units = this.formationUnits[formation];
        return units == 0 ? 0f : sum / units;
    }
}
