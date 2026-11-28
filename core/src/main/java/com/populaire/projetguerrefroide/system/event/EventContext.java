package com.populaire.projetguerrefroide.system.event;

import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.MinisterSearch;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.LAW_GROUP_COUNT;

public final class EventContext {
    final World world;
    final EcsConstants ecsConstants;
    final EventRegistry registry;
    final EventPopulations populations;
    final MinisterSearch ministerSearch;
    final long[] lawIds = new long[LAW_GROUP_COUNT];
    long seed;
    int today;
    int year;
    int month;
    long root;
    long from;
    long country;
    long province;
    long ideology;
    long drawKey;
    int draws;

    public EventContext(World world, EcsConstants ecsConstants, EventRegistry registry) {
        this.world = world;
        this.ecsConstants = ecsConstants;
        this.registry = registry;
        this.populations = new EventPopulations(world);
        this.ministerSearch = new MinisterSearch(world);
    }

    public void day(int epochDay, long seed) {
        this.today = epochDay;
        this.seed = seed;
        long z = epochDay + 719468L;
        long era = Math.floorDiv(z, 146097L);
        long dayOfEra = z - era * 146097L;
        long yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36524 - dayOfEra / 146096) / 365;
        long dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100);
        long monthPrime = (5 * dayOfYear + 2) / 153;
        this.month = (int) (monthPrime < 10 ? monthPrime + 3 : monthPrime - 9);
        this.year = (int) (yearOfEra + era * 400 + (this.month <= 2 ? 1 : 0));
    }

    public void begin(long root, long from, long drawKey) {
        this.root = root;
        this.from = from;
        this.country = root;
        this.province = 0;
        this.ideology = 0;
        this.drawKey = drawKey;
        this.draws = 0;
    }

    double draw() {
        return EventRandom.unit(this.seed, this.today, this.drawKey, this.draws++);
    }

    public int today() {
        return this.today;
    }

    public long root() {
        return this.root;
    }
}
