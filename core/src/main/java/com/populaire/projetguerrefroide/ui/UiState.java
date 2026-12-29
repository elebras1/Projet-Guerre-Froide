package com.populaire.projetguerrefroide.ui;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.protocol.request.MapMode;
import com.populaire.projetguerrefroide.protocol.request.SortType;

public final class UiState {
    private long version;
    private int selectedProvince = -1;
    private int hoveredProvince = -1;
    private long selectedBuilding;
    private boolean provincePanelOpen;
    private boolean economyPanelOpen;
    private boolean productionPanelOpen;
    private int buildForce = -1;
    private boolean countryRankingOpen;
    private boolean politicsPanelOpen;
    private int lawGroup = -1;
    private boolean diplomacyPanelOpen;
    private int diplomacyCountry = -1;
    private SortType regionSort = SortType.DEFAULT;
    private int economyTab;
    private int buildRegion = -1;
    private MapMode mapMode = MapMode.POLITICAL;
    private int requestedSpeed = 1;
    private boolean requestedPaused = true;
    private int playerCountry = -1;
    private final LongList selectedFormations = new LongList();
    private long formationSelectionVersion;

    public long version() {
        return this.version;
    }

    private void changed() {
        this.version++;
    }

    public int selectedProvince() {
        return this.selectedProvince;
    }

    public void selectProvince(int provinceIndex) {
        if (this.selectedProvince != provinceIndex) {
            this.selectedProvince = provinceIndex;
            this.changed();
        }
    }

    public int hoveredProvince() {
        return this.hoveredProvince;
    }

    public void hoverProvince(int provinceIndex) {
        if (this.hoveredProvince != provinceIndex) {
            this.hoveredProvince = provinceIndex;
            this.changed();
        }
    }

    public long selectedBuilding() {
        return this.selectedBuilding;
    }

    public void selectBuilding(long buildingId) {
        if (this.selectedBuilding != buildingId) {
            this.selectedBuilding = buildingId;
            this.changed();
        }
    }

    public boolean provincePanelOpen() {
        return this.provincePanelOpen;
    }

    public void provincePanelOpen(boolean open) {
        if (this.provincePanelOpen != open) {
            this.provincePanelOpen = open;
            this.changed();
        }
    }

    public boolean economyPanelOpen() {
        return this.economyPanelOpen;
    }

    public void economyPanelOpen(boolean open) {
        if (this.economyPanelOpen != open) {
            this.economyPanelOpen = open;
            this.changed();
        }
    }

    public boolean politicsPanelOpen() {
        return this.politicsPanelOpen;
    }

    public void politicsPanelOpen(boolean open) {
        if (this.politicsPanelOpen != open) {
            this.politicsPanelOpen = open;
            this.changed();
        }
    }

    public int lawGroup() {
        return this.lawGroup;
    }

    public void lawGroup(int lawGroupIndex) {
        if (this.lawGroup != lawGroupIndex) {
            this.lawGroup = lawGroupIndex;
            this.changed();
        }
    }

    public boolean diplomacyPanelOpen() {
        return this.diplomacyPanelOpen;
    }

    public void diplomacyPanelOpen(boolean open) {
        if (this.diplomacyPanelOpen != open) {
            this.diplomacyPanelOpen = open;
            this.changed();
        }
    }

    public int diplomacyCountry() {
        return this.diplomacyCountry;
    }

    public void diplomacyCountry(int countryIndex) {
        if (this.diplomacyCountry != countryIndex) {
            this.diplomacyCountry = countryIndex;
            this.changed();
        }
    }

    public boolean productionPanelOpen() {
        return this.productionPanelOpen;
    }

    public void productionPanelOpen(boolean open) {
        if (this.productionPanelOpen != open) {
            this.productionPanelOpen = open;
            this.changed();
        }
    }

    public int buildForce() {
        return this.buildForce;
    }

    public void buildForce(int force) {
        if (this.buildForce != force) {
            this.buildForce = force;
            this.changed();
        }
    }

    public boolean countryRankingOpen() {
        return this.countryRankingOpen;
    }

    public void countryRankingOpen(boolean open) {
        if (this.countryRankingOpen != open) {
            this.countryRankingOpen = open;
            this.changed();
        }
    }

    public SortType regionSort() {
        return this.regionSort;
    }

    public void regionSort(SortType sortType) {
        if (this.regionSort != sortType) {
            this.regionSort = sortType;
            this.changed();
        }
    }

    public int economyTab() {
        return this.economyTab;
    }

    public void economyTab(int tab) {
        if (this.economyTab != tab) {
            this.economyTab = tab;
            this.changed();
        }
    }

    public int buildRegion() {
        return this.buildRegion;
    }

    public void buildRegion(int regionIndex) {
        if (this.buildRegion != regionIndex) {
            this.buildRegion = regionIndex;
            this.changed();
        }
    }

    public MapMode mapMode() {
        return this.mapMode;
    }

    public void mapMode(MapMode mapMode) {
        if (this.mapMode != mapMode) {
            this.mapMode = mapMode;
            this.changed();
        }
    }

    public int requestedSpeed() {
        return this.requestedSpeed;
    }

    public void requestedSpeed(int speed) {
        if (this.requestedSpeed != speed) {
            this.requestedSpeed = speed;
            this.changed();
        }
    }

    public boolean requestedPaused() {
        return this.requestedPaused;
    }

    public void requestedPaused(boolean paused) {
        if (this.requestedPaused != paused) {
            this.requestedPaused = paused;
            this.changed();
        }
    }

    public int displaySpeed() {
        return this.requestedPaused ? 0 : this.requestedSpeed;
    }

    public int playerCountry() {
        return this.playerCountry;
    }

    public void playerCountry(int countryIndex) {
        if (this.playerCountry != countryIndex) {
            this.playerCountry = countryIndex;
            this.changed();
        }
    }

    public long formationSelectionVersion() {
        return this.formationSelectionVersion;
    }

    private void formationsChanged() {
        this.formationSelectionVersion++;
        this.changed();
    }

    public LongList selectedFormations() {
        return this.selectedFormations;
    }

    public boolean formationSelected(long formationId) {
        return this.selectedFormations.contains(formationId);
    }

    public void selectFormation(long formationId, boolean add) {
        if (!add) {
            this.selectedFormations.clear();
        }
        if (!this.selectedFormations.contains(formationId)) {
            this.selectedFormations.add(formationId);
        } else if (add) {
            this.selectedFormations.remove(formationId);
        }
        this.formationsChanged();
    }

    public void deselectFormation(long formationId) {
        if (this.selectedFormations.remove(formationId)) {
            this.formationsChanged();
        }
    }

    public void clearFormations() {
        if (!this.selectedFormations.isEmpty()) {
            this.selectedFormations.clear();
            this.formationsChanged();
        }
    }
}
