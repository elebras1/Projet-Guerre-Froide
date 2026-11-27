package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiPoliticsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class MinisterSelectWin extends UiWindow {
    private final Image bgSelectnewminister;
    private final Label ministerPosition;
    private final UiList<UiWindow> ministerListSelectNew;
    private final Image backButton;
    private final Button cancel;
    private final Label cancelLabel;

    public MinisterSelectWin(UiBuilder ui) {
        super(ui, 200f, 200f);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.bgSelectnewminister = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.BG_NEWSELECTION, 70f, 74f, UiAnchor.UPPER_LEFT);
        this.ministerPosition = ui.label(this, "MINISTER_POSITION", FontsSkin.Styles.Label.JOCKEY_18, 300f, 104f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.ministerListSelectNew = ui.list(this, 73f, 152f, 568f, 360f, UiAnchor.UPPER_LEFT, -2f, 0f, 0f, UiWindow::new);
        this.backButton = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.POLITICS_BACKBTN, 54f, 515f, UiAnchor.UPPER_LEFT);
        this.cancel = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POL_BIG_BTN, 122f, 521f, UiAnchor.UPPER_LEFT);
        this.cancelLabel = ui.label(this, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_DARK, 91f, 530f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
    }
}
