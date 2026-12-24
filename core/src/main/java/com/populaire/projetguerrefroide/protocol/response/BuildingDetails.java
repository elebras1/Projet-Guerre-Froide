package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class BuildingDetails extends Response {
    private long buildingId;
    private int buildingTypeIndex;
    private int regionIndex;
    private int maxLevel;
    private int[] inputGoods = new int[8];
    private int inputGoodCount;
    private float[] inputSupplies = new float[8];
    private int outputGoodIndex;
    private float outputGoodAmount;
    private int workers;
    private int maxWorkers;
    private boolean suspended;
    private boolean stateControlled;
    private int machineYear;
    private float equipmentShare;
    private float potentialShare;
    private IndustryLimit limit = IndustryLimit.MACHINES;
    private BuildingOwner owner = BuildingOwner.STATE;
    private int level;
    private int levelsQueued;
    private float production;
    private float profit;

    public void clear(long buildingId) {
        this.buildingId = buildingId;
        this.inputGoodCount = 0;
    }

    public void set(int buildingTypeIndex, int regionIndex, int maxLevel, int outputGoodIndex, float outputGoodAmount, int workers, int maxWorkers, boolean suspended, boolean stateControlled) {
        this.buildingTypeIndex = buildingTypeIndex;
        this.regionIndex = regionIndex;
        this.maxLevel = maxLevel;
        this.outputGoodIndex = outputGoodIndex;
        this.outputGoodAmount = outputGoodAmount;
        this.workers = workers;
        this.maxWorkers = maxWorkers;
        this.suspended = suspended;
        this.stateControlled = stateControlled;
    }

    public void setResult(BuildingOwner owner, int level, int levelsQueued, float production, float profit) {
        this.owner = owner;
        this.level = level;
        this.levelsQueued = levelsQueued;
        this.production = production;
        this.profit = profit;
    }

    public void setEquipment(int machineYear, float equipmentShare, float potentialShare, IndustryLimit limit) {
        this.machineYear = machineYear;
        this.equipmentShare = equipmentShare;
        this.potentialShare = potentialShare;
        this.limit = limit;
    }

    public void addInputGood(int goodIndex, float supply) {
        this.inputGoods = Columns.fit(this.inputGoods, this.inputGoodCount + 1);
        this.inputSupplies = Columns.fit(this.inputSupplies, this.inputGoodCount + 1);
        this.inputSupplies[this.inputGoodCount] = supply;
        this.inputGoods[this.inputGoodCount++] = goodIndex;
    }

    public long buildingId() {
        return this.buildingId;
    }

    public int buildingTypeIndex() {
        return this.buildingTypeIndex;
    }

    public int regionIndex() {
        return this.regionIndex;
    }

    public int maxLevel() {
        return this.maxLevel;
    }

    public int inputGoodCount() {
        return this.inputGoodCount;
    }

    public int inputGood(int position) {
        return this.inputGoods[position];
    }

    public float inputSupply(int position) {
        return this.inputSupplies[position];
    }

    public int outputGoodIndex() {
        return this.outputGoodIndex;
    }

    public float outputGoodAmount() {
        return this.outputGoodAmount;
    }

    public int workers() {
        return this.workers;
    }

    public int maxWorkers() {
        return this.maxWorkers;
    }

    public boolean suspended() {
        return this.suspended;
    }

    public boolean stateControlled() {
        return this.stateControlled;
    }

    public int machineYear() {
        return this.machineYear;
    }

    public float equipmentShare() {
        return this.equipmentShare;
    }

    public float potentialShare() {
        return this.potentialShare;
    }

    public BuildingOwner owner() {
        return this.owner;
    }

    public int level() {
        return this.level;
    }

    public int levelsQueued() {
        return this.levelsQueued;
    }

    public float production() {
        return this.production;
    }

    public float profit() {
        return this.profit;
    }

    public IndustryLimit limit() {
        return this.limit;
    }
}
