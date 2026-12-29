package com.populaire.projetguerrefroide.ui.view.production;

import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.widget.TooltipListener;

public interface ProductionListener extends TooltipListener {
    void onCloseProductionClicked();

    void onBuildForceClicked(int force);

    void onCloseBuilderClicked();

    void onOrderClicked(long unitTypeId, int quantity);

    void onCancelOrderClicked(ProductionOverview production, int order, int quantity);
}
