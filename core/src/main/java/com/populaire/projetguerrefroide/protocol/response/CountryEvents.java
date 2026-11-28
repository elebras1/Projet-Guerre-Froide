package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class CountryEvents extends Response {
    public static final int DECISION_VISIBLE = 1;
    public static final int DECISION_POSSIBLE = 2;
    private long[] pendingIds = new long[4];
    private int[] eventIndexes = new int[4];
    private int[] fromCountryIndexes = new int[4];
    private int[] days = new int[4];
    private int[] deadlines = new int[4];
    private int[] defaultOptions = new int[4];
    private boolean[] resolved = new boolean[4];
    private int pendingCount;
    private int[] decisionIndexes = new int[16];
    private int[] decisionStates = new int[16];
    private int decisionCount;

    public void clear() {
        this.pendingCount = 0;
        this.decisionCount = 0;
    }

    public void addPending(long pendingId, int eventIndex, int fromCountryIndex, int day, int deadline, int defaultOption, boolean resolved) {
        this.pendingIds = Columns.fit(this.pendingIds, this.pendingCount + 1);
        this.eventIndexes = Columns.fit(this.eventIndexes, this.pendingCount + 1);
        this.fromCountryIndexes = Columns.fit(this.fromCountryIndexes, this.pendingCount + 1);
        this.days = Columns.fit(this.days, this.pendingCount + 1);
        this.deadlines = Columns.fit(this.deadlines, this.pendingCount + 1);
        this.defaultOptions = Columns.fit(this.defaultOptions, this.pendingCount + 1);
        this.resolved = Columns.fit(this.resolved, this.pendingCount + 1);
        this.pendingIds[this.pendingCount] = pendingId;
        this.eventIndexes[this.pendingCount] = eventIndex;
        this.fromCountryIndexes[this.pendingCount] = fromCountryIndex;
        this.days[this.pendingCount] = day;
        this.deadlines[this.pendingCount] = deadline;
        this.defaultOptions[this.pendingCount] = defaultOption;
        this.resolved[this.pendingCount] = resolved;
        this.pendingCount++;
    }

    public void addDecision(int decisionIndex, int state) {
        this.decisionIndexes = Columns.fit(this.decisionIndexes, this.decisionCount + 1);
        this.decisionStates = Columns.fit(this.decisionStates, this.decisionCount + 1);
        this.decisionIndexes[this.decisionCount] = decisionIndex;
        this.decisionStates[this.decisionCount] = state;
        this.decisionCount++;
    }

    public int pendingCount() {
        return this.pendingCount;
    }

    public long pendingId(int position) {
        return this.pendingIds[position];
    }

    public int eventIndex(int position) {
        return this.eventIndexes[position];
    }

    public int fromCountryIndex(int position) {
        return this.fromCountryIndexes[position];
    }

    public int day(int position) {
        return this.days[position];
    }

    public int deadline(int position) {
        return this.deadlines[position];
    }

    public int defaultOption(int position) {
        return this.defaultOptions[position];
    }

    public boolean resolved(int position) {
        return this.resolved[position];
    }

    public int decisionCount() {
        return this.decisionCount;
    }

    public int decisionIndex(int position) {
        return this.decisionIndexes[position];
    }

    public int decisionState(int position) {
        return this.decisionStates[position];
    }
}
