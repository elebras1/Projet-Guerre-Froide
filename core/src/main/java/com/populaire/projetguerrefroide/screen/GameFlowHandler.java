package com.populaire.projetguerrefroide.screen;

public interface GameFlowHandler {
    void pause();
    void resume();
    void setInputEnabled(boolean enabled);
    void toggleEconomyPanel();
    void toggleProductionPanel();
    void toggleCountryRankingPanel();
    void togglePoliticsPanel();
    void toggleDiplomacyPanel();
    void openWarPanel(long warId);
    void stopTime();
    void showTooltip(String content);
    void hideTooltip();
    void moveCameraTo(int x, int y);
    void zoomIn();
    void zoomOut();
    void openInGameMenu();
    void toggleOutliner();
    boolean isPaused();
}
