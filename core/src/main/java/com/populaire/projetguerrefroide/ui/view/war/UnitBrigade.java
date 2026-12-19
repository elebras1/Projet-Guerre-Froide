package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.Touchable;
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

public class UnitBrigade extends UiWindow {
    public static final float WIDTH = 349f;
    private final Image counterType;
    private final Label subunitName;
    private final Label subunitAmount;
    private final Image manBar;
    private final Image orgBar;
    private final float barWidth;
    private Runnable onHover;
    private Runnable onExit;

    public UnitBrigade(UiBuilder ui) {
        super(ui, WIDTH, 24f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.counterType = ui.image(this, warSkin, UiWarSkin.Drawables.COUNTER_SMALL_LIGHT_INFANTRY, 0f, -3f, UiAnchor.UPPER_LEFT);
        this.subunitName = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD_BLUE, 34f, 4f, 196f, 15f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.subunitAmount = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 232f, 4f, 56f, 15f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.manBar = ui.image(this, warSkin, UiWarSkin.Drawables.BAR_MEDIUM_BLUE, 300f, 1f, UiAnchor.UPPER_LEFT);
        this.orgBar = ui.image(this, warSkin, UiWarSkin.Drawables.BAR_MEDIUM_GREEN, 300f, 10f, UiAnchor.UPPER_LEFT);
        this.barWidth = this.manBar.getWidth();
        this.subunitName.setEllipsis(true);
        this.onHover = () -> {
        };
        this.onExit = () -> {
        };
        ui.hoverArea(this, 0f, 0f, WIDTH, 24f, UiAnchor.UPPER_LEFT, () -> this.onHover.run(), () -> this.onExit.run()).setTouchable(Touchable.enabled);
    }

    public void setUnit(Drawable counter, CharSequence name, CharSequence amount, float strengthShare, float organisationShare) {
        this.counterType.setDrawable(counter);
        this.subunitName.setText(name);
        this.subunitAmount.setText(amount);
        this.manBar.setWidth(this.barWidth * Math.clamp(strengthShare, 0f, 1f));
        this.orgBar.setWidth(this.barWidth * Math.clamp(organisationShare, 0f, 1f));
    }

    public void onHover(Runnable onHover, Runnable onExit) {
        this.onHover = onHover;
        this.onExit = onExit;
    }
}
