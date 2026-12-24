package com.populaire.projetguerrefroide.system.plan;

public enum PlanPriority {
    BALANCED("balanced", 1f, 1f, 1f, 0.6f, 1f),
    HEAVY_INDUSTRY("heavy_industry", 1.6f, 0.5f, 0.6f, 0.8f, 0.88f),
    CONSUMER_GOODS("consumer_goods", 0.8f, 1.6f, 1f, 0.4f, 1.1f),
    AGRICULTURE("agriculture", 0.8f, 0.8f, 1.8f, 0.4f, 1f),
    DEFENCE("defence", 1.2f, 0.5f, 0.6f, 1.8f, 0.86f);

    private static final PlanPriority[] VALUES = values();
    private final String key;
    private final float[] weights;
    private final float wageFactor;

    PlanPriority(String key, float heavyIndustry, float consumerGoods, float agriculture, float defence, float wageFactor) {
        this.key = key;
        this.weights = new float[] {heavyIndustry, consumerGoods, agriculture, defence};
        this.wageFactor = wageFactor;
    }

    public String key() {
        return this.key;
    }

    public float weight(int sector) {
        return this.weights[sector];
    }

    public float wageFactor() {
        return this.wageFactor;
    }

    public static PlanPriority of(int ordinal) {
        return VALUES[ordinal];
    }

    public static PlanPriority forKey(String key) {
        for (PlanPriority priority : VALUES) {
            if (priority.key.equals(key)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Unknown plan priority: " + key);
    }
}
