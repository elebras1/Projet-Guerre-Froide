package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class PoliticalMap extends Response {
    public static final int REBELS = -2;
    public static final int FRONT_NEUTRAL = 0;
    public static final int FRONT_PLAYER = 1;
    public static final int FRONT_ENEMY = 2;
    private int[] owners = new int[0];
    private int[] controllers = new int[0];
    private int[] fronts = new int[0];
    private int[] colonizers = new int[0];
    private int[] capitals = new int[0];
    private boolean[] withProvinces = new boolean[0];

    public void clear(int provinceCount, int countryCount) {
        this.owners = Columns.fit(this.owners, provinceCount);
        this.controllers = Columns.fit(this.controllers, provinceCount);
        this.fronts = Columns.fit(this.fronts, provinceCount);
        this.colonizers = Columns.fit(this.colonizers, countryCount);
        this.capitals = Columns.fit(this.capitals, countryCount);
        this.withProvinces = Columns.fit(this.withProvinces, countryCount);
        for (int i = 0; i < countryCount; i++) {
            this.colonizers[i] = -1;
            this.capitals[i] = -1;
            this.withProvinces[i] = false;
        }
        for (int i = 0; i < provinceCount; i++) {
            this.owners[i] = -1;
            this.controllers[i] = -1;
            this.fronts[i] = 0;
        }
    }

    public void setProvince(int provinceIndex, int ownerIndex, int controllerIndex) {
        this.owners[provinceIndex] = ownerIndex;
        this.controllers[provinceIndex] = controllerIndex;
        if (ownerIndex >= 0) {
            this.withProvinces[ownerIndex] = true;
        }
    }

    public void addFront(int provinceIndex, int slot) {
        int fronts = this.fronts[provinceIndex];
        if ((fronts & 0xFFFF) == 0) {
            this.fronts[provinceIndex] = fronts | slot;
        } else if ((fronts >>> 16) == 0) {
            this.fronts[provinceIndex] = fronts | slot << 16;
        }
    }

    public void setCountry(int countryIndex, int colonizerIndex, int capitalProvinceIndex) {
        this.colonizers[countryIndex] = colonizerIndex;
        this.capitals[countryIndex] = capitalProvinceIndex;
    }

    public static int frontSlot(int frontNumber, int tone, int side) {
        return (frontNumber + 1) << 3 | tone << 1 | side;
    }

    public int owner(int provinceIndex) {
        return this.owners[provinceIndex];
    }

    public int controller(int provinceIndex) {
        return this.controllers[provinceIndex];
    }

    public int fronts(int provinceIndex) {
        return this.fronts[provinceIndex];
    }

    public int colonizer(int countryIndex) {
        return this.colonizers[countryIndex];
    }

    public int capital(int countryIndex) {
        return this.capitals[countryIndex];
    }

    public boolean hasProvinces(int countryIndex) {
        return this.withProvinces[countryIndex];
    }
}
