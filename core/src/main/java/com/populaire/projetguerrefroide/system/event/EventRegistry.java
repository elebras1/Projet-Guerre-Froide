package com.populaire.projetguerrefroide.system.event;

import com.github.tommyettinger.ds.IntList;
import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.component.*;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;

import java.util.Arrays;
import java.util.List;

public final class EventRegistry {
    private final List<EventDefinition> events = new ObjectList<>();
    private final List<DecisionDefinition> decisions = new ObjectList<>();
    private final List<EventDefinition> rootEvents = new ObjectList<>();
    private final LongIntMap eventIndexes = new LongIntMap();
    private final LongIntMap decisionIndexes = new LongIntMap();
    private final LongList countryModifierIds = new LongList();
    private final List<String> pendingEffectNames = new ObjectList<>();
    private int[] pendingEffectCounts = new int[0];
    private int[] firedCounts = new int[0];
    private int[] takenCounts = new int[0];
    private final LongIntMap countryIndexes = new LongIntMap();
    private long[] countryIds = new long[0];
    private long[] countryKeys = new long[0];
    private int[] ownedStarts = new int[0];
    private int[] ownedCounts = new int[0];
    private long[] ownedProvinces = new long[0];
    private float[] lostNational = new float[0];
    private boolean[] neighbours = new boolean[0];
    private final LongIntMap regionIndexes = new LongIntMap();
    private int[] regionStarts = new int[0];
    private int[] regionCounts = new int[0];
    private long[] regionProvinces = new long[0];
    private int logSize;
    private int[] logDays = new int[256];
    private long[] logCountries = new long[256];
    private int[] logEvents = new int[256];
    private int[] logOptions = new int[256];
    private int[] logPending = new int[256];

    public void addEvent(EventDefinition event) {
        this.eventIndexes.put(event.entityId(), this.events.size());
        this.events.add(event);
        if (!event.triggeredOnly()) {
            this.rootEvents.add(event);
        }
        this.firedCounts = new int[this.events.size()];
    }

    public void addDecision(DecisionDefinition decision) {
        this.decisionIndexes.put(decision.entityId(), this.decisions.size());
        this.decisions.add(decision);
        this.takenCounts = new int[this.decisions.size()];
    }

    public void addCountryModifier(long modifierId) {
        if (!this.countryModifierIds.contains(modifierId)) {
            this.countryModifierIds.add(modifierId);
        }
    }

    public int pendingEffect(String name) {
        int index = this.pendingEffectNames.indexOf(name);
        if (index >= 0) {
            return index;
        }
        this.pendingEffectNames.add(name);
        this.pendingEffectCounts = new int[this.pendingEffectNames.size()];
        return this.pendingEffectNames.size() - 1;
    }

    public List<EventDefinition> events() {
        return this.events;
    }

    public List<DecisionDefinition> decisions() {
        return this.decisions;
    }

    public List<EventDefinition> rootEvents() {
        return this.rootEvents;
    }

    public EventDefinition eventOf(long eventId) {
        return this.events.get(this.eventIndexes.getOrDefault(eventId, -1));
    }

    public DecisionDefinition decisionOf(long decisionId) {
        return this.decisions.get(this.decisionIndexes.getOrDefault(decisionId, -1));
    }

    public LongList countryModifierIds() {
        return this.countryModifierIds;
    }

    public List<String> pendingEffectNames() {
        return this.pendingEffectNames;
    }

    public int pendingEffectCount(int index) {
        return this.pendingEffectCounts[index];
    }

    void countPendingEffect(int index) {
        this.pendingEffectCounts[index]++;
    }

    public int firedCount(int eventIndex) {
        return this.firedCounts[eventIndex];
    }

    public int takenCount(int decisionIndex) {
        return this.takenCounts[decisionIndex];
    }

    void recordFiring(int day, long countryId, EventDefinition event, int option, int pending) {
        this.firedCounts[event.index()]++;
        this.record(day, countryId, event.index(), option, pending);
    }

