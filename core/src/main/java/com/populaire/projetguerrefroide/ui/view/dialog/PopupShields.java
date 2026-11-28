package com.populaire.projetguerrefroide.ui.view.dialog;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

final class PopupShields {

    private PopupShields() {
    }

    static void add(UiBuilder ui, UiWindow popup, Image background, TextureRegion left, TextureRegion right) {
        Skin uiSkin = ui.skin(Skins.UI);
        FlagImage leftShield = new FlagImage(uiSkin.getRegion(UiSkin.Drawables.SHIELD_BIG_OVERLAY), uiSkin.getRegion(UiSkin.Drawables.SHIELD_BIG));
        FlagImage rightShield = new FlagImage(uiSkin.getRegion(UiSkin.Drawables.SHIELD_BIG_OVERLAY), uiSkin.getRegion(UiSkin.Drawables.SHIELD_BIG));
        leftShield.setFlag(left);
        rightShield.setFlag(right);
        float top = 75f - leftShield.getHeight();
        ui.add(popup, leftShield, 9f, top, UiAnchor.UPPER_LEFT);
        ui.add(popup, rightShield, background.getWidth() - 72f, top, UiAnchor.UPPER_LEFT);
    }
}
