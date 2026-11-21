package com.populaire.projetguerrefroide.ui.view.spycard;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class SatelliteWindow extends UiWindow {
    private final Image satPortrait;
    private final Label satLabel;
    private final Label satActionsLabel;
    private final Image satactionIconCost;
    private final Image satactionIconDuration;
    private final UiList<SatActionEntry> satactionList;

    public SatelliteWindow(UiBuilder ui) {
        super(ui, 548f, 158f);
        Skin spycardSkin = ui.skin(Skins.UI_SPYCARD);
        this.satPortrait = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.SATELLITE, 52f, 44f, UiAnchor.UPPER_LEFT);
        this.satLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18, 20f, 15f, 250f, 64f, Align.top, UiAnchor.UPPER_LEFT);
        this.satActionsLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_BLACK, 290f, 20f, 260f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.satactionIconCost = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.SAT_ACTION_COST, 420f, 16f, UiAnchor.UPPER_LEFT);
        this.satactionIconDuration = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.SPY_ACTION_DURATION, 470f, 18f, UiAnchor.UPPER_LEFT);
        this.satactionList = ui.list(this, 286f, 42f, 230f, 88f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, SatActionEntry::new);
    }
}
