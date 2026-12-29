package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class WeaponStatEntry extends UiWindow {
    private final Image statIcon;
    private final Label stat;
    private final ProductionDrawables drawables;
    private final ProductionText text;
    private int goodIndex;

    public WeaponStatEntry(UiBuilder ui, ProductionDrawables drawables, ProductionText text, ProductionListener listener) {
        super(ui, 110f, 28f);
        this.drawables = drawables;
        this.text = text;
        this.statIcon = ui.image(this, ui.skin(Skins.UI), UiSkin.Drawables.GOOD_NONE_SMALL, 2f, 1f, UiAnchor.UPPER_LEFT);
        this.stat = ui.label(this, "", FontsSkin.Styles.Label.ARIAL14, 4f, 7f, 84f, 16f, Align.topRight, UiAnchor.UPPER_LEFT);
        ui.tooltip(this, listener, () -> text.goodName(this.goodIndex));
    }

    void bind(ProductionOverview production, int type, int position) {
        this.goodIndex = production.upkeepGood(type, position);
        this.statIcon.setDrawable(this.drawables.good(this.goodIndex));
        this.stat.setText(this.text.fixed(production.upkeepGoodAmount(type, position), 2));
    }
}
