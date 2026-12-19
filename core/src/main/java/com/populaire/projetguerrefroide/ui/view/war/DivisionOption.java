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

public class DivisionOption extends UiWindow {
    private final Image combatUnitBg;
    private final Image counterType;
    private final Label name;
    private final Label location;
    private final Image combinedBarEq;
    private final Image combinedBarMp;
    private final Image orgBar;
    private final float barWidth;

    public DivisionOption(UiBuilder ui) {
        super(ui, 130f, 39f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.combatUnitBg = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_UNIT_BG, 2f, 1f, UiAnchor.UPPER_LEFT);
        this.counterType = ui.image(this, warSkin, UiWarSkin.Drawables.TEMP_UNIT_ICON, -6f, -2f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD_BLUE, 50f, 8f, 115f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.location = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 50f, 23f, 132f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.combinedBarEq = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_EQP_PROGRESSBAR, 166f, 30f, UiAnchor.UPPER_LEFT);
        this.combinedBarMp = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_MP_PROGRESSBAR, 166f, 30f, UiAnchor.UPPER_LEFT);
        this.orgBar = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_ORG_PROGRESSBAR, 174f, 30f, UiAnchor.UPPER_LEFT);
        this.barWidth = this.orgBar.getWidth();
        this.combinedBarEq.setVisible(false);
        this.combinedBarEq.setRotation(90f);
        this.combinedBarMp.setRotation(90f);
        this.orgBar.setRotation(90f);
    }

    public void setUnit(CharSequence type, CharSequence formation, float strengthShare, float organisationShare) {
        this.name.setText(type);
        this.location.setText(formation);
        this.combinedBarMp.setWidth(this.barWidth * Math.clamp(strengthShare, 0f, 1f));
        this.orgBar.setWidth(this.barWidth * Math.clamp(organisationShare, 0f, 1f));
    }
}
