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

public class NavalTheatreSelectEntry extends UiWindow {
    private final Label name;
    private final Label port;
    private final Label cost;
    private final Image portSelected;
    private final ProductionDrawables drawables;
    private final ProductionText text;

    public NavalTheatreSelectEntry(UiBuilder ui, ProductionDrawables drawables, ProductionText text) {
        super(ui, 215f, 46f);
        this.drawables = drawables;
        this.text = text;
        ui.image(this, ui.skin(Skins.UI_PRODUCTION), UiProductionSkin.Drawables.NAVAL_THEATER_PLATE_BTN, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 2f, 8f, 154f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.name.setEllipsis(true);
        this.port = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 4f, 26f, 60f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.cost = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_YELLOW, 64f, 26f, 90f, 16f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.portSelected = ui.image(this, ui.skin(Skins.UI), UiSkin.Drawables.GOOD_NONE_SMALL, 170f, 10f, UiAnchor.UPPER_LEFT);
    }

    void bind(ProductionOverview production, int type, int position) {
        int goodIndex = production.good(type, position);
        this.name.setText(this.text.goodName(goodIndex));
        this.portSelected.setDrawable(this.drawables.good(goodIndex));
        this.port.setText(this.text.compact(production.goodAmount(type, position)));
        this.cost.setText(this.text.compact(production.goodCost(type, position)));
    }
}
