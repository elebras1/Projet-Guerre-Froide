package com.populaire.projetguerrefroide.ui.view.nuclear;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNuclearSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class AttackerListEntry extends UiWindow {
    private final FlagImage countryFlag;
    private final Image launchFlag;
    private final Label missiles;

    public AttackerListEntry(UiBuilder ui) {
        super(ui, 60f, 20f);
        Skin uiSkin = ui.skin(Skins.UI);
        Skin nuclearSkin = ui.skin(Skins.UI_NUCLEAR);
        this.countryFlag = ui.flag(this, uiSkin, UiSkin.Drawables.MINIMASK, UiSkin.Drawables.MINISHIELD_SMALL, 16f, -1f, UiAnchor.UPPER_LEFT);
        this.launchFlag = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.SWITCH_LED_RED, 50f, 6f, UiAnchor.UPPER_LEFT);
        this.missiles = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 55f, 4f, 20f, 32f, Align.topRight, UiAnchor.UPPER_LEFT);
    }
}
