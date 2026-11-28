package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class RelationEntry extends UiWindow {
    private final FlagImage countryFlag;
    private final Label name;
    private final Label value;

    public RelationEntry(UiBuilder ui) {
        super(ui, 110f, 17f);
        Skin uiSkin = ui.skin(Skins.UI);
        this.countryFlag = ui.flag(this, uiSkin, UiSkin.Drawables.SMALL_FLAG_MASK, UiSkin.Drawables.SMALL_FLAG_OVERLAY, -2f, 3f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 24f, 4f, 88f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.name.setEllipsis(true);
        this.value = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 123f, 4f, 15f, 16f, Align.topRight, UiAnchor.UPPER_LEFT);
    }

    public void setRelation(TextureRegion flag, CharSequence name, CharSequence value, Label.LabelStyle valueStyle) {
        this.countryFlag.setFlag(flag);
        this.name.setText(name);
        if (this.value.getStyle() != valueStyle) {
            this.value.setStyle(valueStyle);
        }
        this.value.setText(value);
    }
}
