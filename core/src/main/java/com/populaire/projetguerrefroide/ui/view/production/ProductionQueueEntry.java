package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ProductionQueueEntry extends UiWindow {
    private static final int GOOD_SLOTS = 5;
    private final Image productionQueueNaval;
    private final Image productionQueueDivision;
    private final Image productionQueueAir;
    private final Image counterType;
    private final Image prodqueueProgress;
    private final Image prodqueueProgressRed;
    private final Image[] goods = new Image[GOOD_SLOTS];
    private final Label unitName;
    private final Label serialTxt;
    private final Label icCost;
    private final Label etaDate;
    private final ProductionDrawables drawables;
    private final ProductionText text;
    private final DateText dateText;
    private final CharArray date = new CharArray(32);
    private ProductionOverview production;
    private int order;

    public ProductionQueueEntry(UiBuilder ui, ProductionDrawables drawables, ProductionText text, DateText dateText, ProductionListener listener) {
        super(ui, 571f, 39f);
        this.drawables = drawables;
        this.text = text;
        this.dateText = dateText;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.productionQueueNaval = ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_PLATE_NAVAL, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.productionQueueDivision = ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_PLATE_LAND, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.productionQueueAir = ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_PLATE_AIR, 0f, 0f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_PLATE_BUILDINGS, 0f, 0f, UiAnchor.UPPER_LEFT).setVisible(false);
        this.counterType = ui.image(this, warSkin, UiWarSkin.Drawables.TEMP_UNIT_ICON, -3f, -6f, UiAnchor.UPPER_LEFT);
        this.unitName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 54f, 11f, 164f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.unitName.setEllipsis(true);
        Button serialRemove = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_TRIANGLE_LEFT_BTN, 224f, 8f, UiAnchor.UPPER_LEFT);
        ui.onClick(serialRemove, () -> listener.onCancelOrderClicked(this.production, this.order, 1));
        this.serialTxt = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 230f, 14f, 41f, 16f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        Button serialAdd = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_TRIANGLE_RIGHT_BTN, 268f, 8f, UiAnchor.UPPER_LEFT);
        ui.onClick(serialAdd, () -> listener.onOrderClicked(this.production.orderTypeId(this.order), 1));
        this.prodqueueProgress = ui.image(this, productionSkin, UiProductionSkin.Drawables.PROGRESS_BAR_PRODUCTION_GREEN, 287f, 8f, UiAnchor.UPPER_LEFT);
        this.prodqueueProgressRed = ui.image(this, productionSkin, UiProductionSkin.Drawables.PROGRESS_BAR_PRODUCTION_RED, 287f, 8f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROGRESS_BAR_PRODUCTION_ORANGE, 287f, 8f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BTN_PRIORITY_3_BTN, 284f, 13f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BTN_PRIORITY_2_BTN, 302f, 13f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BTN_PRIORITY_BTN, 320f, 13f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_BTN_PRIORITY_1_BTN, 338f, 13f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.BTN_PLUS_BTN, 356f, 13f, UiAnchor.UPPER_LEFT).setVisible(false);
        for (int slot = 0; slot < GOOD_SLOTS; slot++) {
            this.goods[slot] = new Image();
            this.goods[slot].setSize(18f, 14f);
            ui.add(this, this.goods[slot], 287f + 18f * slot, 15f, UiAnchor.UPPER_LEFT);
        }
        this.icCost = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 350f, 18f, 76f, 16f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.etaDate = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 438f, 18f, 99f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        Button cancel = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_CANCEL_BTN, 539f, 8f, UiAnchor.UPPER_LEFT);
        ui.onClick(cancel, () -> listener.onCancelOrderClicked(this.production, this.order, this.production.orderUnits(this.order)));
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.BUTTON_RESET_BTN, 424f, 1f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.tooltip(this, listener, () -> text.order(this.production, this.order));
    }

    void bind(ProductionOverview production, int order, long epochDay) {
        this.production = production;
        this.order = order;
        int force = production.orderForce(order);
        this.productionQueueDivision.setVisible(force == ProductionOverview.LAND);
        this.productionQueueNaval.setVisible(force == ProductionOverview.SEA);
        this.productionQueueAir.setVisible(force == ProductionOverview.AIR);
        this.counterType.setDrawable(this.drawables.counter(production.orderName(order)));
        this.unitName.setText(this.ui.localise(production.orderName(order)));
        this.serialTxt.setText(this.text.number(production.orderUnits(order)));
        int daysLeft = production.orderDaysLeft(order);
        Image progress = daysLeft > 0 ? this.prodqueueProgress : this.prodqueueProgressRed;
        this.prodqueueProgress.setVisible(progress == this.prodqueueProgress);
        this.prodqueueProgressRed.setVisible(progress == this.prodqueueProgressRed);
        progress.setScaleX(Math.clamp(production.orderProgress(order), 0f, 1f));
        for (int slot = 0; slot < GOOD_SLOTS; slot++) {
            boolean used = slot < production.orderGoodCount(order);
            this.goods[slot].setVisible(used);
            if (used) {
                this.goods[slot].setDrawable(this.drawables.good(production.orderGood(order, slot)));
            }
        }
        this.icCost.setText(this.text.compact(production.orderCost(order)));
        this.etaDate.setText(daysLeft > 0 ? this.dateText.format(this.date, epochDay + daysLeft) : this.ui.localise("PRODUCTION_SHORTAGE"));
    }
}
