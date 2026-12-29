package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ProductionPanel extends UiWindow {
    private static final int LEFT_WIDTH = 677;
    private static final int QUEUE_BOTTOM = 498;
    private static final int FRAME_BOTTOM = 712;
    private static final int FRAME_HEIGHT = 28;
    private final UiList<ProductionQueueEntry> buildQueue;

    public ProductionPanel(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, ProductionListener listener) {
        super(ui, 655f, 521f);
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        Skin uiSkin = ui.skin(Skins.UI);
        ui.regionImage(this, productionSkin, UiProductionSkin.Drawables.PROD_BG, 0, 0, LEFT_WIDTH, QUEUE_BOTTOM, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.regionImage(this, productionSkin, UiProductionSkin.Drawables.PROD_BG, 0, FRAME_BOTTOM, LEFT_WIDTH, FRAME_HEIGHT, -22f, QUEUE_BOTTOM - 5f, UiAnchor.UPPER_LEFT);
        ui.regionImage(this, productionSkin, UiProductionSkin.Drawables.PROD_BG, 164, 168, 71, 36, 58f, 163f, UiAnchor.UPPER_LEFT);
        ui.label(this, "PRODUCTION", FontsSkin.Styles.Label.JOCKEY_30_GLOW_GREEN, 45f, 30f, -1f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        Button closeButton = ui.button(this, uiSkin, UiSkin.Styles.Button.CLOSE_BTN, 622f, 29f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, closeButton, Input.Keys.ESCAPE);
        ui.onClick(closeButton, listener::onCloseProductionClicked);
        Button buildDivision = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_LAND_BTN, 54f, 75f, UiAnchor.UPPER_LEFT);
        ui.onClick(buildDivision, () -> listener.onBuildForceClicked(ProductionOverview.LAND));
        Button buildAir = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_AIR_BTN, 255f, 75f, UiAnchor.UPPER_LEFT);
        ui.onClick(buildAir, () -> listener.onBuildForceClicked(ProductionOverview.AIR));
        Button buildShip = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_NAVAL_BTN, 456f, 75f, UiAnchor.UPPER_LEFT);
        ui.onClick(buildShip, () -> listener.onBuildForceClicked(ProductionOverview.SEA));
        ui.label(this, "BUILD_DIVISION", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 123f, 114f, 100f, 20f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        ui.label(this, "BUILD_AIR", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 324f, 114f, 100f, 20f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        ui.label(this, "BUILD_SHIP", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 528f, 114f, 100f, 20f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        ui.label(this, "PRODUCTION", FontsSkin.Styles.Label.JOCKEY_24, 200f, 165f, 300f, 30f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.buildQueue = ui.list(this, 53f, 202f, 571f, 296f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, rowUi -> new ProductionQueueEntry(rowUi, uiCatalog, textFormat, listener));
    }

    public void setData(ProductionOverview production) {
        this.buildQueue.setRowCount(production.orderCount());
        for (int order = 0; order < production.orderCount(); order++) {
            this.buildQueue.row(order).bind(production, order);
        }
    }
}
