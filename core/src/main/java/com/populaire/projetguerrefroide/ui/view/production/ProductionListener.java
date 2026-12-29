package com.populaire.projetguerrefroide.ui.view.production;

import com.populaire.projetguerrefroide.ui.widget.TooltipListener;

public interface ProductionListener extends TooltipListener {
    void onCloseProductionClicked();

    void onBuildForceClicked(int force);

    void onCloseUnitBuildClicked();

    void onUnitTypeClicked(long unitTypeId);

    void onCancelOrderClicked(long orderId);
}
