package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class BrigadeEntry extends UiWindow {
    private final Image counterType;
    private final Label name;
    private final Label combatwidth;
    private final Label brigadeprice;
    private final ProductionDrawables drawables;
    private final ProductionText text;

    public BrigadeEntry(UiBuilder ui, ProductionDrawables drawables, ProductionText text) {
        super(ui, 600f, 31f);
        this.drawables = drawables;
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.DIVISION_SELECTED_BRIGADE_BG, 7f, -3f, UiAnchor.UPPER_LEFT);
        this.counterType = ui.image(this, ui.skin(Skins.UI), UiSkin.Drawables.GOOD_NONE_SMALL, 18f, 1f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 59f, 5f, 220f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.name.setEllipsis(true);
        this.combatwidth = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 448f, 5f, 50f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.brigadeprice = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 506f, 5f, 50f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.DIVISION_SELECTED_BRIGADE_CLOSE_BTN, 572f, 2f, UiAnchor.UPPER_LEFT).setVisible(false);
    }

    void bind(ProductionOverview production, int type, int position) {
        int goodIndex = production.upkeepGood(type, position);
        this.counterType.setDrawable(this.drawables.good(goodIndex));
        this.name.setText(this.text.goodName(goodIndex));
        this.combatwidth.setText(this.text.fixed(production.upkeepGoodAmount(type, position), 2));
        this.brigadeprice.setText(this.text.fixed(production.upkeepGoodCost(type, position), 1));
    }
}
