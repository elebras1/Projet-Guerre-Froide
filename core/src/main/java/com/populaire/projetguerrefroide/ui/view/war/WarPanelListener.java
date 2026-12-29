package com.populaire.projetguerrefroide.ui.view.war;

import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.ui.widget.TooltipListener;

public interface WarPanelListener extends TooltipListener {
    void onOfferPeaceClicked(long warId, WarGoal term);

    void onAnswerPeaceClicked(long offerId, boolean accept);

    void onCloseWarClicked();
}