    void recordDecision(int day, long countryId, DecisionDefinition decision) {
        this.takenCounts[decision.index()]++;
        this.record(day, countryId, -1 - decision.index(), 0, decision.pendingEffects());
    }

    private void record(int day, long countryId, int entry, int option, int pending) {
        if (this.logSize == this.logDays.length) {
            int capacity = this.logSize * 2;
            this.logDays = Arrays.copyOf(this.logDays, capacity);
            this.logCountries = Arrays.copyOf(this.logCountries, capacity);
            this.logEvents = Arrays.copyOf(this.logEvents, capacity);
            this.logOptions = Arrays.copyOf(this.logOptions, capacity);
            this.logPending = Arrays.copyOf(this.logPending, capacity);
        }
        this.logDays[this.logSize] = day;
        this.logCountries[this.logSize] = countryId;
        this.logEvents[this.logSize] = entry;
        this.logOptions[this.logSize] = option;
        this.logPending[this.logSize] = pending;
        this.logSize++;
    }

    public int logSize() {
        return this.logSize;
    }

    public int logDay(int entry) {
        return this.logDays[entry];
    }

    public long logCountry(int entry) {
        return this.logCountries[entry];
    }

    public EventDefinition logEvent(int entry) {
        int index = this.logEvents[entry];
        return index >= 0 ? this.events.get(index) : null;
    }

    public DecisionDefinition logDecision(int entry) {
        int index = this.logEvents[entry];
        return index < 0 ? this.decisions.get(-1 - index) : null;
    }

    public int logOption(int entry) {
        return this.logOptions[entry];
    }

    public int logPending(int entry) {
        return this.logPending[entry];
    }

    public void clearLog() {
        this.logSize = 0;
    }

