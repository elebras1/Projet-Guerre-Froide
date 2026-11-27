package com.populaire.projetguerrefroide.ui.view.topbar;

public interface TopBarListener {
    int onSpeedUp();

    int onSpeedDown();

    int onTogglePause();

    void onEconomyClicked();
    void onPoliticsClicked();

    void onStatisticsClicked();

    void onMenuClicked();
}
