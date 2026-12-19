package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class PowerRatios extends UiWindow {
    private static final float POWER_WIDTH = 145f;
    private static final float POWER_HEIGHT = 16f;
    private final Image powerBg;
    private final Image ourPowerValue;
    private final Image enemyPowerValue;
    private final Label ourPowerText;
    private final Label enemyPowerText;

    public PowerRatios(UiBuilder ui) {
        super(ui, 322f, 28f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.powerBg = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_BG_POWER, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.ourPowerValue = ui.image(this, warSkin, UiWarSkin.Drawables.POWER_PROGRESS, 11f, 6f, UiAnchor.UPPER_LEFT);
        this.enemyPowerValue = ui.image(this, warSkin, UiWarSkin.Drawables.POWER_PROGRESS, 164f, 6f, UiAnchor.UPPER_LEFT);
        this.ourPowerText = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 4f, 6f, 155f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.enemyPowerText = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 159f, 6f, 155f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.ourPowerValue.setSize(POWER_WIDTH, POWER_HEIGHT);
        this.enemyPowerValue.setSize(POWER_WIDTH, POWER_HEIGHT);
        this.layout();
        this.ourPowerValue.setColor(Color.FOREST);
        this.enemyPowerValue.setColor(Color.FIREBRICK);
    }

    public void setPower(CharSequence ourText, CharSequence enemyText, float ourShare, float enemyShare) {
        this.ourPowerText.setText(ourText);
        this.enemyPowerText.setText(enemyText);
        this.ourPowerValue.setWidth(POWER_WIDTH * Math.clamp(ourShare, 0f, 1f));
        this.enemyPowerValue.setWidth(POWER_WIDTH * Math.clamp(enemyShare, 0f, 1f));
    }
}
