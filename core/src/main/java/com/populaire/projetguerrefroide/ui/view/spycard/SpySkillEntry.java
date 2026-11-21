package com.populaire.projetguerrefroide.ui.view.spycard;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class SpySkillEntry extends UiWindow {
    private final Image spyskill;

    public SpySkillEntry(UiBuilder ui) {
        super(ui, 32f, 32f);
        Skin spycardSkin = ui.skin(Skins.UI_SPYCARD);
        this.spyskill = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.UNIT_STARS, -3f, 9f, UiAnchor.UPPER_LEFT);
    }
}
