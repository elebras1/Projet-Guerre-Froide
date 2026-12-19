package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class MapForces extends Response {
    public static final int NONE = 0;
    public static final int MOVING = 1;
    public static final int BATTLE = 2;
    public static final int ADVANCING = 3;
    public static final int HOLDING = 4;
    public static final int ROUTED = 5;
    private long[] formationIds = new long[64];
    private String[] nameIds = new String[64];
    private int[] provinces = new int[64];
    private int[] countries = new int[64];
    private int[] activities = new int[64];
    private String[] types = new String[64];
    private int[] priorities = new int[64];
    private int count;

    public void clear() {
        this.count = 0;
    }

    public int addFormation(long formationId, String nameId, int provinceIndex, int countryIndex, int activity) {
        int size = this.count + 1;
        this.formationIds = Columns.fit(this.formationIds, size);
        this.nameIds = Columns.fit(this.nameIds, size);
        this.provinces = Columns.fit(this.provinces, size);
        this.countries = Columns.fit(this.countries, size);
        this.activities = Columns.fit(this.activities, size);
        this.types = Columns.fit(this.types, size);
        this.priorities = Columns.fit(this.priorities, size);
        int position = this.count;
        this.formationIds[position] = formationId;
        this.nameIds[position] = nameId;
        this.provinces[position] = provinceIndex;
        this.countries[position] = countryIndex;
        this.activities[position] = activity;
        this.types[position] = null;
        this.priorities[position] = Integer.MIN_VALUE;
        this.count++;
        return position;
    }

    public void offerType(int position, String type, int priority) {
        if (priority > this.priorities[position]) {
            this.priorities[position] = priority;
            this.types[position] = type;
        }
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
}
