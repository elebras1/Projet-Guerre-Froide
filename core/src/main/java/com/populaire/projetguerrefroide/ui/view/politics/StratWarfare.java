package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiPoliticsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class StratWarfare extends UiWindow {
    private final Label label;
    private final Image partisansIcon;
    private final Label partisansVal;
    private final Image alliesIcon;
    private final Label alliesVal;
    private final Image nukeIcon;
    private final Label nukeVal;

    public StratWarfare(UiBuilder ui) {
        super(ui, 100f, 100f);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.label = ui.label(this, "POL_SW_LABEL", FontsSkin.Styles.Label.JOCKEY_24, -10f, 13f, 218f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.partisansIcon = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.PARTISAN_DIGI, -53f, 42f, UiAnchor.UPPER_LEFT);
        this.partisansVal = ui.label(this, "xyz", FontsSkin.Styles.Label.JOCKEY_18, -16f, 52f, 64f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.alliesIcon = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.ICON_SW_ALLIES, 62f, 43f, UiAnchor.UPPER_LEFT);
        this.alliesVal = ui.label(this, "xyz", FontsSkin.Styles.Label.JOCKEY_18, 78f, 52f, 64f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.nukeIcon = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.NUKE_DIGI, 165f, 43f, UiAnchor.UPPER_LEFT);
        this.nukeVal = ui.label(this, "xyz", FontsSkin.Styles.Label.JOCKEY_18, 183f, 52f, 64f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
    }
}
