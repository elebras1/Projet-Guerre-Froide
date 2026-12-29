package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ProductionQueueEntry extends UiWindow {
    private final UiWindow landPlate;
    private final UiWindow navalPlate;
    private final UiWindow airPlate;
    private final Image progress;
    private final TextureRegion progressRegion;
    private final float progressWidth;
    private final Label unitName;
    private final Label cost;
    private final Label daysLeft;
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final CharArray text = new CharArray(32);
    private ProductionOverview production;
    private int order;
    private long orderId;
    private String name;

    public ProductionQueueEntry(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, ProductionListener listener) {
        super(ui, 571f, 39f);
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        this.landPlate = this.plate(ui, productionSkin, UiProductionSkin.Drawables.PROD_PLATE_LAND);
        this.navalPlate = this.plate(ui, productionSkin, UiProductionSkin.Drawables.PROD_PLATE_NAVAL);
        this.airPlate = this.plate(ui, productionSkin, UiProductionSkin.Drawables.PROD_PLATE_AIR);
        this.unitName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 54f, 11f, 220f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.progressRegion = new TextureRegion(productionSkin.getRegion(UiProductionSkin.Drawables.PROD_PROGRESS));
        this.progressWidth = this.progressRegion.getRegionWidth();
        this.progress = new Image(new TextureRegionDrawable(this.progressRegion));
        ui.add(this, this.progress, 287f, 8f, UiAnchor.UPPER_LEFT);
        this.cost = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 350f, 18f, 80f, 16f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.daysLeft = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 466f, 18f, 70f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        Button cancel = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_CANCEL_BTN, 539f, 8f, UiAnchor.UPPER_LEFT);
        ui.onClick(cancel, () -> listener.onCancelOrderClicked(this.orderId));
        ui.tooltip(this, listener, this::describe);
    }

    void bind(ProductionOverview production, int order) {
        this.production = production;
        this.order = order;
        this.orderId = production.orderId(order);
        int force = production.orderForce(order);
        this.landPlate.setVisible(force == ProductionOverview.LAND);
        this.navalPlate.setVisible(force == ProductionOverview.SEA);
        this.airPlate.setVisible(force == ProductionOverview.AIR);
        if (!production.orderName(order).equals(this.name)) {
            this.name = production.orderName(order);
            this.unitName.setText(this.ui.localise(this.name));
        }
        float share = Math.clamp(production.orderProgress(order), 0f, 1f);
        int width = Math.round(this.progressWidth * share);
        this.progress.setVisible(width > 0);
        this.progress.setWidth(width);
        this.text.clear();
        this.cost.setText(this.textFormat.compact(this.text, Math.round(production.orderCost(order))));
        this.text.clear();
        int days = production.orderDaysLeft(order);
        if (days > 0) {
            this.text.append(days).append(' ').append(this.ui.localise("ECO_DAYS"));
        } else {
            this.text.append(this.ui.localise("PRODUCTION_SHORTAGE"));
        }
        this.daysLeft.setText(this.text);
    }

    private UiWindow plate(UiBuilder ui, Skin skin, String plate) {
        UiWindow window = ui.add(this, new UiWindow(ui, 571f, 39f), 0f, 0f, UiAnchor.UPPER_LEFT);
        ui.image(window, skin, plate, 0f, 0f, UiAnchor.UPPER_LEFT);
        ui.regionImage(window, skin, plate, 150, 0, 60, 39, 213f, 0f, UiAnchor.UPPER_LEFT);
        ui.regionImage(window, skin, plate, 212, 0, 12, 39, 273f, 0f, UiAnchor.UPPER_LEFT);
        ui.regionImage(window, skin, plate, 376, 13, 8, 22, 286f, 13f, UiAnchor.UPPER_LEFT);
        ui.regionImage(window, skin, plate, 385, 13, 45, 22, 294f, 13f, UiAnchor.UPPER_LEFT);
        ui.regionImage(window, skin, plate, 385, 13, 45, 22, 339f, 13f, UiAnchor.UPPER_LEFT);
        return window;
    }

    private String describe() {
        CharArray out = new CharArray(192);
        out.append(this.ui.localise(this.name)).append('\n').append(this.ui.localise("PRODUCTION_GOODS_DELIVERED"));
        for (int position = 0; position < this.production.orderGoodCount(this.order); position++) {
            out.append('\n').append(this.uiCatalog.goodName(this.production.orderGood(this.order, position))).append(" : ");
            this.textFormat.appendFixed(out, this.production.orderGoodDelivered(this.order, position), 0).append(" / ");
            this.textFormat.appendFixed(out, this.production.orderGoodOrdered(this.order, position), 0);
        }
        return out.toString();
    }
}
