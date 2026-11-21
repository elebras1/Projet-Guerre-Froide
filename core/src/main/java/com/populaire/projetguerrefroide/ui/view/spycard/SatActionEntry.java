package com.populaire.projetguerrefroide.ui.view.spycard;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class SatActionEntry extends UiWindow {
    private final Button satSelectAction;
    private final Label satActionname;
    private final Label cost;
    private final Label duration;

    public SatActionEntry(UiBuilder ui) {
        super(ui, 232f, 28f);
        Skin spycardSkin = ui.skin(Skins.UI_SPYCARD);
        this.satSelectAction = ui.button(this, spycardSkin, UiSpycardSkin.Styles.Button.BG_SATCARD_ENTRY_BTN, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.satActionname = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 9f, 6f, 240f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.cost = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 127f, 6f, 32f, 64f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.duration = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 0f, 6f, 20f, 64f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
    }
}
