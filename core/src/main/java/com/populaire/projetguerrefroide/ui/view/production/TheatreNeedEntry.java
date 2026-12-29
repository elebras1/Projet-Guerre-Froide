package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class TheatreNeedEntry extends UiWindow {
    private final Label name;
    private final Label needs;
    private final Label cost;
    private final Image good;
    private final ProductionDrawables drawables;
    private final ProductionText text;

    public TheatreNeedEntry(UiBuilder ui, ProductionDrawables drawables, ProductionText text) {
        super(ui, 353f, 56f);
        this.drawables = drawables;
        this.text = text;
        ui.image(this, ui.skin(Skins.UI_PRODUCTION), UiProductionSkin.Drawables.THEATRE_PLATE, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 4f, 11f, 160f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.name.setEllipsis(true);
        this.good = ui.image(this, ui.skin(Skins.UI), UiSkin.Drawables.GOOD_NONE_SMALL, 186f, 15f, UiAnchor.UPPER_LEFT);
        this.needs = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 222f, 22f, 50f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.cost = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_YELLOW, 272f, 22f, 70f, 16f, Align.topRight, UiAnchor.UPPER_LEFT);
    }

    void bind(ProductionOverview production, int type, int position) {
        int goodIndex = production.good(type, position);
        this.name.setText(this.text.goodName(goodIndex));
        this.good.setDrawable(this.drawables.good(goodIndex));
        this.needs.setText(this.text.compact(production.goodAmount(type, position)));
        this.cost.setText(this.text.compact(production.goodCost(type, position)));
    }
}
