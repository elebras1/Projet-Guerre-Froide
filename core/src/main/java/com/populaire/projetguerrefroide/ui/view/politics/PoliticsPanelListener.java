package com.populaire.projetguerrefroide.ui.view.politics;

public interface PoliticsPanelListener {
    void onClosePoliticsPanelClicked();
    void onLawGroupClicked(int lawGroupIndex);
    void onEnactLawClicked(int lawIndex);
    void onTakeDecisionClicked(int decisionIndex);
}
