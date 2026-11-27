package com.populaire.projetguerrefroide.protocol.catalog;

public final class LawTable {
    private final int[] groupIndexes;
    private final int[] groupEnactmentDays;
    private final float[][] positions;
    private final String[][] requirementNameIds;
    private final String[][] modifierNameIds;
    private final float[][] modifierValues;
    private final boolean[][] modifierOverrides;

    public LawTable(int[] groupIndexes, int[] groupEnactmentDays, float[][] positions, String[][] requirementNameIds, String[][] modifierNameIds, float[][] modifierValues, boolean[][] modifierOverrides) {
        this.groupIndexes = groupIndexes;
        this.groupEnactmentDays = groupEnactmentDays;
        this.positions = positions;
        this.requirementNameIds = requirementNameIds;
        this.modifierNameIds = modifierNameIds;
        this.modifierValues = modifierValues;
        this.modifierOverrides = modifierOverrides;
    }

    public int groupIndex(int lawIndex) {
        return this.groupIndexes[lawIndex];
    }

    public int groupEnactmentDays(int lawGroupIndex) {
        return this.groupEnactmentDays[lawGroupIndex];
    }

    public float position(int lawIndex, int ideologyIndex) {
        return this.positions[lawIndex][ideologyIndex];
    }

    public int requirementCount(int lawIndex) {
        return this.requirementNameIds[lawIndex].length;
    }

    public String requirementNameId(int lawIndex, int requirement) {
        return this.requirementNameIds[lawIndex][requirement];
    }

    public int modifierCount(int lawIndex) {
        return this.modifierNameIds[lawIndex].length;
    }

    public String modifierNameId(int lawIndex, int modifier) {
        return this.modifierNameIds[lawIndex][modifier];
    }

    public float modifierValue(int lawIndex, int modifier) {
        return this.modifierValues[lawIndex][modifier];
    }

    public boolean modifierOverride(int lawIndex, int modifier) {
        return this.modifierOverrides[lawIndex][modifier];
    }
}
