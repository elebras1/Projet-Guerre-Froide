package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ShipOption extends UiWindow {
    private final Image nameBg;
    private final Image hullBg;
    private final Image shipIcon;
    private final Image activeslot;
    private final Image slotOverlay;
    private final Label name;
    private final Image combinedBarEq;
    private final Image combinedBarMp;
    private final Image orgBar;
    private final float barWidth;

    public ShipOption(UiBuilder ui, boolean own) {
        super(ui, 170f, 59f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.nameBg = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_SHIP_BG, 26f, 0f, UiAnchor.UPPER_LEFT);
        this.hullBg = ui.image(this, warSkin, own ? UiWarSkin.Drawables.COMBAT_HULL_BG_OWN : UiWarSkin.Drawables.COMBAT_HULL_BG_ENEMY, 31f, 23f, UiAnchor.UPPER_LEFT);
        this.shipIcon = ui.image(this, warSkin, UiWarSkin.Drawables.HULL_SMALL_CRUISER, 40f, 24f, UiAnchor.UPPER_LEFT);
        this.activeslot = ui.image(this, warSkin, UiWarSkin.Drawables.EMPTY_SLOT_SMALL, 154f, 23f, UiAnchor.UPPER_LEFT);
        this.slotOverlay = ui.image(this, warSkin, UiWarSkin.Drawables.SLOT_SMALL_OVERLAY, 156f, 25f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD_BLUE, 35f, 8f, 138f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.combinedBarEq = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_SHIP_EQP_PROGRESSBAR, 192f, 51f, UiAnchor.UPPER_LEFT);
        this.combinedBarMp = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_SHIP_MP_PROGRESSBAR, 192f, 51f, UiAnchor.UPPER_LEFT);
        this.orgBar = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_SHIP_ORG_PROGRESSBAR, 200f, 51f, UiAnchor.UPPER_LEFT);
        this.barWidth = this.orgBar.getWidth();
        this.name.setEllipsis(true);
        this.activeslot.setVisible(false);
        this.slotOverlay.setVisible(false);
        this.combinedBarEq.setVisible(false);
        this.combinedBarEq.setRotation(90f);
        this.combinedBarMp.setRotation(90f);
        this.orgBar.setRotation(90f);
    }

    public void setShip(Drawable hull, CharSequence name, float strengthShare, float organisationShare) {
        this.shipIcon.setDrawable(hull);
        this.name.setText(name);
        this.combinedBarMp.setWidth(this.barWidth * Math.clamp(strengthShare, 0f, 1f));
        this.orgBar.setWidth(this.barWidth * Math.clamp(organisationShare, 0f, 1f));
    }
}
