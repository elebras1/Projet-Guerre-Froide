package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

import java.util.Arrays;

public final class FleetRange extends Response {
    private long formationId;
    private float[] presences = new float[0];
    private int[] days = new int[0];

    public void clear(long formationId, int zoneCount) {
        this.formationId = formationId;
        if (this.presences.length != zoneCount) {
            this.presences = new float[zoneCount];
            this.days = new int[zoneCount];
        }
        Arrays.fill(this.presences, 0f);
    }

    public void setZone(int zone, float presence, int days) {
        this.presences[zone] = presence;
        this.days[zone] = days;
    }

    public long formationId() {
        return this.formationId;
    }

    public int zoneCount() {
        return this.presences.length;
    }

    public boolean reachable(int zone) {
        return this.presences[zone] > 0f;
    }

    public float presence(int zone) {
        return this.presences[zone];
    }

    public int days(int zone) {
        return this.days[zone];
    }
}
