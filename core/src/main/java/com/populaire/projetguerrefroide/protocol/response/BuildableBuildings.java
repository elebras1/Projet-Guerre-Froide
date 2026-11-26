package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class BuildableBuildings extends Response {
    private int regionIndex;
    private boolean allowed;
    private int[] buildingTypes = new int[32];
    private int[] outputGoods = new int[32];
    private int[] workforces = new int[32];
    private float[] costs = new float[32];
    private int[] days = new int[32];
    private int[] inputStarts = new int[32];
    private int[] inputCounts = new int[32];
    private int count;
    private int[] inputGoods = new int[128];
    private int inputCount;

    public void clear(int regionIndex) {
        this.regionIndex = regionIndex;
        this.allowed = false;
        this.count = 0;
        this.inputCount = 0;
    }

    public void allowed(boolean allowed) {
        this.allowed = allowed;
    }

    public void addBuilding(int buildingTypeIndex, int outputGoodIndex, int workforce, float cost, int days) {
        int size = this.count + 1;
        this.buildingTypes = Columns.fit(this.buildingTypes, size);
        this.outputGoods = Columns.fit(this.outputGoods, size);
        this.workforces = Columns.fit(this.workforces, size);
        this.costs = Columns.fit(this.costs, size);
        this.days = Columns.fit(this.days, size);
        this.inputStarts = Columns.fit(this.inputStarts, size);
        this.inputCounts = Columns.fit(this.inputCounts, size);
        this.buildingTypes[this.count] = buildingTypeIndex;
        this.outputGoods[this.count] = outputGoodIndex;
        this.workforces[this.count] = workforce;
        this.costs[this.count] = cost;
        this.days[this.count] = days;
        this.inputStarts[this.count] = this.inputCount;
        this.inputCounts[this.count] = 0;
        this.count++;
    }

    public void addInputGood(int goodIndex) {
        this.inputGoods = Columns.fit(this.inputGoods, this.inputCount + 1);
        this.inputGoods[this.inputCount++] = goodIndex;
        this.inputCounts[this.count - 1]++;
    }

    public int regionIndex() {
        return this.regionIndex;
    }

    public boolean allowed() {
        return this.allowed;
    }

    public int count() {
        return this.count;
    }

    public int buildingType(int building) {
        return this.buildingTypes[building];
    }

    public int outputGood(int building) {
        return this.outputGoods[building];
    }

    public int workforce(int building) {
        return this.workforces[building];
    }

    public float cost(int building) {
        return this.costs[building];
    }

    public int days(int building) {
        return this.days[building];
    }

    public int inputCount(int building) {
        return this.inputCounts[building];
    }

    public int inputGood(int building, int position) {
        return this.inputGoods[this.inputStarts[building] + position];
    }
}
