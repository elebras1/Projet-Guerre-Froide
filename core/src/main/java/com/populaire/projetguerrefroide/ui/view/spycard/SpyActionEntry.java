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

public class SpyActionEntry extends UiWindow {
    private final Button selectAction;
    private final Label actionname;
    private final Label cost;
    private final Label chance;

    public SpyActionEntry(UiBuilder ui) {
        super(ui, 228f, 24f);
        Skin spycardSkin = ui.skin(Skins.UI_SPYCARD);
        this.selectAction = ui.button(this, spycardSkin, UiSpycardSkin.Styles.Button.BG_SPYCARD_ENTRY_BTN, -1f, 0f, UiAnchor.UPPER_LEFT);
        this.actionname = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 5f, 1f, 240f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.cost = ui.label(this, "", FontsSkin.Styles.Label.COURIER, 162f, 2f, 20f, 64f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.chance = ui.label(this, "", FontsSkin.Styles.Label.DANGER_14, 150f, -2f, 100f, 64f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
    }
}
