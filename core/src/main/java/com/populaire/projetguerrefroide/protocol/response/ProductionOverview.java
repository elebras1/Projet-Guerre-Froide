package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class ProductionOverview extends Response {
    public static final int LAND = 0;
    public static final int SEA = 1;
    public static final int AIR = 2;
    private long[] unitTypeIds = new long[32];
    private String[] unitNames = new String[32];
    private int[] forces = new int[32];
    private float[] attacks = new float[32];
    private float[] defences = new float[32];
    private int[] organisations = new int[32];
    private float[] speeds = new float[32];
    private float[] costs = new float[32];
    private int[] days = new int[32];
    private boolean[] deployable = new boolean[32];
    private int[] goodStarts = new int[32];
    private int[] goodCounts = new int[32];
    private int typeCount;
    private int[] goods = new int[64];
    private float[] goodAmounts = new float[64];
    private int goodCount;
    private long[] orderIds = new long[32];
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
        this.typeCount = 0;
        this.goodCount = 0;
        this.orderCount = 0;
        this.orderGoodCount = 0;
    }

    public void addUnitType(long unitTypeId, String name, int force, float attack, float defence, int organisation, float speed, float cost, int days, boolean deployable) {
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
        this.deployable = Columns.fit(this.deployable, size);
        this.goodStarts = Columns.fit(this.goodStarts, size);
        this.goodCounts = Columns.fit(this.goodCounts, size);
        this.unitTypeIds[this.typeCount] = unitTypeId;
        this.unitNames[this.typeCount] = name;
        this.forces[this.typeCount] = force;
        this.attacks[this.typeCount] = attack;
        this.defences[this.typeCount] = defence;
        this.organisations[this.typeCount] = organisation;
        this.speeds[this.typeCount] = speed;
        this.costs[this.typeCount] = cost;
        this.days[this.typeCount] = days;
        this.deployable[this.typeCount] = deployable;
        this.goodStarts[this.typeCount] = this.goodCount;
        this.goodCounts[this.typeCount] = 0;
        this.typeCount++;
    }

    public void addGood(int goodIndex, float amount) {
        this.goods = Columns.fit(this.goods, this.goodCount + 1);
        this.goodAmounts = Columns.fit(this.goodAmounts, this.goodCount + 1);
        this.goods[this.goodCount] = goodIndex;
        this.goodAmounts[this.goodCount] = amount;
        this.goodCount++;
        this.goodCounts[this.typeCount - 1]++;
    }

    public void addOrder(long orderId, String name, int force, int daysLeft, float progress, float cost) {
        int size = this.orderCount + 1;
        this.orderIds = Columns.fit(this.orderIds, size);
        this.orderNames = Columns.fit(this.orderNames, size);
        this.orderForces = Columns.fit(this.orderForces, size);
        this.orderDaysLeft = Columns.fit(this.orderDaysLeft, size);
        this.orderProgress = Columns.fit(this.orderProgress, size);
        this.orderCosts = Columns.fit(this.orderCosts, size);
        this.orderGoodStarts = Columns.fit(this.orderGoodStarts, size);
        this.orderGoodCounts = Columns.fit(this.orderGoodCounts, size);
        this.orderIds[this.orderCount] = orderId;
        this.orderNames[this.orderCount] = name;
        this.orderForces[this.orderCount] = force;
        this.orderDaysLeft[this.orderCount] = daysLeft;
        this.orderProgress[this.orderCount] = progress;
        this.orderCosts[this.orderCount] = cost;
        this.orderGoodStarts[this.orderCount] = this.orderGoodCount;
        this.orderGoodCounts[this.orderCount] = 0;
        this.orderCount++;
    }

    public void addOrderGood(int goodIndex, float delivered, float ordered) {
        int size = this.orderGoodCount + 1;
        this.orderGoods = Columns.fit(this.orderGoods, size);
        this.orderGoodsDelivered = Columns.fit(this.orderGoodsDelivered, size);
        this.orderGoodsOrdered = Columns.fit(this.orderGoodsOrdered, size);
        this.orderGoods[this.orderGoodCount] = goodIndex;
        this.orderGoodsDelivered[this.orderGoodCount] = delivered;
        this.orderGoodsOrdered[this.orderGoodCount] = ordered;
        this.orderGoodCount++;
        this.orderGoodCounts[this.orderCount - 1]++;
    }

    public int typeCount() {
        return this.typeCount;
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

    public boolean deployable(int type) {
        return this.deployable[type];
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

    public int orderCount() {
        return this.orderCount;
    }

    public long orderId(int order) {
        return this.orderIds[order];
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
        return this.orderProgress[order];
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
}
