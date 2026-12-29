package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class ProductionOverview extends Response {
    public static final int LAND = 0;
    public static final int SEA = 1;
    public static final int AIR = 2;
    public static final int FORCE_COUNT = 3;
    private final int[] deploymentProvinces = new int[FORCE_COUNT];
    private final int[] forceUnits = new int[FORCE_COUNT];
    private final float[] forceAmmunition = new float[FORCE_COUNT];
    private final float[] forceFuel = new float[FORCE_COUNT];
    private long population;
    private float posts;
    private float filledPosts;
    private float supplySatisfaction;
    private long[] unitTypeIds = new long[32];
    private String[] unitNames = new String[32];
    private int[] forces = new int[32];
    private float[] attacks = new float[32];
    private float[] defences = new float[32];
    private int[] organisations = new int[32];
    private float[] speeds = new float[32];
    private float[] costs = new float[32];
    private int[] days = new int[32];
    private int[] crews = new int[32];
    private int[] goodStarts = new int[32];
    private int[] goodCounts = new int[32];
    private int[] upkeepStarts = new int[32];
    private int[] upkeepCounts = new int[32];
    private float[] upkeepCosts = new float[32];
    private float[] fuels = new float[32];
    private int typeCount;
    private int[] goods = new int[64];
    private float[] goodAmounts = new float[64];
    private float[] goodCosts = new float[64];
    private int goodCount;
    private String[] serviceNames = new String[32];
    private int[] serviceForces = new int[32];
    private int[] serviceUnits = new int[32];
    private float[] serviceStrengths = new float[32];
    private int serviceCount;
    private long[] orderIds = new long[32];
    private int[] orderGroups = new int[32];
    private int orderIdCount;
    private long[] orderTypeIds = new long[32];
    private int[] orderUnits = new int[32];
    private String[] orderNames = new String[32];
    private int[] orderForces = new int[32];
    private int[] orderDaysLeft = new int[32];
    private float[] orderProgress = new float[32];
    private float[] orderCosts = new float[32];
    private int[] orderGoodStarts = new int[32];
    private int[] orderGoodCounts = new int[32];
    private int orderCount;
    private int[] orderGoods = new int[64];
    private float[] orderGoodsDelivered = new float[64];
    private float[] orderGoodsOrdered = new float[64];
    private int orderGoodCount;

    public void clear() {
        this.population = 0;
        this.typeCount = 0;
        this.goodCount = 0;
        this.serviceCount = 0;
        this.orderIdCount = 0;
        this.orderCount = 0;
        this.orderGoodCount = 0;
    }

    public void setMilitary(float posts, float filledPosts, float supplySatisfaction) {
        this.posts = posts;
        this.filledPosts = filledPosts;
        this.supplySatisfaction = supplySatisfaction;
    }

    public void setForce(int force, int deploymentProvince) {
        this.deploymentProvinces[force] = deploymentProvince;
        this.forceUnits[force] = 0;
        this.forceAmmunition[force] = 0f;
        this.forceFuel[force] = 0f;
    }

    public void addPopulation(long population) {
        this.population += population;
    }

    public void addForceUnit(int force, float ammunition, float fuel) {
        this.forceUnits[force]++;
        this.forceAmmunition[force] += ammunition;
        this.forceFuel[force] += fuel;
    }

    public void addServiceUnit(String name, int force, float strength) {
        int service = 0;
        while (service < this.serviceCount && !this.serviceNames[service].equals(name)) {
            service++;
        }
        if (service == this.serviceCount) {
            int size = this.serviceCount + 1;
            this.serviceNames = Columns.fit(this.serviceNames, size);
            this.serviceForces = Columns.fit(this.serviceForces, size);
            this.serviceUnits = Columns.fit(this.serviceUnits, size);
            this.serviceStrengths = Columns.fit(this.serviceStrengths, size);
            this.serviceNames[service] = name;
            this.serviceForces[service] = force;
            this.serviceUnits[service] = 0;
            this.serviceStrengths[service] = 0f;
            this.serviceCount++;
        }
        this.serviceUnits[service]++;
        this.serviceStrengths[service] += strength;
    }

    public void addUnitType(long unitTypeId, String name, int force, float attack, float defence, int organisation, float speed, float cost, int days, int crew) {
        int size = this.typeCount + 1;
        this.unitTypeIds = Columns.fit(this.unitTypeIds, size);
        this.unitNames = Columns.fit(this.unitNames, size);
        this.forces = Columns.fit(this.forces, size);
        this.attacks = Columns.fit(this.attacks, size);
        this.defences = Columns.fit(this.defences, size);
        this.organisations = Columns.fit(this.organisations, size);
        this.speeds = Columns.fit(this.speeds, size);
        this.costs = Columns.fit(this.costs, size);
        this.days = Columns.fit(this.days, size);
        this.crews = Columns.fit(this.crews, size);
        this.goodStarts = Columns.fit(this.goodStarts, size);
        this.goodCounts = Columns.fit(this.goodCounts, size);
        this.upkeepStarts = Columns.fit(this.upkeepStarts, size);
        this.upkeepCounts = Columns.fit(this.upkeepCounts, size);
        this.upkeepCosts = Columns.fit(this.upkeepCosts, size);
        this.fuels = Columns.fit(this.fuels, size);
        this.unitTypeIds[this.typeCount] = unitTypeId;
        this.unitNames[this.typeCount] = name;
        this.forces[this.typeCount] = force;
        this.attacks[this.typeCount] = attack;
        this.defences[this.typeCount] = defence;
        this.organisations[this.typeCount] = organisation;
        this.speeds[this.typeCount] = speed;
        this.costs[this.typeCount] = cost;
        this.days[this.typeCount] = days;
        this.crews[this.typeCount] = crew;
        this.goodStarts[this.typeCount] = this.goodCount;
        this.goodCounts[this.typeCount] = 0;
        this.upkeepStarts[this.typeCount] = this.goodCount;
        this.upkeepCounts[this.typeCount] = 0;
        this.upkeepCosts[this.typeCount] = 0f;
        this.fuels[this.typeCount] = 0f;
        this.typeCount++;
    }

    public void addGood(int goodIndex, float amount, float cost) {
        this.addTypeGood(goodIndex, amount, cost);
        this.goodCounts[this.typeCount - 1]++;
        this.upkeepStarts[this.typeCount - 1]++;
    }

    public void addUpkeepGood(int goodIndex, float amount, float cost) {
        this.addTypeGood(goodIndex, amount, cost);
        this.upkeepCounts[this.typeCount - 1]++;
        this.upkeepCosts[this.typeCount - 1] += cost;
    }

    public void setFuel(float fuel) {
        this.fuels[this.typeCount - 1] = fuel;
    }

    public void addOrder(long unitTypeId, String name, int force, int daysLeft) {
        int size = this.orderCount + 1;
        this.orderTypeIds = Columns.fit(this.orderTypeIds, size);
        this.orderUnits = Columns.fit(this.orderUnits, size);
        this.orderNames = Columns.fit(this.orderNames, size);
        this.orderForces = Columns.fit(this.orderForces, size);
        this.orderDaysLeft = Columns.fit(this.orderDaysLeft, size);
        this.orderProgress = Columns.fit(this.orderProgress, size);
        this.orderCosts = Columns.fit(this.orderCosts, size);
        this.orderGoodStarts = Columns.fit(this.orderGoodStarts, size);
        this.orderGoodCounts = Columns.fit(this.orderGoodCounts, size);
        this.orderTypeIds[this.orderCount] = unitTypeId;
        this.orderUnits[this.orderCount] = 0;
        this.orderNames[this.orderCount] = name;
        this.orderForces[this.orderCount] = force;
        this.orderDaysLeft[this.orderCount] = daysLeft;
        this.orderProgress[this.orderCount] = 0f;
        this.orderCosts[this.orderCount] = 0f;
        this.orderGoodStarts[this.orderCount] = this.orderGoodCount;
        this.orderGoodCounts[this.orderCount] = 0;
        this.orderCount++;
    }

    public void addOrderUnit(int order, long orderId, float progress, float cost) {
        int size = this.orderIdCount + 1;
        this.orderIds = Columns.fit(this.orderIds, size);
        this.orderGroups = Columns.fit(this.orderGroups, size);
        this.orderIds[this.orderIdCount] = orderId;
        this.orderGroups[this.orderIdCount] = order;
        this.orderIdCount++;
        this.orderUnits[order]++;
        this.orderProgress[order] += progress;
        this.orderCosts[order] += cost;
    }

    public void addOrderUnitGood(int order, int position, float delivered, float ordered) {
        int good = this.orderGoodStarts[order] + position;
        this.orderGoodsDelivered[good] += delivered;
        this.orderGoodsOrdered[good] += ordered;
    }

    public void addOrderGood(int goodIndex) {
        int size = this.orderGoodCount + 1;
        this.orderGoods = Columns.fit(this.orderGoods, size);
        this.orderGoodsDelivered = Columns.fit(this.orderGoodsDelivered, size);
        this.orderGoodsOrdered = Columns.fit(this.orderGoodsOrdered, size);
        this.orderGoods[this.orderGoodCount] = goodIndex;
        this.orderGoodsDelivered[this.orderGoodCount] = 0f;
        this.orderGoodsOrdered[this.orderGoodCount] = 0f;
        this.orderGoodCount++;
        this.orderGoodCounts[this.orderCount - 1]++;
    }

    public int deploymentProvince(int force) {
        return this.deploymentProvinces[force];
    }

    public int forceUnits(int force) {
        return this.forceUnits[force];
    }

    public float forceAmmunition(int force) {
        return this.forceAmmunition[force];
    }

    public float forceFuel(int force) {
        return this.forceFuel[force];
    }

    public long population() {
        return this.population;
    }

    public float posts() {
        return this.posts;
    }

    public float filledPosts() {
        return this.filledPosts;
    }

    public float supplySatisfaction() {
        return this.supplySatisfaction;
    }

    public int serviceCount() {
        return this.serviceCount;
    }

    public String serviceName(int service) {
        return this.serviceNames[service];
    }

    public int serviceForce(int service) {
        return this.serviceForces[service];
    }

    public int serviceUnits(int service) {
        return this.serviceUnits[service];
    }

    public float serviceStrength(int service) {
        return this.serviceStrengths[service] / this.serviceUnits[service];
    }

    public int typeCount() {
        return this.typeCount;
    }

    public int typeCount(int force) {
        int count = 0;
        for (int type = 0; type < this.typeCount; type++) {
            if (this.forces[type] == force) {
                count++;
            }
        }
        return count;
    }

    public int costRank(int type) {
        int rank = 0;
        for (int other = 0; other < this.typeCount; other++) {
            if (this.forces[other] == this.forces[type] && (this.costs[other] < this.costs[type] || this.costs[other] == this.costs[type] && other < type)) {
                rank++;
            }
        }
        return rank;
    }

    public int typeOrCheapest(int force, long unitTypeId) {
        int cheapest = -1;
        for (int type = 0; type < this.typeCount; type++) {
            if (this.forces[type] != force) {
                continue;
            }
            if (this.unitTypeIds[type] == unitTypeId) {
                return type;
            }
            if (cheapest < 0 || this.costs[type] < this.costs[cheapest]) {
                cheapest = type;
            }
        }
        return cheapest;
    }

    public long unitTypeId(int type) {
        return this.unitTypeIds[type];
    }

    public String unitName(int type) {
        return this.unitNames[type];
    }

    public int force(int type) {
        return this.forces[type];
    }

    public float attack(int type) {
        return this.attacks[type];
    }

    public float defence(int type) {
        return this.defences[type];
    }

    public int organisation(int type) {
        return this.organisations[type];
    }

    public float speed(int type) {
        return this.speeds[type];
    }

    public float cost(int type) {
        return this.costs[type];
    }

    public int days(int type) {
        return this.days[type];
    }

    public int crew(int type) {
        return this.crews[type];
    }

    public int goodCount(int type) {
        return this.goodCounts[type];
    }

    public int good(int type, int position) {
        return this.goods[this.goodStarts[type] + position];
    }

    public float goodAmount(int type, int position) {
        return this.goodAmounts[this.goodStarts[type] + position];
    }

    public float goodCost(int type, int position) {
        return this.goodCosts[this.goodStarts[type] + position];
    }

    public float upkeepCost(int type) {
        return this.upkeepCosts[type];
    }

    public float fuel(int type) {
        return this.fuels[type];
    }

    public int upkeepGoodCount(int type) {
        return this.upkeepCounts[type];
    }

    public int upkeepGood(int type, int position) {
        return this.goods[this.upkeepStarts[type] + position];
    }

    public float upkeepGoodAmount(int type, int position) {
        return this.goodAmounts[this.upkeepStarts[type] + position];
    }

    public float upkeepGoodCost(int type, int position) {
        return this.goodCosts[this.upkeepStarts[type] + position];
    }

    public int orderCount() {
        return this.orderCount;
    }

    public int orderIdCount() {
        return this.orderIdCount;
    }

    public long orderId(int index) {
        return this.orderIds[index];
    }

    public int orderGroup(int index) {
        return this.orderGroups[index];
    }

    public long orderTypeId(int order) {
        return this.orderTypeIds[order];
    }

    public int orderUnits(int order) {
        return this.orderUnits[order];
    }

    public String orderName(int order) {
        return this.orderNames[order];
    }

    public int orderForce(int order) {
        return this.orderForces[order];
    }

    public int orderDaysLeft(int order) {
        return this.orderDaysLeft[order];
    }

    public float orderProgress(int order) {
        return this.orderProgress[order] / this.orderUnits[order];
    }

    public float orderCost(int order) {
        return this.orderCosts[order];
    }

    public int orderGoodCount(int order) {
        return this.orderGoodCounts[order];
    }

    public int orderGood(int order, int position) {
        return this.orderGoods[this.orderGoodStarts[order] + position];
    }

    public float orderGoodDelivered(int order, int position) {
        return this.orderGoodsDelivered[this.orderGoodStarts[order] + position];
    }

    public float orderGoodOrdered(int order, int position) {
        return this.orderGoodsOrdered[this.orderGoodStarts[order] + position];
    }

    private void addTypeGood(int goodIndex, float amount, float cost) {
        int size = this.goodCount + 1;
        this.goods = Columns.fit(this.goods, size);
        this.goodAmounts = Columns.fit(this.goodAmounts, size);
        this.goodCosts = Columns.fit(this.goodCosts, size);
        this.goods[this.goodCount] = goodIndex;
        this.goodAmounts[this.goodCount] = amount;
        this.goodCosts[this.goodCount] = cost;
        this.goodCount++;
    }
}
