package com.populaire.projetguerrefroide.ui.view.mission;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMissionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class AlliedMissionItem extends UiWindow {
    private final Button countrySelection;
    private final FlagImage flag;
    private final Label countryName;
    private final Label numAssigned;
    private final Label numAvail;

    public AlliedMissionItem(UiBuilder ui) {
        super(ui, 200f, 30f);
        Skin missionSkin = ui.skin(Skins.UI_MISSION);
        Skin uiSkin = ui.skin(Skins.UI);
        this.countrySelection = ui.button(this, missionSkin, UiMissionSkin.Styles.Button.MISSIONMAP_CHECKBOX_TGL, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.flag = ui.flag(this, uiSkin, UiSkin.Drawables.MINIMASK, UiSkin.Drawables.MINISHIELD, -7f, 2f, UiAnchor.UPPER_LEFT);
        this.countryName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 35f, 10f, 140f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.numAssigned = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 138f, 10f, 20f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.numAvail = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 194f, 10f, 20f, 16f, Align.top, UiAnchor.UPPER_LEFT);
    }
}
