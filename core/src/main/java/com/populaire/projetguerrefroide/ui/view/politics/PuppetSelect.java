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

public class PuppetSelect extends UiWindow {
    private final Image bgPuppet;
    private final Label labelPuppet;
    private final UiList<UiWindow> selectList;
    private final Image cancel;
    private final Button backButton;
    private final Label backLabel;

    public PuppetSelect(UiBuilder ui) {
        super(ui, 200f, 200f);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.bgPuppet = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.BG_NEWSELECTION, 64f, 74f, UiAnchor.UPPER_LEFT);
        this.labelPuppet = ui.label(this, "CREATE_PUPPET", FontsSkin.Styles.Label.JOCKEY_18_BLUE, 306f, 98f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.selectList = ui.list(this, 60f, 150f, 575f, 360f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, UiWindow::new);
        this.cancel = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.POLITICS_BACKBTN, 54f, 515f, UiAnchor.UPPER_LEFT);
        this.backButton = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POL_BIG_BTN, 122f, 521f, UiAnchor.UPPER_LEFT);
        this.backLabel = ui.label(this, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_DARK, 91f, 530f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
    }
}
