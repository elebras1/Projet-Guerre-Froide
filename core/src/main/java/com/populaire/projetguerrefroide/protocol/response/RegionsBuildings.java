package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class RegionsBuildings extends Response {
    private int[] regionIndexes = new int[32];
    private int[] regionPopulations = new int[32];
    private int[] regionWorkers = new int[32];
    private int[] regionWorkerRatios = new int[32];
    private int[] regionDevelopmentIndexes = new int[32];
    private int[] regionBuildingStarts = new int[32];
    private int[] regionBuildingCounts = new int[32];
    private int[] regionSiteStarts = new int[32];
    private int[] regionSiteCounts = new int[32];
    private int regionCount;
    private long[] buildingIds = new long[256];
    private int[] buildingTypes = new int[256];
    private int[] buildingSizes = new int[256];
    private int[] buildingMaxLevels = new int[256];
    private int[] buildingWorkers = new int[256];
    private int[] buildingMaxWorkers = new int[256];
    private int[] buildingOutputGoods = new int[256];
    private float[] buildingProductions = new float[256];
    private int[] buildingLevelsQueued = new int[256];
    private boolean[] buildingSuspended = new boolean[256];
    private int buildingCount;
    private int[] siteTypes = new int[64];
    private float[] siteProgresses = new float[64];
    private int siteCount;

    public void clear() {
        this.regionCount = 0;
        this.buildingCount = 0;
        this.siteCount = 0;
    }

    public void addRegion(int regionIndex, int population, int workers, int workerRatio, int developmentIndex) {
        int size = this.regionCount + 1;
        this.regionIndexes = Columns.fit(this.regionIndexes, size);
        this.regionPopulations = Columns.fit(this.regionPopulations, size);
        this.regionWorkers = Columns.fit(this.regionWorkers, size);
        this.regionWorkerRatios = Columns.fit(this.regionWorkerRatios, size);
        this.regionDevelopmentIndexes = Columns.fit(this.regionDevelopmentIndexes, size);
        this.regionBuildingStarts = Columns.fit(this.regionBuildingStarts, size);
        this.regionBuildingCounts = Columns.fit(this.regionBuildingCounts, size);
        this.regionSiteStarts = Columns.fit(this.regionSiteStarts, size);
        this.regionSiteCounts = Columns.fit(this.regionSiteCounts, size);
        this.regionIndexes[this.regionCount] = regionIndex;
        this.regionPopulations[this.regionCount] = population;
        this.regionWorkers[this.regionCount] = workers;
        this.regionWorkerRatios[this.regionCount] = workerRatio;
        this.regionDevelopmentIndexes[this.regionCount] = developmentIndex;
        this.regionBuildingStarts[this.regionCount] = this.buildingCount;
        this.regionBuildingCounts[this.regionCount] = 0;
        this.regionSiteStarts[this.regionCount] = this.siteCount;
        this.regionSiteCounts[this.regionCount] = 0;
        this.regionCount++;
    }

    public void addSite(int buildingTypeIndex, float progress) {
        int size = this.siteCount + 1;
        this.siteTypes = Columns.fit(this.siteTypes, size);
        this.siteProgresses = Columns.fit(this.siteProgresses, size);
        this.siteTypes[this.siteCount] = buildingTypeIndex;
        this.siteProgresses[this.siteCount] = progress;
        this.siteCount++;
        this.regionSiteCounts[this.regionCount - 1]++;
    }

    public void addBuilding(long buildingId, int buildingTypeIndex, int size, int maxLevel, int workers, float production, int levelsQueued, boolean suspended, int maxWorkers, int outputGood) {
        int capacity = this.buildingCount + 1;
        this.buildingIds = Columns.fit(this.buildingIds, capacity);
        this.buildingTypes = Columns.fit(this.buildingTypes, capacity);
        this.buildingSizes = Columns.fit(this.buildingSizes, capacity);
        this.buildingMaxLevels = Columns.fit(this.buildingMaxLevels, capacity);
        this.buildingWorkers = Columns.fit(this.buildingWorkers, capacity);
        this.buildingMaxWorkers = Columns.fit(this.buildingMaxWorkers, capacity);
        this.buildingOutputGoods = Columns.fit(this.buildingOutputGoods, capacity);
        this.buildingProductions = Columns.fit(this.buildingProductions, capacity);
        this.buildingLevelsQueued = Columns.fit(this.buildingLevelsQueued, capacity);
        this.buildingSuspended = Columns.fit(this.buildingSuspended, capacity);
        this.buildingIds[this.buildingCount] = buildingId;
        this.buildingTypes[this.buildingCount] = buildingTypeIndex;
        this.buildingSizes[this.buildingCount] = size;
        this.buildingMaxLevels[this.buildingCount] = maxLevel;
        this.buildingWorkers[this.buildingCount] = workers;
        this.buildingMaxWorkers[this.buildingCount] = maxWorkers;
        this.buildingOutputGoods[this.buildingCount] = outputGood;
        this.buildingProductions[this.buildingCount] = production;
        this.buildingLevelsQueued[this.buildingCount] = levelsQueued;
        this.buildingSuspended[this.buildingCount] = suspended;
        this.buildingCount++;
        this.regionBuildingCounts[this.regionCount - 1]++;
    }

    public int regionCount() {
        return this.regionCount;
    }

    public int regionIndex(int region) {
        return this.regionIndexes[region];
    }

    public int regionPopulation(int region) {
        return this.regionPopulations[region];
    }

    public int regionWorkers(int region) {
        return this.regionWorkers[region];
    }

    public int regionWorkerRatio(int region) {
        return this.regionWorkerRatios[region];
    }

    public int regionDevelopmentIndex(int region) {
        return this.regionDevelopmentIndexes[region];
    }

    public int regionBuildingStart(int region) {
        return this.regionBuildingStarts[region];
    }

    public int regionBuildingCount(int region) {
        return this.regionBuildingCounts[region];
    }

    public int regionSiteStart(int region) {
        return this.regionSiteStarts[region];
    }

    public int regionSiteCount(int region) {
        return this.regionSiteCounts[region];
    }

    public int siteType(int site) {
        return this.siteTypes[site];
    }

    public float siteProgress(int site) {
        return this.siteProgresses[site];
    }

    public int buildingMaxWorkers(int building) {
        return this.buildingMaxWorkers[building];
    }

    public int buildingOutputGood(int building) {
        return this.buildingOutputGoods[building];
    }

    public int buildingCount() {
        return this.buildingCount;
    }

    public long buildingId(int building) {
        return this.buildingIds[building];
    }

    public int buildingType(int building) {
        return this.buildingTypes[building];
    }

    public int buildingSize(int building) {
        return this.buildingSizes[building];
    }

    public int buildingMaxLevel(int building) {
        return this.buildingMaxLevels[building];
    }

    public int buildingWorkers(int building) {
        return this.buildingWorkers[building];
    }

    public float buildingProduction(int building) {
        return this.buildingProductions[building];
    }

    public int buildingLevelsQueued(int building) {
        return this.buildingLevelsQueued[building];
    }

    public boolean buildingSuspended(int building) {
        return this.buildingSuspended[building];
    }
}
