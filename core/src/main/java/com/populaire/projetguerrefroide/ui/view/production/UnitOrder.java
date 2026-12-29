package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMainmenuSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNewgameSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class UnitOrder extends UiWindow {
    private static final Color DISABLED = new Color(1f, 1f, 1f, 0.4f);
    private final Button accept;
    private final Label acceptLabel;
    private final Label serialValue;
    private final Label paralellValue;
    private final ProductionText text;
    private ProductionOverview production;
    private int type;
    private int quantity = 1;

    public UnitOrder(UiBuilder ui, boolean ship, ProductionText text, ProductionListener listener) {
        super(ui, 1120f, 768f);
        this.text = text;
        Skin newGameSkin = ui.skin(Skins.UI_NEWGAME);
        this.accept = ui.button(this, ui.skin(Skins.UI_MAINMENU), UiMainmenuSkin.Styles.Button.BUTTON_BUILD_DIVISION_BTN, ship ? 923f : 908f, ship ? 440f : 611f, UiAnchor.UPPER_LEFT);
        this.acceptLabel = ui.ellipsisButtonLabel(this.accept, "PRODUCTION_BUILD", FontsSkin.Styles.Label.JOCKEY_24_GLOW_BLUE);
        ui.onClick(this.accept, () -> this.order(listener));
        ui.tooltip(this.accept, listener, () -> text.labelledDeployment(this.production, this.production.force(this.type)).toString());
        float arrowRight = ship ? 1026f : 863f;
        float arrowLeft = ship ? 926f : 763f;
        float arrowY = ship ? 344f : 611f;
        Button serialPlus = ui.button(this, newGameSkin, UiNewgameSkin.Styles.Button.ARROW_RIGHT_BTN, arrowRight, arrowY, UiAnchor.UPPER_LEFT);
        ui.onClick(serialPlus, () -> this.setQuantity(this.quantity + 1));
        Button serialMinus = ui.button(this, newGameSkin, UiNewgameSkin.Styles.Button.ARROW_LEFT_BTN, arrowLeft, arrowY, UiAnchor.UPPER_LEFT);
        ui.onClick(serialMinus, () -> this.setQuantity(Math.max(1, this.quantity - 1)));
        this.serialValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_YELLOW, arrowLeft + 24f, ship ? 349f : 617f, 80f, 15f, Align.top, UiAnchor.UPPER_LEFT, 0f, 2f);
        this.paralellValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_YELLOW, arrowLeft + 24f, ship ? 409f : 649f, 80f, 15f, Align.top, UiAnchor.UPPER_LEFT, 0f, 2f);
        this.caption(ui, "PRODUCTION_QUANTITY", ship ? 951f : 688f, ship ? 321f : 618f, ship ? 74f : 66f);
        this.caption(ui, "PRODUCTION_TOTAL", ship ? 951f : 688f, ship ? 381f : 650f, ship ? 74f : 66f);
        ui.button(this, newGameSkin, UiNewgameSkin.Styles.Button.ARROW_RIGHT_BTN, arrowRight, ship ? 404f : 643f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, newGameSkin, UiNewgameSkin.Styles.Button.ARROW_LEFT_BTN, arrowLeft, ship ? 404f : 643f, UiAnchor.UPPER_LEFT).setVisible(false);
    }

    void bind(ProductionOverview production, int type) {
        this.production = production;
        this.type = type;
        boolean deployable = production.deploymentProvince(production.force(type)) >= 0;
        this.accept.setDisabled(!deployable);
        this.acceptLabel.setColor(deployable ? Color.WHITE : DISABLED);
        this.setQuantity(this.quantity);
    }

    void reset() {
        this.quantity = 1;
    }

    private void setQuantity(int quantity) {
        this.quantity = quantity;
        this.serialValue.setText(this.text.number(quantity));
        this.paralellValue.setText(this.text.compact(quantity * (double) this.production.cost(this.type)));
    }

    private void order(ProductionListener listener) {
        if (!this.accept.isDisabled()) {
            listener.onOrderClicked(this.production.unitTypeId(this.type), this.quantity);
        }
    }

    private void caption(UiBuilder ui, String key, float x, float y, float width) {
        ui.label(this, key, FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, x, y, width, 14f, Align.top, UiAnchor.UPPER_LEFT, 0f, 2f).setEllipsis(true);
    }
}
