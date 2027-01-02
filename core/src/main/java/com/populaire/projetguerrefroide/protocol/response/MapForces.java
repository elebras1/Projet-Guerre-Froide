package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class MapForces extends Response {
    public static final int NONE = 0;
    public static final int MOVING = 1;
    public static final int BATTLE = 2;
    public static final int ADVANCING = 3;
    public static final int HOLDING = 4;
    public static final int ROUTED = 5;
    public static final int OWN_CAMP = 0;
    public static final int ENEMY_CAMP = 1;
    public static final int NO_FRONT = -1;
    private long[] formationIds = new long[64];
    private String[] nameIds = new String[64];
    private int[] provinces = new int[64];
    private int[] countries = new int[64];
    private int[] activities = new int[64];
    private String[] types = new String[64];
    private int[] priorities = new int[64];
    private int[] camps = new int[64];
    private int[] fronts = new int[64];
    private boolean[] fleets = new boolean[64];
    private float[] men = new float[64];
    private int count;

    public void clear() {
        this.count = 0;
    }

    public void addFormation(long formationId, String nameId, int provinceIndex, int countryIndex, int activity, String type, int priority, int camp, int front, boolean fleet, float men) {
        int size = this.count + 1;
        this.formationIds = Columns.fit(this.formationIds, size);
        this.nameIds = Columns.fit(this.nameIds, size);
        this.provinces = Columns.fit(this.provinces, size);
        this.countries = Columns.fit(this.countries, size);
        this.activities = Columns.fit(this.activities, size);
        this.types = Columns.fit(this.types, size);
        this.priorities = Columns.fit(this.priorities, size);
        this.camps = Columns.fit(this.camps, size);
        this.fronts = Columns.fit(this.fronts, size);
        this.fleets = Columns.fit(this.fleets, size);
        this.men = Columns.fit(this.men, size);
        int position = this.count;
        this.formationIds[position] = formationId;
        this.nameIds[position] = nameId;
        this.provinces[position] = provinceIndex;
        this.countries[position] = countryIndex;
        this.activities[position] = activity;
        this.types[position] = type;
        this.priorities[position] = priority;
        this.camps[position] = camp;
        this.fronts[position] = front;
        this.fleets[position] = fleet;
        this.men[position] = men;
        this.count++;
    }

    public int count() {
        return this.count;
    }

    public long formationId(int position) {
        return this.formationIds[position];
    }

    public String nameId(int position) {
        return this.nameIds[position];
    }

    public int province(int position) {
        return this.provinces[position];
    }

    public int country(int position) {
        return this.countries[position];
    }

    public int activity(int position) {
        return this.activities[position];
    }

    public String type(int position) {
        return this.types[position];
    }

    public int priority(int position) {
        return this.priorities[position];
    }

    public int camp(int position) {
        return this.camps[position];
    }

    public int front(int position) {
        return this.fronts[position];
    }

    public boolean fleet(int position) {
        return this.fleets[position];
    }

    public float men(int position) {
        return this.men[position];
    }
}
