package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class NationalMarket extends Response {
    public static final int RESOURCE_GOODS = 0;
    public static final int ADVANCED_GOODS = 1;
    public static final int SERVICE_GOODS = 2;
    public static final int MILITARY_GOODS = 3;
    private int[] goodIndexes = new int[64];
    private int[] groups = new int[64];
    private float[] productions = new float[64];
    private float[] demands = new float[64];
    private float[] prices = new float[64];
    private float[] basePrices = new float[64];
    private float[] stocks = new float[64];
    private float[] imports = new float[64];
    private float[] exports = new float[64];
    private int count;

    public void clear() {
        this.count = 0;
    }

    public void addGood(int goodIndex, int group, float production, float demand, float price, float basePrice, float stock, float imported, float exported) {
        int size = this.count + 1;
        this.goodIndexes = Columns.fit(this.goodIndexes, size);
        this.groups = Columns.fit(this.groups, size);
        this.productions = Columns.fit(this.productions, size);
        this.demands = Columns.fit(this.demands, size);
        this.prices = Columns.fit(this.prices, size);
        this.basePrices = Columns.fit(this.basePrices, size);
        this.stocks = Columns.fit(this.stocks, size);
        this.imports = Columns.fit(this.imports, size);
        this.exports = Columns.fit(this.exports, size);
        this.goodIndexes[this.count] = goodIndex;
        this.groups[this.count] = group;
        this.productions[this.count] = production;
        this.demands[this.count] = demand;
        this.prices[this.count] = price;
        this.basePrices[this.count] = basePrice;
        this.stocks[this.count] = stock;
        this.imports[this.count] = imported;
        this.exports[this.count] = exported;
        this.count++;
    }

    public int count() {
        return this.count;
    }

    public int goodIndex(int position) {
        return this.goodIndexes[position];
    }

    public int group(int position) {
        return this.groups[position];
    }

    public float production(int position) {
        return this.productions[position];
    }

    public float demand(int position) {
        return this.demands[position];
    }

    public float price(int position) {
        return this.prices[position];
    }

    public float basePrice(int position) {
        return this.basePrices[position];
    }

    public float stock(int position) {
        return this.stocks[position];
    }

    public float imported(int position) {
        return this.imports[position];
    }

    public float exported(int position) {
        return this.exports[position];
    }
}
