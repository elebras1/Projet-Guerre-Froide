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
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.LocaleUtils;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.production.AirBuilder;
import com.populaire.projetguerrefroide.ui.view.production.DivisionDesigner;
import com.populaire.projetguerrefroide.ui.view.production.ProductionDrawables;
import com.populaire.projetguerrefroide.ui.view.production.ProductionListener;
import com.populaire.projetguerrefroide.ui.view.production.ProductionPanel;
import com.populaire.projetguerrefroide.ui.view.production.ProductionText;
import com.populaire.projetguerrefroide.ui.view.production.ShipBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ProductionPresenter extends RequestingPresenter implements ProductionListener {
    private static final int NO_BUILDER = -1;
    private static final float WINDOW_X = -555f;
    private static final float WINDOW_Y = -340f;
    private final UiContext uiContext;
    private final TextFormat textFormat;
    private final GameFlowHandler gameFlowHandler;
    private final DateText dateText;
    private UiWindow layer;
    private ProductionPanel productionPanel;
    private DivisionDesigner divisionDesigner;
    private AirBuilder airBuilder;
    private ShipBuilder shipBuilder;
    private RequestWatch<ProductionOverview> productionWatch;

    public ProductionPresenter(GameSession session, UiContext uiContext, GameFlowHandler gameFlowHandler, TextFormat textFormat) {
        super(session);
        this.uiContext = uiContext;
        this.textFormat = textFormat;
        this.gameFlowHandler = gameFlowHandler;
        this.dateText = new DateText(uiContext.getLocalisation().get("DATE_FORMAT").replace("MMMM", "MMM"), LocaleUtils.getLocale(uiContext.getSettings().getLanguage()));
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        this.layer = new UiWindow(ui);
        this.layer.setSize(stage.getWidth(), stage.getHeight());
        ProductionDrawables drawables = new ProductionDrawables(ui, this.session.uiCatalog().catalog());
        ProductionText text = new ProductionText(ui, this.session.uiCatalog(), this.textFormat);
        this.productionPanel = this.window(ui, new ProductionPanel(ui, drawables, text, this.dateText, this));
        this.divisionDesigner = this.window(ui, new DivisionDesigner(ui, drawables, text, this));
        this.airBuilder = this.window(ui, new AirBuilder(ui, drawables, text, this));
        this.shipBuilder = this.window(ui, new ShipBuilder(ui, drawables, text, this));
        stage.addActor(this.layer);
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
        this.layer.toFront();
        this.productionWatch.invalidate();
    }

    public void close() {
        this.session.uiState().productionPanelOpen(false);
        this.session.uiState().buildForce(NO_BUILDER);
        this.productionPanel.setVisible(false);
        this.divisionDesigner.setVisible(false);
        this.airBuilder.setVisible(false);
        this.shipBuilder.setVisible(false);
        this.gameFlowHandler.hideTooltip();
    }

    private <T extends UiWindow> T window(UiBuilder ui, T window) {
        window.setVisible(false);
        window.setTouchable(Touchable.childrenOnly);
        return ui.add(this.layer, window, WINDOW_X, WINDOW_Y, UiAnchor.CENTER);
    }

    private void applyProduction(ProductionOverview production) {
        if (!production.found()) {
            return;
        }
        int force = this.session.uiState().buildForce();
        this.productionPanel.setVisible(force == NO_BUILDER);
        this.divisionDesigner.setVisible(force == ProductionOverview.LAND);
        this.airBuilder.setVisible(force == ProductionOverview.AIR);
        this.shipBuilder.setVisible(force == ProductionOverview.SEA);
        switch (force) {
            case ProductionOverview.LAND -> this.divisionDesigner.setData(production);
            case ProductionOverview.AIR -> this.airBuilder.setData(production);
            case ProductionOverview.SEA -> this.shipBuilder.setData(production);
            default -> this.productionPanel.setData(production, this.session.header().startEpochDay() + production.tick());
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
        this.gameFlowHandler.hideTooltip();
    }

    @Override
    public void onCloseBuilderClicked() {
        this.onBuildForceClicked(NO_BUILDER);
    }

    @Override
    public void onOrderClicked(long unitTypeId, int quantity) {
        for (int unit = 0; unit < quantity; unit++) {
            this.session.channel().send(new OrderUnitCommand(unitTypeId));
        }
        this.onCloseBuilderClicked();
    }

    @Override
    public void onCancelOrderClicked(ProductionOverview production, int order, int quantity) {
        int left = quantity;
        for (int index = production.orderIdCount() - 1; index >= 0 && left > 0; index--) {
            if (production.orderGroup(index) == order) {
                this.session.channel().send(new CancelUnitOrderCommand(production.orderId(index)));
                left--;
            }
        }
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
