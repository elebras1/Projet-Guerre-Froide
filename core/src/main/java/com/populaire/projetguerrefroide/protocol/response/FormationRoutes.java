package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class FormationRoutes extends Response {
    private long[] formationIds = new long[16];
    private long[] goalIds = new long[16];
    private boolean[] advancing = new boolean[16];
    private int[] days = new int[16];
    private int[] arrivalDays = new int[16];
    private float[] progresses = new float[16];
    private int[] starts = new int[17];
    private int[] provinces = new int[256];
    private int count;

    public void clear() {
        this.count = 0;
    }

    public void begin(long formationId, long goalId, boolean advancing) {
        int size = this.count + 1;
        this.formationIds = Columns.fit(this.formationIds, size);
        this.goalIds = Columns.fit(this.goalIds, size);
        this.advancing = Columns.fit(this.advancing, size);
        this.days = Columns.fit(this.days, size);
        this.arrivalDays = Columns.fit(this.arrivalDays, size);
        this.progresses = Columns.fit(this.progresses, size);
        this.starts = Columns.fit(this.starts, size + 1);
        this.formationIds[this.count] = formationId;
        this.goalIds[this.count] = goalId;
        this.advancing[this.count] = advancing;
        this.starts[size] = this.starts[this.count];
    }

    public void addProvince(int provinceIndex) {
        int end = this.starts[this.count + 1];
        this.provinces = Columns.fit(this.provinces, end + 1);
        this.provinces[end] = provinceIndex;
        this.starts[this.count + 1] = end + 1;
    }

    public void end(int days, int arrivalDay, int today) {
        this.days[this.count] = days;
        this.arrivalDays[this.count] = arrivalDay;
        this.progresses[this.count] = days == 0 ? 1f : Math.clamp(1f - (arrivalDay - today) / (float) days, 0f, 1f);
        this.count++;
    }

    public void copyFrom(FormationRoutes other) {
        this.clear();
        for (int route = 0; route < other.count; route++) {
            this.begin(other.formationIds[route], other.goalIds[route], other.advancing[route]);
            for (int position = other.starts[route]; position < other.starts[route + 1]; position++) {
                this.addProvince(other.provinces[position]);
            }
            this.days[route] = other.days[route];
            this.arrivalDays[route] = other.arrivalDays[route];
            this.progresses[route] = other.progresses[route];
            this.count++;
        }
    }

    public int count() {
        return this.count;
    }

    public int indexOfFormation(long formationId) {
        for (int route = 0; route < this.count; route++) {
            if (this.formationIds[route] == formationId) {
                return route;
            }
        }
        return -1;
    }

    public long formationId(int route) {
        return this.formationIds[route];
    }

    public long goalId(int route) {
        return this.goalIds[route];
    }

    public boolean advancing(int route) {
        return this.advancing[route];
    }

    public int days(int route) {
        return this.days[route];
    }

    public int arrivalDay(int route) {
        return this.arrivalDays[route];
    }

    public float progress(int route) {
        return this.progresses[route];
    }

    public int start(int route) {
        return this.starts[route];
    }

    public int end(int route) {
        return this.starts[route + 1];
    }

    public int province(int position) {
        return this.provinces[position];
    }

    public int origin(int route) {
        return this.provinces[this.starts[route]];
    }

    public int destination(int route) {
        return this.provinces[this.starts[route + 1] - 1];
    }
}
