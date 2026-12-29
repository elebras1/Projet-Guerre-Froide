package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class CountryOverview extends Response {
    private int countryIndex;
    private int population;
    private int manpower;
    private long grossDomesticProduct;
    private long money;
    private int supplies;
    private int fuel;
    private float diplomaticInfluence;
    private int uranium;
    private int dissent;
    private int nationalUnity;
    private int ranking;
    private int warCount;
    private long[] warIds = new long[4];
    private int[] warEnemies = new int[4];
    private float[] warScores = new float[4];

    public void set(int countryIndex, int population, int manpower, long grossDomesticProduct, long money, int supplies, int fuel, float diplomaticInfluence, int uranium, int dissent, int nationalUnity, int ranking) {
        this.countryIndex = countryIndex;
        this.population = population;
        this.manpower = manpower;
        this.grossDomesticProduct = grossDomesticProduct;
        this.money = money;
        this.supplies = supplies;
        this.fuel = fuel;
        this.diplomaticInfluence = diplomaticInfluence;
        this.uranium = uranium;
        this.dissent = dissent;
        this.nationalUnity = nationalUnity;
        this.ranking = ranking;
        this.warCount = 0;
    }

    public void addWar(long warId, int enemyIndex, float score) {
        int position = this.warCount++;
        this.warIds = Columns.fit(this.warIds, this.warCount);
        this.warEnemies = Columns.fit(this.warEnemies, this.warCount);
        this.warScores = Columns.fit(this.warScores, this.warCount);
        this.warIds[position] = warId;
        this.warEnemies[position] = enemyIndex;
        this.warScores[position] = score;
    }

    public int warCount() {
        return this.warCount;
    }

    public long warId(int war) {
        return this.warIds[war];
    }

    public int warEnemy(int war) {
        return this.warEnemies[war];
    }

    public float warScore(int war) {
        return this.warScores[war];
    }

    public int countryIndex() {
        return this.countryIndex;
    }

    public int population() {
        return this.population;
    }

    public int manpower() {
        return this.manpower;
    }

    public long grossDomesticProduct() {
        return this.grossDomesticProduct;
    }

    public long money() {
        return this.money;
    }

    public int supplies() {
        return this.supplies;
    }

    public int fuel() {
        return this.fuel;
    }

    public float diplomaticInfluence() {
        return this.diplomaticInfluence;
    }

    public int uranium() {
        return this.uranium;
    }

    public int dissent() {
        return this.dissent;
    }

    public int nationalUnity() {
        return this.nationalUnity;
    }

    public int ranking() {
        return this.ranking;
    }
}
