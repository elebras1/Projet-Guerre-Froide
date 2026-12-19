package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class UnitOdds extends UiWindow {
    private final Image powerBg;
    private final Label odds;

    public UnitOdds(UiBuilder ui) {
        super(ui, 322f, 28f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.powerBg = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_BG_28, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.odds = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 8f, 6f, 305f, 16f, Align.top, UiAnchor.UPPER_LEFT);
    }

    public void setOdds(CharSequence text) {
        this.odds.setText(text);
    }
}
