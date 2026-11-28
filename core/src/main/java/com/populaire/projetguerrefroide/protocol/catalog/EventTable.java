package com.populaire.projetguerrefroide.protocol.catalog;

import com.github.tommyettinger.ds.LongIntMap;

public final class EventTable {
    private final String[] themes;
    private final long[] eventIds;
    private final String[] titles;
    private final String[] descriptions;
    private final String[] pictures;
    private final boolean[] major;
    private final String[][] optionNames;
    private final boolean[][] optionHistorical;
    private final int[][] optionPendingEffects;
    private final LongIntMap eventIndexes;
    private final long[] decisionIds;
    private final String[] decisionNames;
    private final String[] decisionCategories;
    private final String[] decisionPictures;
    private final int[] decisionPendingEffects;
    private final LongIntMap decisionIndexes;

    public EventTable(String[] themes, long[] eventIds, String[] titles, String[] descriptions, String[] pictures, boolean[] major, String[][] optionNames,
                      boolean[][] optionHistorical, int[][] optionPendingEffects, long[] decisionIds, String[] decisionNames,
                      String[] decisionCategories, String[] decisionPictures, int[] decisionPendingEffects) {
        this.themes = themes;
        this.eventIds = eventIds;
        this.titles = titles;
        this.descriptions = descriptions;
        this.pictures = pictures;
        this.major = major;
        this.optionNames = optionNames;
        this.optionHistorical = optionHistorical;
        this.optionPendingEffects = optionPendingEffects;
        this.decisionIds = decisionIds;
        this.decisionNames = decisionNames;
        this.decisionCategories = decisionCategories;
        this.decisionPictures = decisionPictures;
        this.decisionPendingEffects = decisionPendingEffects;
        this.eventIndexes = indexes(eventIds);
        this.decisionIndexes = indexes(decisionIds);
    }

    private static LongIntMap indexes(long[] entityIds) {
        LongIntMap indexes = new LongIntMap(Math.max(entityIds.length, 1));
        indexes.setDefaultValue(-1);
        for (int index = 0; index < entityIds.length; index++) {
            indexes.put(entityIds[index], index);
        }
        return indexes;
    }

    public String[] themes() {
        return this.themes;
    }

    public int eventCount() {
        return this.eventIds.length;
    }

    public int eventIndexOf(long eventId) {
        return this.eventIndexes.get(eventId);
    }

    public long eventId(int index) {
        return this.eventIds[index];
    }

    public String title(int index) {
        return this.titles[index];
    }

    public String description(int index) {
        return this.descriptions[index];
    }

    public String picture(int index) {
        return this.pictures[index];
    }

    public boolean major(int index) {
        return this.major[index];
    }

    public int optionCount(int index) {
        return this.optionNames[index].length;
    }

    public String optionName(int index, int option) {
        return this.optionNames[index][option];
    }

    public boolean optionHistorical(int index, int option) {
        return this.optionHistorical[index][option];
    }

    public int optionPendingEffects(int index, int option) {
        return this.optionPendingEffects[index][option];
    }

    public int decisionCount() {
        return this.decisionIds.length;
    }

    public int decisionIndexOf(long decisionId) {
        return this.decisionIndexes.get(decisionId);
    }

    public long decisionId(int index) {
        return this.decisionIds[index];
    }

    public String decisionName(int index) {
        return this.decisionNames[index];
    }

    public String decisionCategory(int index) {
        return this.decisionCategories[index];
    }

    public String decisionPicture(int index) {
        return this.decisionPictures[index];
    }

    public int decisionPendingEffects(int index) {
        return this.decisionPendingEffects[index];
    }
}
