package com.populaire.projetguerrefroide.system.event;

public final class DecisionDefinition {
    private final int index;
    private final String name;
    private final long entityId;
    private final long randomKey;
    private final String theme;
    private final String category;
    private final String picture;
    private final int earliestDay;
    private final int latestDay;
    private final boolean aiBehaviour;
    private Condition potential;
    private long subjectId;
    private Condition allow;
    private Effect effect;
    private Weight aiWillDo;
    private int pendingEffects;

    public DecisionDefinition(int index, String name, long entityId, String theme, String category, String picture, int earliestDay, int latestDay, boolean aiBehaviour) {
        this.index = index;
        this.name = name;
        this.entityId = entityId;
        this.randomKey = EventRandom.key(name);
        this.theme = theme;
        this.category = category;
        this.picture = picture;
        this.earliestDay = earliestDay;
        this.latestDay = latestDay;
        this.aiBehaviour = aiBehaviour;
    }

    public void define(Condition potential, Condition allow, Effect effect, Weight aiWillDo, int pendingEffects) {
        this.potential = potential;
        this.subjectId = Conditions.requiredCountry(potential);
        this.allow = allow;
        this.effect = effect;
        this.aiWillDo = aiWillDo;
        this.pendingEffects = pendingEffects;
    }

    public int index() {
        return this.index;
    }

    public String name() {
        return this.name;
    }

    public long entityId() {
        return this.entityId;
    }

    public long randomKey() {
        return this.randomKey;
    }

    public String theme() {
        return this.theme;
    }

    public String category() {
        return this.category;
    }

    public String picture() {
        return this.picture;
    }

    public boolean inWindow(int day) {
        return day >= this.earliestDay && day <= this.latestDay;
    }

    public boolean aiBehaviour() {
        return this.aiBehaviour;
    }

    public long subjectId() {
        return this.subjectId;
    }

    public Condition potential() {
        return this.potential;
    }

    public Condition allow() {
        return this.allow;
    }

    public Effect effect() {
        return this.effect;
    }

    public Weight aiWillDo() {
        return this.aiWillDo;
    }

    public int pendingEffects() {
        return this.pendingEffects;
    }
}
