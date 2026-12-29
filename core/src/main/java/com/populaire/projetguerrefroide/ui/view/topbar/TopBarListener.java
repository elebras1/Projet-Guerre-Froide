package com.populaire.projetguerrefroide.ui.view.topbar;

import com.populaire.projetguerrefroide.ui.widget.TooltipListener;

public interface TopBarListener extends TooltipListener {
    int onSpeedUp();

    int onSpeedDown();

    int onTogglePause();

    void onEconomyClicked();
    void onPoliticsClicked();
    void onDiplomacyClicked();
    void onProductionClicked();
    void onWarClicked(long warId);

    void onStatisticsClicked();

    void onMenuClicked();

    void onOutlinerClicked();
}
