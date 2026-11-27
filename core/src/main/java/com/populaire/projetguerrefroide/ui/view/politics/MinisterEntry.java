package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNewgameSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiPoliticsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class MinisterEntry extends UiWindow {
    private final Image replaceMinister;
    private final Image legendColor;
    private final Image legendColorOverlay;
    private final Image photoOverlay;
    private final Label name;
    private final Label personality;
    private final Label ability;
    private final Button infoMinister;

    public MinisterEntry(UiBuilder ui) {
        super(ui, 200f, 80f);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        Skin newGameSkin = ui.skin(Skins.UI_NEWGAME);
        this.replaceMinister = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.EMPTY_POSITION_MINISTER, -9f, 0f, UiAnchor.UPPER_LEFT);
        this.legendColor = ui.image(this, newGameSkin, UiNewgameSkin.Drawables.POLITICS_IDEOLOGY_LIGHT, 71f, 2f, UiAnchor.UPPER_LEFT);
        this.legendColorOverlay = ui.image(this, newGameSkin, UiNewgameSkin.Drawables.POLITICS_IDEOLOGY_LIGHT_OVERLAY, 71f, 2f, UiAnchor.UPPER_LEFT);
        this.photoOverlay = ui.image(this, newGameSkin, UiNewgameSkin.Drawables.TV_OVERLAY, -7f, 2f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 68f, 6f, 218f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.personality = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 89f, 28f, 218f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.ability = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 89f, 42f, 218f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.infoMinister = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POLITICS_INFO_BTN, 295f, -4f, UiAnchor.UPPER_LEFT);
        this.infoMinister.setVisible(false);
        this.replaceMinister.setSize(74f, 74f);
    }

    public void setMinister(Drawable portrait, CharSequence name, CharSequence role, CharSequence ideology, int ideologyColor) {
        this.replaceMinister.setDrawable(portrait);
        this.name.setText(name);
        this.personality.setText(role);
        this.ability.setText(ideology);
        boolean colored = ideologyColor != 0;
        this.legendColor.setVisible(colored);
        this.legendColorOverlay.setVisible(colored);
        if (colored) {
            this.legendColor.getColor().set(ideologyColor);
        }
    }
}
