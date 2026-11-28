package com.populaire.projetguerrefroide.system.event;

public final class EventDefinition {
    private final int index;
    private final int id;
    private final long entityId;
    private final String theme;
    private final String title;
    private final String description;
    private final String picture;
    private final boolean triggeredOnly;
    private final boolean major;
    private final boolean fireOnlyOnce;
    private final int earliestDay;
    private final int latestDay;
    private final double meanTimeDays;
    private Condition trigger;
    private long subjectId;
    private Weight meanTime;
    private Effect immediate;
    private EventOption[] options;

    public EventDefinition(int index, int id, long entityId, String theme, String title, String description, String picture,
                           boolean triggeredOnly, boolean major, boolean fireOnlyOnce, int earliestDay, int latestDay, double meanTimeDays) {
        this.index = index;
        this.id = id;
        this.entityId = entityId;
        this.theme = theme;
        this.title = title;
        this.description = description;
        this.picture = picture;
        this.triggeredOnly = triggeredOnly;
        this.major = major;
        this.fireOnlyOnce = fireOnlyOnce;
        this.earliestDay = earliestDay;
        this.latestDay = latestDay;
        this.meanTimeDays = meanTimeDays;
    }

    public void define(Condition trigger, Weight meanTime, Effect immediate, EventOption[] options) {
        this.trigger = trigger;
        this.subjectId = Conditions.requiredCountry(trigger);
        this.meanTime = meanTime;
        this.immediate = immediate;
        this.options = options;
    }

    public int index() {
        return this.index;
    }

    public int id() {
        return this.id;
    }

    public long entityId() {
        return this.entityId;
    }

    public String theme() {
        return this.theme;
    }

    public String title() {
        return this.title;
    }

    public String description() {
        return this.description;
    }

    public String picture() {
        return this.picture;
    }

    public boolean triggeredOnly() {
        return this.triggeredOnly;
    }

    public boolean major() {
        return this.major;
    }

    public boolean fireOnlyOnce() {
        return this.fireOnlyOnce;
    }

    public boolean inWindow(int day) {
        return day >= this.earliestDay && day <= this.latestDay;
    }

    public double meanTimeDays() {
        return this.meanTimeDays;
    }

    public long subjectId() {
        return this.subjectId;
    }

    public Condition trigger() {
        return this.trigger;
    }

    public Weight meanTime() {
        return this.meanTime;
    }

    public Effect immediate() {
        return this.immediate;
    }

    public EventOption[] options() {
        return this.options;
    }
}
