package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ProductionPanel extends UiWindow {
    private final UiList<ProductionQueueEntry> buildQueue;
    private final UiList<AiNeedEntry> aiNeedQueue;
    private final UiList<DeploymentItem> deploymentPoolListbox;
    private final UiList<ConvoyEntry> convoyQueue;
    private final DeployUnitsCategories deployUnitsCategories;
    private final ProductionInfoPart productionInfoPart;
    private final Label transportsValue;
    private final ProductionText text;
    private ProductionOverview production;

    public ProductionPanel(UiBuilder ui, ProductionDrawables drawables, ProductionText text, DateText dateText, ProductionListener listener) {
        super(ui, 1120f, 768f);
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        Skin uiSkin = ui.skin(Skins.UI);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_SHADOW, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_BG, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.label(this, "PRODUCTION", FontsSkin.Styles.Label.JOCKEY_30_GLOW_GREEN, 45f, 30f, -1f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        Button closeButton = ui.button(this, uiSkin, UiSkin.Styles.Button.CLOSE_BTN, 1035f, 29f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, closeButton, Input.Keys.ESCAPE);
        ui.onClick(closeButton, listener::onCloseProductionClicked);
        Button buildDivisionButton = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_LAND_BTN, 54f, 75f, UiAnchor.UPPER_LEFT);
        ui.onClick(buildDivisionButton, () -> listener.onBuildForceClicked(ProductionOverview.LAND));
        ui.label(this, "BUILD_DIVISION", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 123f, 114f, 100f, 20f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        Button buildAirButton = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_AIR_BTN, 255f, 75f, UiAnchor.UPPER_LEFT);
        ui.onClick(buildAirButton, () -> listener.onBuildForceClicked(ProductionOverview.AIR));
        ui.label(this, "BUILD_AIR", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 324f, 114f, 100f, 20f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        Button buildShipButton = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_NAVAL_BTN, 456f, 75f, UiAnchor.UPPER_LEFT);
        ui.onClick(buildShipButton, () -> listener.onBuildForceClicked(ProductionOverview.SEA));
        ui.label(this, "BUILD_SHIP", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 528f, 114f, 100f, 20f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BTN_AA_BTN, 65f, 170f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BTN_RADAR_BTN, 95f, 170f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.label(this, "PRODUCTION_ORDERS", FontsSkin.Styles.Label.JOCKEY_24, 200f, 165f, 300f, 30f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.buildQueue = ui.list(this, 53f, 202f, 571f, 296f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, rowUi -> new ProductionQueueEntry(rowUi, drawables, text, dateText, listener));
        ui.label(this, "PRODUCTION_DEPLOYMENT", FontsSkin.Styles.Label.JOCKEY_24, 207f, 510f, 300f, 30f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.aiNeedQueue = ui.list(this, 48f, 556f, 576f, 158f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new AiNeedEntry(rowUi, text, listener));
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_THICK_TGL, 1014f, 381f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 845f, 384f, 200f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BUTTON_BIG_BTN, 676f, 334f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BTN_DEPLOY_BTN, 679f, 382f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BTN_DELETE_BTN, 709f, 382f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.label(this, "PRODUCTION_IN_SERVICE", FontsSkin.Styles.Label.JOCKEY_24, 710f, 78f, 300f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.deployUnitsCategories = ui.add(this, new DeployUnitsCategories(ui, this::showServices), 736f, 107f, UiAnchor.UPPER_LEFT);
        this.deploymentPoolListbox = ui.list(this, 670f, 128f, 355f, 203f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new DeploymentItem(rowUi, drawables, text, listener));
        ui.label(this, "PRODUCTION_LOGISTICS", FontsSkin.Styles.Label.JOCKEY_24, 672f, 570f, 262f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.convoyQueue = ui.list(this, 674f, 601f, 351f, 100f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, rowUi -> new ConvoyEntry(rowUi, text, listener));
        this.transportsValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 913f, 576f, 118f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 0f);
        ui.hoverArea(this, 939f, 572f, 107f, 22f, UiAnchor.UPPER_LEFT,
            () -> listener.showTooltip(text.labelled("PRODUCTION_SUPPLIED", text.percent(this.production.supplySatisfaction()))), listener::hideTooltip);
        this.productionInfoPart = ui.add(this, new ProductionInfoPart(ui, text, listener), 649f, 141f, UiAnchor.UPPER_LEFT);
    }

    public void setData(ProductionOverview production, long epochDay) {
        this.production = production;
        this.buildQueue.setRowCount(production.orderCount());
        for (int order = 0; order < production.orderCount(); order++) {
            this.buildQueue.row(order).bind(production, order, epochDay);
        }
        this.aiNeedQueue.setRowCount(ProductionOverview.FORCE_COUNT);
        this.convoyQueue.setRowCount(ProductionOverview.FORCE_COUNT);
        for (int force = 0; force < ProductionOverview.FORCE_COUNT; force++) {
            this.aiNeedQueue.row(force).bind(production, force);
            this.convoyQueue.row(force).bind(production, force);
        }
        this.transportsValue.setText(this.text.percent(production.supplySatisfaction()));
        this.productionInfoPart.bind(production);
        this.showServices();
    }

    private void showServices() {
        int row = 0;
        for (int service = 0; service < this.production.serviceCount(); service++) {
            if (this.deployUnitsCategories.accepts(this.production.serviceForce(service))) {
                row++;
            }
        }
        this.deploymentPoolListbox.setRowCount(row);
        row = 0;
        for (int service = 0; service < this.production.serviceCount(); service++) {
            if (this.deployUnitsCategories.accepts(this.production.serviceForce(service))) {
                this.deploymentPoolListbox.row(row).bind(this.production, service);
                row++;
            }
        }
    }
}
