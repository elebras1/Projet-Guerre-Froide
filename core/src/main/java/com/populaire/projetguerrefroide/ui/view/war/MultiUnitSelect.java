package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class MultiUnitSelect extends UiWindow {
    private static final int BAR_MARGIN = 4;
    private final Image multiunitBg;
    private final Image counterType;
    private final Image counterSize;
    private final Image unitActivity;
    private final Drawable[] activities;
    private final Drawable[] stars;
    private final Label unitname;
    private final Label unitLocation;
    private final Label unitstrength;
    private final Image unitPrideStar;
    private final Image eqpBar;
    private final Image manBar;
    private final Image orgBar;
    private final Button removeUnitFromSelectionButton;
    private final Button onlyUnitFromSelectionButton;
    private final float barWidth;
    private Runnable onRemove;
    private Runnable onOnly;
    private int activityFrame = -1;

    public MultiUnitSelect(UiBuilder ui) {
        super(ui, 370f, 41f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.multiunitBg = ui.image(this, warSkin, UiWarSkin.Drawables.MULTI_UNIT_BG, -2f, -2f, UiAnchor.UPPER_LEFT);
        this.counterType = ui.image(this, warSkin, UiWarSkin.Drawables.TEMP_UNIT_ICON, -5f, -2f, UiAnchor.UPPER_LEFT);
        this.counterSize = ui.image(this, warSkin, UiWarSkin.Drawables.COUNTER_SIZE_1, -5f, -1f, UiAnchor.UPPER_LEFT);
        this.unitActivity = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_1, 58f, 21f, UiAnchor.UPPER_LEFT);
        this.unitname = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD_BLUE, 60f, 6f, 200f, 15f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.unitLocation = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 78f, 22f, 182f, 15f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.unitstrength = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_14_BOLD_GLOW, 271f, 6f, 55f, 16f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.unitPrideStar = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_STARS_1, 288f, 24f, UiAnchor.UPPER_LEFT);
        this.eqpBar = ui.image(this, warSkin, UiWarSkin.Drawables.EQP_PROGRESSBAR_SMALL, 338f, 33f, UiAnchor.UPPER_LEFT);
        this.manBar = ui.image(this, warSkin, UiWarSkin.Drawables.MANPOWER_PROGRESSBAR_SMALL, 338f, 33f, UiAnchor.UPPER_LEFT);
        this.orgBar = ui.image(this, warSkin, UiWarSkin.Drawables.ORG_PROGRESSBAR_SMALL, 346f, 33f, UiAnchor.UPPER_LEFT);
        this.removeUnitFromSelectionButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTI_UNIT_REMOVE_BTN, 351f, 22f, UiAnchor.UPPER_LEFT);
        this.onlyUnitFromSelectionButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTI_UNIT_SELECT_BTN, 351f, 4f, UiAnchor.UPPER_LEFT);
        ui.barFill(this.eqpBar, warSkin, UiWarSkin.Drawables.EQP_PROGRESSBAR_SMALL, BAR_MARGIN);
        ui.barFill(this.manBar, warSkin, UiWarSkin.Drawables.MANPOWER_PROGRESSBAR_SMALL, BAR_MARGIN);
        ui.barFill(this.orgBar, warSkin, UiWarSkin.Drawables.ORG_PROGRESSBAR_SMALL, BAR_MARGIN);
        this.barWidth = this.orgBar.getWidth();
        this.layout();
        this.eqpBar.setRotation(90f);
        this.manBar.setRotation(90f);
        this.orgBar.setRotation(90f);
        this.activities = WarDrawables.activities(warSkin);
        this.unitActivity.setScaling(Scaling.fit);
        this.stars = new Drawable[]{null, warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_1), warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_2), warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_3),
            warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_4), warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_5)};
        this.unitActivity.setVisible(false);
        this.unitPrideStar.setVisible(false);
        this.eqpBar.setVisible(false);
        this.onRemove = () -> {
        };
        this.onOnly = () -> {
        };
        ui.onClick(this.removeUnitFromSelectionButton, () -> this.onRemove.run());
        ui.onClick(this.onlyUnitFromSelectionButton, () -> this.onOnly.run());
    }

    public void setFormation(Drawable counter, boolean fleet, int stars, CharSequence name, CharSequence location, CharSequence strength, float strengthShare, float organisationShare) {
        this.counterType.setDrawable(counter);
        this.counterSize.setVisible(!fleet);
        this.unitPrideStar.setVisible(stars > 0);
        this.unitPrideStar.setDrawable(this.stars[stars]);
        this.unitname.setText(name);
        this.unitLocation.setText(location);
        this.unitstrength.setText(strength);
        this.manBar.setWidth(this.barWidth * Math.clamp(strengthShare, 0f, 1f));
        this.orgBar.setWidth(this.barWidth * Math.clamp(organisationShare, 0f, 1f));
    }

    public void setActivity(int frame) {
        this.unitActivity.setVisible(frame > 0);
        if (frame != this.activityFrame && frame > 0) {
            this.activityFrame = frame;
            this.unitActivity.setDrawable(this.activities[frame]);
        }
    }

    public void setOnRemove(Runnable onRemove) {
        this.onRemove = onRemove;
    }

    public void setOnOnly(Runnable onOnly) {
        this.onOnly = onOnly;
    }
}
