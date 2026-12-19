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
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class SubUnits extends UiWindow {
    private static final float LIST_TOP = 57f;
    private final Image bgLabelPlate;
    private final Label header;
    private final Label extrainfo;
    private final UiList<SubunitEntry> subunitsList;

    public SubUnits(UiBuilder ui) {
        super(ui, 397f, 27f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.bgLabelPlate = ui.image(this, warSkin, UiWarSkin.Drawables.BG_LABEL_PLATE, -4f, 20f, UiAnchor.UPPER_LEFT);
        this.header = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 17f, 33f, 193f, 18f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.extrainfo = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 160f, 34f, 200f, 18f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.subunitsList = ui.list(this, 0f, LIST_TOP, 387f, 44f, UiAnchor.UPPER_LEFT, 3f, 0f, 0f, SubunitEntry::new);
    }

    public void setHeader(CharSequence title, CharSequence info) {
        this.header.setText(title);
        this.extrainfo.setText(info);
    }

    public UiList<SubunitEntry> units() {
        return this.subunitsList;
    }

    public void setListHeight(float height) {
        this.subunitsList.setHeight(height);
        this.setHeight(LIST_TOP + height);
        this.layout();
    }
}
