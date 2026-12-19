package com.populaire.projetguerrefroide.ui.view.war;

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

public class SubunitEntry extends UiWindow {
    private static final int BAR_MARGIN = 4;
    private final Image select;
    private final Image counterSize;
    private final Label subunitName;
    private final Label subunitType;
    private final Label subunitAmount;
    private final Image manBar;
    private final Image orgBar;
    private final float barWidth;

    public SubunitEntry(UiBuilder ui) {
        super(ui, 387f, 44f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.select = ui.image(this, warSkin, UiWarSkin.Drawables.MULTI_UNIT_BG, -2f, -2f, UiAnchor.UPPER_LEFT);
        this.counterSize = ui.image(this, warSkin, UiWarSkin.Drawables.COUNTER_SIZE_1, -5f, -1f, UiAnchor.UPPER_LEFT);
        this.subunitName = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD_BLUE, 60f, 6f, 200f, 15f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.subunitType = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 60f, 22f, 200f, 15f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.subunitAmount = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_14_BOLD_GLOW, 271f, 6f, 55f, 16f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.manBar = ui.image(this, warSkin, UiWarSkin.Drawables.MANPOWER_PROGRESSBAR_SMALL, 338f, 33f, UiAnchor.UPPER_LEFT);
        this.orgBar = ui.image(this, warSkin, UiWarSkin.Drawables.ORG_PROGRESSBAR_SMALL, 346f, 33f, UiAnchor.UPPER_LEFT);
        ui.barFill(this.manBar, warSkin, UiWarSkin.Drawables.MANPOWER_PROGRESSBAR_SMALL, BAR_MARGIN);
        ui.barFill(this.orgBar, warSkin, UiWarSkin.Drawables.ORG_PROGRESSBAR_SMALL, BAR_MARGIN);
        this.barWidth = this.orgBar.getWidth();
        this.layout();
        this.manBar.setRotation(90f);
        this.orgBar.setRotation(90f);
    }

    public void setUnit(CharSequence name, CharSequence type, CharSequence amount, float strengthShare, float organisationShare) {
        this.subunitName.setText(name);
        this.subunitType.setText(type);
        this.subunitAmount.setText(amount);
        this.manBar.setWidth(this.barWidth * Math.clamp(strengthShare, 0f, 1f));
        this.orgBar.setWidth(this.barWidth * Math.clamp(organisationShare, 0f, 1f));
    }
}
