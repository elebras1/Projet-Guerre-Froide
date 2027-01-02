package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class BattleDetails extends Response {
    public static final int ATTACKER = 0;
    public static final int DEFENDER = 1;
    private final int[] countries = new int[2];
    private final int[] dice = new int[2];
    private final float[] strengths = new float[2];
    private final float[] losses = new float[2];
    private final int[] reserves = new int[2];
    private final int[] unitCounts = new int[2];
    private String[][] unitTypes = new String[2][8];
    private String[][] unitNames = new String[2][8];
    private String[][] unitFormations = new String[2][8];
    private float[][] unitStrengths = new float[2][8];
    private float[][] unitOrganisations = new float[2][8];
    private boolean[][] unitBack = new boolean[2][8];
    private int provinceIndex;
    private int days;
    private boolean playerAttacks;
    private boolean guerrilla;
    private boolean surprise;

    public void clear(int provinceIndex) {
        this.provinceIndex = provinceIndex;
        this.unitCounts[ATTACKER] = 0;
        this.unitCounts[DEFENDER] = 0;
    }

    public void setBattle(int days, boolean playerAttacks, boolean guerrilla) {
        this.days = days;
        this.playerAttacks = playerAttacks;
        this.guerrilla = guerrilla;
        this.surprise = false;
    }

    public void markSurprise() {
        this.surprise = true;
    }

    public void setSide(int side, int countryIndex, int dice, float strength, float losses, int reserve) {
        this.countries[side] = countryIndex;
        this.dice[side] = dice;
        this.strengths[side] = strength;
        this.losses[side] = losses;
        this.reserves[side] = reserve;
    }

    public void addUnit(int side, String typeNameId, String nameId, String formationNameId, float strength, float organisation, boolean back) {
        int size = this.unitCounts[side] + 1;
        this.unitTypes[side] = Columns.fit(this.unitTypes[side], size);
        this.unitNames[side] = Columns.fit(this.unitNames[side], size);
        this.unitFormations[side] = Columns.fit(this.unitFormations[side], size);
        this.unitStrengths[side] = Columns.fit(this.unitStrengths[side], size);
        this.unitOrganisations[side] = Columns.fit(this.unitOrganisations[side], size);
        this.unitBack[side] = Columns.fit(this.unitBack[side], size);
        int position = this.unitCounts[side];
        this.unitTypes[side][position] = typeNameId;
        this.unitNames[side][position] = nameId;
        this.unitFormations[side][position] = formationNameId;
        this.unitStrengths[side][position] = strength;
        this.unitOrganisations[side][position] = organisation;
        this.unitBack[side][position] = back;
        this.unitCounts[side]++;
    }

    public int provinceIndex() {
        return this.provinceIndex;
    }

    public int days() {
        return this.days;
    }

    public boolean playerAttacks() {
        return this.playerAttacks;
    }

    public boolean guerrilla() {
        return this.guerrilla;
    }

    public boolean surprise() {
        return this.surprise;
    }

    public int country(int side) {
        return this.countries[side];
    }

    public int dice(int side) {
        return this.dice[side];
    }

    public float strength(int side) {
        return this.strengths[side];
    }

    public float losses(int side) {
        return this.losses[side];
    }

    public int reserve(int side) {
        return this.reserves[side];
    }

    public int unitCount(int side) {
        return this.unitCounts[side];
    }

    public String unitType(int side, int unit) {
        return this.unitTypes[side][unit];
    }

    public String unitName(int side, int unit) {
        return this.unitNames[side][unit];
    }

    public String unitFormation(int side, int unit) {
        return this.unitFormations[side][unit];
    }

    public float unitStrength(int side, int unit) {
        return this.unitStrengths[side][unit];
    }

    public float unitOrganisation(int side, int unit) {
        return this.unitOrganisations[side][unit];
    }

    public boolean unitBack(int side, int unit) {
        return this.unitBack[side][unit];
    }
}