    public void buildTables(World world) {
        LongList countries = new LongList();
        Query countryQuery = world.query().with(Country.class).build();
        countryQuery.each((long id) -> countries.add(id));
        countryQuery.destruct();
        int countryCount = countries.size();
        this.countryIds = countries.toArray();
        this.countryKeys = new long[countryCount];
        this.countryIndexes.clear();
        for (int c = 0; c < countryCount; c++) {
            this.countryIndexes.put(this.countryIds[c], c);
            this.countryKeys[c] = EventRandom.key(world.obtainEntity(this.countryIds[c]).name());
        }

        LongList provinces = new LongList();
        Query provinceQuery = world.query().with(Province.class).build();
        provinceQuery.each((long id) -> provinces.add(id));
        provinceQuery.destruct();
        this.regionIndexes.clear();
        this.ownedCounts = new int[countryCount];
        this.ownedStarts = new int[countryCount];
        int[] coreCounts = new int[countryCount];
        int[] lostCores = new int[countryCount];
        IntList regionCountList = new IntList();
        for (int p = 0; p < provinces.size(); p++) {
            ProvinceView province = world.obtainEntityView(provinces.get(p)).getView(Province.class);
            int owner = this.countryIndexes.getOrDefault(province.ownerId(), -1);
            if (owner >= 0) {
                this.ownedCounts[owner]++;
            }
            for (int k = 0; k < province.coreIdsLength(); k++) {
                int core = this.countryIndexes.getOrDefault(province.coreIds(k), -1);
                if (core >= 0) {
                    coreCounts[core]++;
                    if (province.controllerId() != province.coreIds(k)) {
                        lostCores[core]++;
                    }
                }
            }
            if (province.regionId() != 0) {
                int region = this.regionIndexes.getOrDefault(province.regionId(), -1);
                if (region < 0) {
                    region = regionCountList.size();
                    this.regionIndexes.put(province.regionId(), region);
                    regionCountList.add(0);
                }
                regionCountList.set(region, regionCountList.get(region) + 1);
            }
        }
        int start = 0;
        for (int c = 0; c < countryCount; c++) {
            this.ownedStarts[c] = start;
            start += this.ownedCounts[c];
        }
        this.ownedProvinces = new long[start];
        int regionCount = regionCountList.size();
        this.regionCounts = new int[regionCount];
        this.regionStarts = new int[regionCount];
        int regionStart = 0;
        for (int r = 0; r < regionCount; r++) {
            this.regionStarts[r] = regionStart;
            regionStart += regionCountList.get(r);
        }
        this.regionProvinces = new long[regionStart];
        int[] filled = new int[countryCount];
        for (int p = 0; p < provinces.size(); p++) {
            long provinceId = provinces.get(p);
            ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
            int owner = this.countryIndexes.getOrDefault(province.ownerId(), -1);
            if (owner >= 0) {
                this.ownedProvinces[this.ownedStarts[owner] + filled[owner]++] = provinceId;
            }
            if (province.regionId() != 0) {
                int region = this.regionIndexes.get(province.regionId());
                this.regionProvinces[this.regionStarts[region] + this.regionCounts[region]++] = provinceId;
            }
        }
        this.lostNational = new float[countryCount];
        for (int c = 0; c < countryCount; c++) {
            this.lostNational[c] = coreCounts[c] == 0 ? 0f : (float) lostCores[c] / coreCounts[c];
        }

        this.neighbours = new boolean[countryCount * countryCount];
        for (int p = 0; p < provinces.size(); p++) {
            EntityView provinceEntity = world.obtainEntityView(provinces.get(p));
            int owner = this.countryIndexes.getOrDefault(provinceEntity.<ProvinceView>getView(Province.class).ownerId(), -1);
            if (owner < 0 || !provinceEntity.has(Adjacencies.class)) {
                continue;
            }
            AdjacenciesView adjacencies = provinceEntity.getView(Adjacencies.class);
            for (int a = 0; a < adjacencies.provinceIdsLength(); a++) {
                long adjacentId = adjacencies.provinceIds(a);
                if (adjacentId == 0) {
                    break;
                }
                EntityView adjacent = world.obtainEntityView(adjacentId);
                if (!adjacent.has(Province.class)) {
                    continue;
                }
                long adjacentOwnerId = adjacent.<ProvinceView>getView(Province.class).ownerId();
                int adjacentOwner = this.countryIndexes.getOrDefault(adjacentOwnerId, -1);
                if (adjacentOwner >= 0 && adjacentOwner != owner) {
                    this.neighbours[owner * countryCount + adjacentOwner] = true;
                    this.neighbours[adjacentOwner * countryCount + owner] = true;
                }
            }
        }
    }

    public int countryCount() {
        return this.countryIds.length;
    }

    public long countryId(int index) {
        return this.countryIds[index];
    }

    public long countryKey(int index) {
        return this.countryKeys[index];
    }

    public int countryIndex(long countryId) {
        return this.countryIndexes.getOrDefault(countryId, -1);
    }

    public boolean exists(long countryId) {
        int index = this.countryIndex(countryId);
        return index >= 0 && this.ownedCounts[index] > 0;
    }

    public int ownedCount(int countryIndex) {
        return this.ownedCounts[countryIndex];
    }

    public long ownedProvince(int countryIndex, int rank) {
        return this.ownedProvinces[this.ownedStarts[countryIndex] + rank];
    }

    public float lostNational(int countryIndex) {
        return this.lostNational[countryIndex];
    }

    public boolean neighbours(int first, int second) {
        return this.neighbours[first * this.countryIds.length + second];
    }

    public int regionIndex(long regionId) {
        return this.regionIndexes.getOrDefault(regionId, -1);
    }

    public int regionCount(int regionIndex) {
        return this.regionCounts[regionIndex];
    }

    public long regionProvince(int regionIndex, int rank) {
        return this.regionProvinces[this.regionStarts[regionIndex] + rank];
    }
}
