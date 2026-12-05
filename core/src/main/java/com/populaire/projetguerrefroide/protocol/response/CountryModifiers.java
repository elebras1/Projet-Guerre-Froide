package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class CountryModifiers extends Response {
    private int[] modifierIndexes = new int[4];
    private int[] endDays = new int[4];
    private float[] organisations = new float[4];
    private float[] exhaustionMilitancies = new float[4];
    private int count;

    public void clear() {
        this.count = 0;
    }

    public void add(int modifierIndex, int endDay, float organisation, float exhaustionMilitancy) {
        this.modifierIndexes = Columns.fit(this.modifierIndexes, this.count + 1);
        this.endDays = Columns.fit(this.endDays, this.count + 1);
        this.organisations = Columns.fit(this.organisations, this.count + 1);
        this.exhaustionMilitancies = Columns.fit(this.exhaustionMilitancies, this.count + 1);
        this.modifierIndexes[this.count] = modifierIndex;
        this.endDays[this.count] = endDay;
        this.organisations[this.count] = organisation;
        this.exhaustionMilitancies[this.count] = exhaustionMilitancy;
        this.count++;
    }

    public int count() {
        return this.count;
    }

    public int modifierIndex(int position) {
        return this.modifierIndexes[position];
    }

    public int endDay(int position) {
        return this.endDays[position];
    }

    public float organisation(int position) {
        return this.organisations[position];
    }

    public float exhaustionMilitancy(int position) {
        return this.exhaustionMilitancies[position];
    }
}
