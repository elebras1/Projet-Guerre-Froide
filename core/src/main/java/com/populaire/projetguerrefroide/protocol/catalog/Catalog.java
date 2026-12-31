package com.populaire.projetguerrefroide.protocol.catalog;

import com.github.tommyettinger.ds.IntIntMap;

public final class Catalog {
    public static final int ECONOMY_BUILDING = 0;
    public static final int SPECIAL_BUILDING = 1;
    public static final int DEVELOPMENT_BUILDING = 2;
    private final ProvinceTable provinces;
    private final NamedTable regions;
    private final NamedTable seaZones;
    private final IntIntMap seaZoneByColor;
    private final NamedTable continents;
    private final NamedTable countries;
    private final NamedTable goods;
    private final NamedTable buildingTypes;
    private final NamedTable unitTypes;
    private final int[] buildingTypeKinds;
    private final NamedTable terrains;
    private final NamedTable modifiers;
    private final NamedTable cultures;
    private final NamedTable religions;
    private final NamedTable governments;
    private final NamedTable ministers;
    private final String[] ministerImages;
    private final NamedTable ideologies;
    private final NamedTable lawGroups;
    private final NamedTable laws;
    private final LawTable lawTable;
    private final EventTable events;
    private final int[] borderPixels;
    private final int rebelColor;

    public Catalog(ProvinceTable provinces, NamedTable regions, NamedTable seaZones, IntIntMap seaZoneByColor, NamedTable continents, NamedTable countries, NamedTable goods, NamedTable buildingTypes, int[] buildingTypeKinds, NamedTable unitTypes, NamedTable terrains, NamedTable modifiers, NamedTable cultures, NamedTable religions, NamedTable governments, NamedTable ministers, String[] ministerImages, NamedTable ideologies, NamedTable lawGroups, NamedTable laws, LawTable lawTable, EventTable events, int[] borderPixels, int rebelColor) {
        this.provinces = provinces;
        this.regions = regions;
        this.seaZones = seaZones;
        this.seaZoneByColor = seaZoneByColor;
        this.continents = continents;
        this.countries = countries;
        this.goods = goods;
        this.buildingTypes = buildingTypes;
        this.unitTypes = unitTypes;
        this.buildingTypeKinds = buildingTypeKinds;
        this.terrains = terrains;
        this.modifiers = modifiers;
        this.cultures = cultures;
        this.religions = religions;
        this.governments = governments;
        this.ministers = ministers;
        this.ministerImages = ministerImages;
        this.ideologies = ideologies;
        this.lawGroups = lawGroups;
        this.laws = laws;
        this.lawTable = lawTable;
        this.events = events;
        this.borderPixels = borderPixels;
        this.rebelColor = rebelColor;
    }

    public ProvinceTable provinces() {
        return this.provinces;
    }

    public NamedTable regions() {
        return this.regions;
    }

    public NamedTable seaZones() {
        return this.seaZones;
    }

    public int seaZoneOfColor(int color) {
        return this.seaZoneByColor.get(color);
    }

    public NamedTable continents() {
        return this.continents;
    }

    public NamedTable countries() {
        return this.countries;
    }

    public NamedTable goods() {
        return this.goods;
    }

    public NamedTable buildingTypes() {
        return this.buildingTypes;
    }

    public int buildingTypeKind(int buildingTypeIndex) {
        return this.buildingTypeKinds[buildingTypeIndex];
    }

    public NamedTable unitTypes() {
        return this.unitTypes;
    }

    public NamedTable terrains() {
        return this.terrains;
    }

    public NamedTable modifiers() {
        return this.modifiers;
    }

    public NamedTable cultures() {
        return this.cultures;
    }

    public NamedTable religions() {
        return this.religions;
    }

    public NamedTable governments() {
        return this.governments;
    }

    public NamedTable ministers() {
        return this.ministers;
    }

    public String ministerImage(int ministerIndex) {
        return this.ministerImages[ministerIndex];
    }

    public NamedTable ideologies() {
        return this.ideologies;
    }

    public NamedTable lawGroups() {
        return this.lawGroups;
    }

    public NamedTable laws() {
        return this.laws;
    }

    public int lawGroupIndex(int lawIndex) {
        return this.lawTable.groupIndex(lawIndex);
    }

    public LawTable lawTable() {
        return this.lawTable;
    }

    public int rebelColor() {
        return this.rebelColor;
    }

    public int[] borderPixels() {
        return this.borderPixels;
    }

    public EventTable events() {
        return this.events;
    }
}
