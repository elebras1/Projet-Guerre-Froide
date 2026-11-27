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

public class LiberateSelect extends UiWindow {
    private final Image bgLiberate;
    private final Label labelLiberate;
    private final Label description;
    private final UiList<UiWindow> selectList;
    private final Image cancel;
    private final Button backButton;
    private final Label back2Label;

    public LiberateSelect(UiBuilder ui) {
        super(ui);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.bgLiberate = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.BG_NEWSELECTION, 64f, 74f, UiAnchor.UPPER_LEFT);
        this.labelLiberate = ui.label(this, "LIBERATE_COUNTRY", FontsSkin.Styles.Label.ARIAL12_BOLD, 296f, 88f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.description = ui.label(this, "DOMESTIC_RELEASE_VASSALL", FontsSkin.Styles.Label.ARIAL12, 296f, 120f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.selectList = ui.list(this, 200f, 130f, 558f, 384f, UiAnchor.UPPER_LEFT, 2f, 10f, 10f, UiWindow::new);
        this.cancel = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.POLITICS_BACKBTN, 54f, 515f, UiAnchor.UPPER_LEFT);
        this.backButton = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POL_BIG_BTN, 122f, 521f, UiAnchor.UPPER_LEFT);
        this.back2Label = ui.label(this, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_DARK, 91f, 530f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
    }
}
