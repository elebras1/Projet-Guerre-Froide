package com.populaire.projetguerrefroide.ui.view.nuclear;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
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

public class TargetListEntry extends UiWindow {
    private final Button btnSelect;
    private final Label provinceName;
    private final FlagImage countryFlag;
    private final Label ecovalue;
    private final Label milvalue;
    private final Label unitinfo;

    public TargetListEntry(UiBuilder ui) {
        super(ui, 380f, 24f);
        Skin nuclearSkin = ui.skin(Skins.UI_NUCLEAR);
        Skin uiSkin = ui.skin(Skins.UI);
        this.btnSelect = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.TARGETLIST_BTN, 8f, -2f, UiAnchor.UPPER_LEFT);
        this.provinceName = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 8f, 0f, 200f, 50f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.countryFlag = ui.flag(this, uiSkin, UiSkin.Drawables.MINIMASK, UiSkin.Drawables.MINISHIELD_SMALL, 84f, -8f, UiAnchor.UPPER_LEFT);
        this.ecovalue = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 74f, 0f, 60f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.milvalue = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 106f, 0f, 60f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.unitinfo = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 176f, 0f, 300f, 50f, Align.topLeft, UiAnchor.UPPER_LEFT);
    }
}
