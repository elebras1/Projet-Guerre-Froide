package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.protocol.command.CancelUnitOrderCommand;
import com.populaire.projetguerrefroide.protocol.command.OrderUnitCommand;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.screen.GameFlowHandler;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.UiState;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.production.ProductionListener;
import com.populaire.projetguerrefroide.ui.view.production.ProductionPanel;
import com.populaire.projetguerrefroide.ui.view.production.UnitBuild;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ProductionPresenter extends RequestingPresenter implements ProductionListener {
    private final UiContext uiContext;
    private final TextFormat textFormat;
    private final GameFlowHandler gameFlowHandler;
    private ProductionPanel productionPanel;
    private UnitBuild unitBuild;
    private RequestWatch<ProductionOverview> productionWatch;

    public ProductionPresenter(GameSession session, UiContext uiContext, GameFlowHandler gameFlowHandler, TextFormat textFormat) {
        super(session);
        this.uiContext = uiContext;
        this.textFormat = textFormat;
        this.gameFlowHandler = gameFlowHandler;
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        UiWindow layer = new UiWindow(ui);
        layer.setSize(stage.getWidth(), stage.getHeight());
        this.productionPanel = ui.add(layer, new ProductionPanel(ui, this.session.uiCatalog(), this.textFormat, this), -327f, -260f, UiAnchor.CENTER);
        this.productionPanel.setVisible(false);
        this.unitBuild = ui.add(layer, new UnitBuild(ui, this.session.uiCatalog(), this.textFormat, this), -373f, -270f, UiAnchor.CENTER);
        this.unitBuild.setVisible(false);
        stage.addActor(layer);
        UiState uiState = this.session.uiState();
        this.productionWatch = this.watch(RequestKind.PRODUCTION_OVERVIEW, new ProductionOverview(), new ProductionOverview(),
            uiState::productionPanelOpen, params -> { }, RequestWatch.Staleness.EVERY_REVISION, this::applyProduction);
    }

    public void toggle() {
        if (this.session.uiState().productionPanelOpen()) {
            this.close();
            return;
        }
        this.session.uiState().productionPanelOpen(true);
        this.productionWatch.invalidate();
    }

    public void close() {
        this.session.uiState().productionPanelOpen(false);
        this.session.uiState().buildForce(-1);
        this.productionPanel.setVisible(false);
        this.unitBuild.setVisible(false);
        this.gameFlowHandler.hideTooltip();
    }

    private void applyProduction(ProductionOverview production) {
        if (!production.found()) {
            return;
        }
        this.productionPanel.setData(production);
        this.productionPanel.setTouchable(Touchable.childrenOnly);
        this.productionPanel.setVisible(true);
        int force = this.session.uiState().buildForce();
        this.unitBuild.setVisible(force >= 0);
        if (force >= 0) {
            this.unitBuild.setData(production, force);
        }
    }

    @Override
    public void onCloseProductionClicked() {
        this.close();
    }

    @Override
    public void onBuildForceClicked(int force) {
        this.session.uiState().buildForce(force);
        this.productionWatch.invalidate();
    }

    @Override
    public void onCloseUnitBuildClicked() {
        this.session.uiState().buildForce(-1);
        this.unitBuild.setVisible(false);
        this.gameFlowHandler.hideTooltip();
    }

    @Override
    public void onUnitTypeClicked(long unitTypeId) {
        this.session.channel().send(new OrderUnitCommand(unitTypeId));
        this.onCloseUnitBuildClicked();
    }

    @Override
    public void onCancelOrderClicked(long orderId) {
        this.session.channel().send(new CancelUnitOrderCommand(orderId));
    }

    @Override
    public void showTooltip(String content) {
        this.gameFlowHandler.showTooltip(content);
    }

    @Override
    public void hideTooltip() {
        this.gameFlowHandler.hideTooltip();
    }

    @Override
    public void dispose() {
    }
}
