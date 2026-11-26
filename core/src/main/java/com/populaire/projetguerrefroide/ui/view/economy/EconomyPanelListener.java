package com.populaire.projetguerrefroide.ui.view.economy;

import com.populaire.projetguerrefroide.protocol.request.SortType;

public interface EconomyPanelListener {
    void onCloseEconomyPanelClicked();
    void onSortRegions(SortType sortType);
    void onEconomyTabSelected(int tab);
    void onBuildingClicked(long buildingId);
    void onExpandBuildingClicked(long buildingId);
    void onSuspendBuildingClicked(long buildingId);
    void onResumeBuildingClicked(long buildingId);
    void onDemolishBuildingClicked(long buildingId);
    void onEmptySlotClicked(int regionIndex);
    void onBuildBuildingClicked(int regionIndex, int buildingTypeIndex);
    void onCloseBuildClicked();
    void updateHoverTooltip(String content);
    void hideUiTooltip();
}
