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

public class GovPolicySelectionWindow extends UiWindow {
    private final Image bg;
    private final Label category;
    private final UiList<UiWindow> govPolicyList;
    private final Image backButton;
    private final Button cancel;
    private final Label cancel4Label;

    public GovPolicySelectionWindow(UiBuilder ui) {
        super(ui, 200f, 200f);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.bg = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.BG_NEWSELECTION, 64f, 74f, UiAnchor.UPPER_LEFT);
        this.category = ui.label(this, "LAW_CATEGORY", FontsSkin.Styles.Label.JOCKEY_18_BLUE, 306f, 98f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.govPolicyList = ui.list(this, 60f, 150f, 575f, 360f, UiAnchor.UPPER_LEFT, 1f, 0f, 0f, UiWindow::new);
        this.backButton = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.POLITICS_BACKBTN, 54f, 515f, UiAnchor.UPPER_LEFT);
        this.cancel = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POL_BIG_BTN, 122f, 521f, UiAnchor.UPPER_LEFT);
        this.cancel4Label = ui.label(this, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_DARK, 91f, 530f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
    }
}
