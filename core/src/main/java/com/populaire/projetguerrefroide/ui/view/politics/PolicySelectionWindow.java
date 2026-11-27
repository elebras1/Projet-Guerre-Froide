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

public class PolicySelectionWindow extends UiWindow {
    private final Image bg;
    private final Label category;
    private final UiList<UiWindow> policyList;
    private final Button cancel;
    private final Label cancel5Label;

    public PolicySelectionWindow(UiBuilder ui) {
        super(ui, 200f, 200f);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.bg = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.BG_SELECTNEWMINISTER, 65f, 74f, UiAnchor.UPPER_LEFT);
        this.category = ui.label(this, "country name!", FontsSkin.Styles.Label.ARIAL12_BOLD, 296f, 88f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.policyList = ui.list(this, 167f, 120f, 430f, 390f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, UiWindow::new);
        this.cancel = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.BUTTON_212WIDE_BTN, 294f, 508f, UiAnchor.UPPER_LEFT);
        this.cancel5Label = ui.label(this, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_DARK, 91f, 530f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
    }
}
