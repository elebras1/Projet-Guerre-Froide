package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNuclearSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.IntConsumer;

public class UnitPanel extends UiWindow {
    public static final int HOVER_STRENGTH = 0;
    public static final int HOVER_EXPERIENCE = 1;
    public static final int HOVER_ATTACK = 2;
    public static final int HOVER_DEFENCE = 3;
    public static final int HOVER_ORGANISATION = 4;
    public static final int HOVER_SPEED = 5;
    public static final int HOVER_SUPPLY = 6;
    public static final int HOVER_RECRUITS = 7;
    public static final int HOVER_LOCATION = 8;
    public static final int HOVER_CANCEL = 9;
    public static final float HEIGHT = 334f;
    public static final float BRIGADE_STEP = 26f;
    private static final float LOW_SUPPLY = 0.5f;
    private static final int BAR_MARGIN = 4;
    private final Image unitpanelObjBg;
    private final Image unitpanelStcBg;
    private final Image unitpanelSupBg;
    private final Image attackIcon;
    private final Image defenceIcon;
    private final Image organisationIcon;
    private final Image unitPrideStar;
    private final Image unitActivity;
    private final Drawable[] activities;
    private final Drawable[] stars;
    private final Drawable suppliesFull;
    private final Drawable suppliesLow;
    private final Drawable recruitsFull;
    private final Drawable recruitsLow;
    private final Label state;
    private final Label objectives;
    private final UnitOrders orders;
    private final UiList<UnitBrigade> brigades;
    private final Image unitpanelStatusBg;
    private final Image counterType;
    private final Image counterSize;
    private final Label experienceLabel;
    private final Label organisationLabel;
    private final TextField unitname;
    private final Button leaderButton;
    private final Label unitstrength;
    private final Image unitstatusDistance;
    private final Image unitstatusNuke;
    private final Image eqpBar;
    private final Image manBar;
    private final Image orgBar;
    private final Button removeUnitFromSelectionButton;
    private final Button unitLocationButton;
    private final Label softattack;
    private final Label hardattack;
    private final Label airattack;
    private final Label defence;
    private final Label toughness;
    private final Label airdefence;
    private final Label suppression;
    private final Image unitstatusDugin;
    private final Image unitLowEquipStrength;
    private final Label speed;
    private final Label attrition;
    private final Image ammoIcon;
    private final Image ammoBar;
    private final Image fuelIcon;
    private final Image fuelBar;
    private final Label supplyOrigin;
    private final Label orderLabel;
    private final Button cancelOrderButton;
    private final Button disbandButton;
    private final Image expForce;
    private final Label locationLabel;
    private final float barWidth;
    private Runnable onClose;
    private Runnable onLocation;
    private Runnable onCancelOrder;
    private Runnable onDisband;
    private IntConsumer onHover;
    private Runnable onExit;
    private final float supplyWidth;

    public UnitPanel(UiBuilder ui) {
        super(ui, 388f, HEIGHT);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin nuclearSkin = ui.skin(Skins.UI_NUCLEAR);
        this.unitpanelStatusBg = ui.image(this, warSkin, UiWarSkin.Drawables.UNITPANEL_STATUS_BG, -5f, -6f, UiAnchor.UPPER_LEFT);
        this.unitpanelObjBg = ui.image(this, warSkin, UiWarSkin.Drawables.UNITPANEL_OBJECTIVES_BG, -5f, 132f, UiAnchor.UPPER_LEFT);
        this.unitpanelStcBg = ui.image(this, warSkin, UiWarSkin.Drawables.UNITPANEL_STANCES_BG, -5f, 158f, UiAnchor.UPPER_LEFT);
        this.unitpanelSupBg = ui.regionImage(this, warSkin, UiWarSkin.Drawables.UNITPANEL_SUPPORT_BG, 0, 30, 400, 18, -5f, 316f, UiAnchor.UPPER_LEFT);
        this.counterType = ui.image(this, warSkin, UiWarSkin.Drawables.TEMP_UNIT_ICON, 2f, 9f, UiAnchor.UPPER_LEFT);
        this.counterSize = ui.image(this, warSkin, UiWarSkin.Drawables.COUNTER_SIZE_1, 2f, 9f, UiAnchor.UPPER_LEFT);
        this.experienceLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 69f, 33f, 60f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.unitname = ui.textField(this, null, null, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 65f, 10f, 193f, 16f, UiAnchor.UPPER_LEFT, 0f, 0f);
        this.leaderButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.UV_LEADER_BTN, 64f, 26f, UiAnchor.UPPER_LEFT);
        this.unitstrength = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 261f, 10f, 55f, 16f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.unitstatusDistance = ui.image(this, warSkin, UiWarSkin.Drawables.UV_HQ_BTN, 321f, 54f, UiAnchor.UPPER_LEFT);
        this.unitstatusNuke = ui.image(this, warSkin, UiWarSkin.Drawables.NUKE_OPTION, 359f, 42f, UiAnchor.UPPER_LEFT);
        this.eqpBar = ui.image(this, warSkin, UiWarSkin.Drawables.EQP_PROGRESSBAR_SMALL, 333f, 41f, UiAnchor.UPPER_LEFT);
        this.manBar = ui.image(this, warSkin, UiWarSkin.Drawables.MANPOWER_PROGRESSBAR_SMALL, 333f, 41f, UiAnchor.UPPER_LEFT);
        this.orgBar = ui.image(this, warSkin, UiWarSkin.Drawables.ORG_PROGRESSBAR_SMALL, 343f, 41f, UiAnchor.UPPER_LEFT);
        this.removeUnitFromSelectionButton = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.PANEL_CLOSE_BTN, 355f, 8f, UiAnchor.UPPER_LEFT);
        this.unitLocationButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.UV_LOCATION_BTN, 9f, 50f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.unitLocationButton, Input.Keys.W);
        this.softattack = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 193f, 33f, 22f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.hardattack = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 195f, 33f, 20f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.airattack = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 216f, 33f, 20f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.defence = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 236f, 33f, 22f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.toughness = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 257f, 33f, 20f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.airdefence = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 279f, 33f, 20f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.suppression = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 300f, 33f, 20f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.unitstatusDugin = ui.image(this, warSkin, UiWarSkin.Drawables.UNITSTATUS_DUGIN, 163f, 50f, UiAnchor.UPPER_LEFT);
        this.unitLowEquipStrength = ui.image(this, warSkin, UiWarSkin.Drawables.UNITSTATUS_LOWEQUIP, 185f, 57f, UiAnchor.UPPER_LEFT);
        this.speed = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 263f, 57f, 52f, 14f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.unitActivity = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_1, 147f, 55f, UiAnchor.UPPER_LEFT);
        this.state = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 167f, 57f, 100f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.attrition = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 243f, 57f, 30f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.ammoIcon = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_SUPPLIES_ICON_SMALL_0, 17f, 87f, UiAnchor.UPPER_LEFT);
        this.ammoBar = ui.image(this, warSkin, UiWarSkin.Drawables.SUPPLIES_PROGRESSBAR, 44f, 94f, UiAnchor.UPPER_LEFT);
        this.fuelIcon = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_FUEL_ICON_SMALL_0, 108f, 87f, UiAnchor.UPPER_LEFT);
        this.fuelBar = ui.image(this, warSkin, UiWarSkin.Drawables.SUPPLIES_PROGRESSBAR, 134f, 94f, UiAnchor.UPPER_LEFT);
        this.supplyOrigin = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 184f, 90f, 187f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.orderLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 13f, 108f, 345f, 17f, Align.top, UiAnchor.UPPER_LEFT);
        this.cancelOrderButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.CANCEL_ORDER_BTN, 354f, 109f, UiAnchor.UPPER_LEFT);
        this.organisationLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 279f, 33f, 40f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.attackIcon = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ICON_ATTACK, 174f, 31f, UiAnchor.UPPER_LEFT);
        this.defenceIcon = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ICON_DEFENCE, 216f, 31f, UiAnchor.UPPER_LEFT);
        this.organisationIcon = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ICON_ORGANISATION, 259f, 31f, UiAnchor.UPPER_LEFT);
        this.unitPrideStar = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_STARS_1, 124f, 32f, UiAnchor.UPPER_LEFT);
        this.objectives = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 12f, 136f, 362f, 19f, Align.top, UiAnchor.UPPER_LEFT);
        this.orders = ui.add(this, new UnitOrders(ui), 0f, 159f, UiAnchor.UPPER_LEFT);
        this.brigades = ui.list(this, 8f, 207f, UnitBrigade.WIDTH, 102f, UiAnchor.UPPER_LEFT, BRIGADE_STEP - 24f, 0f, 0f, UnitBrigade::new);
        this.brigades.setScrollStep(BRIGADE_STEP);
        this.expForce = ui.image(this, warSkin, UiWarSkin.Drawables.EXP_MINISHIELD, 282f, -2f, UiAnchor.UPPER_LEFT);
        this.disbandButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.DISBAND_MULTIUNIT_BUTTON_BTN, 356f, 39f, UiAnchor.UPPER_LEFT);
        ui.onClick(this.disbandButton, () -> this.onDisband.run());
        this.locationLabel = ui.buttonLabel(this.unitLocationButton, "", FontsSkin.Styles.Label.ARIAL12_BOLD);
        ui.barFill(this.eqpBar, warSkin, UiWarSkin.Drawables.EQP_PROGRESSBAR_SMALL, BAR_MARGIN);
        ui.barFill(this.manBar, warSkin, UiWarSkin.Drawables.MANPOWER_PROGRESSBAR_SMALL, BAR_MARGIN);
        ui.barFill(this.orgBar, warSkin, UiWarSkin.Drawables.ORG_PROGRESSBAR_SMALL, BAR_MARGIN);
        this.barWidth = this.orgBar.getWidth();
        this.supplyWidth = this.ammoBar.getWidth();
        this.attackIcon.setSize(18f, 18f);
        this.defenceIcon.setSize(18f, 18f);
        this.organisationIcon.setSize(18f, 18f);
        this.unitActivity.setScaling(Scaling.fit);
        this.fuelIcon.setScaling(Scaling.fit);
        this.activities = WarDrawables.activities(warSkin);
        this.stars = new Drawable[]{null, warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_1), warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_2), warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_3),
            warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_4), warSkin.getDrawable(UiWarSkin.Drawables.UNIT_STARS_5)};
        this.suppliesFull = warSkin.getDrawable(UiWarSkin.Drawables.UNIT_SUPPLIES_ICON_SMALL_0);
        this.suppliesLow = warSkin.getDrawable(UiWarSkin.Drawables.UNIT_SUPPLIES_ICON_SMALL_1);
        this.recruitsFull = warSkin.getDrawable(UiWarSkin.Drawables.UNIT_MANPOWER_ICON_GREEN);
        this.recruitsLow = warSkin.getDrawable(UiWarSkin.Drawables.UNIT_MANPOWER_ICON_RED);
        this.layout();
        this.unitname.setDisabled(true);
        this.eqpBar.setRotation(90f);
        this.manBar.setRotation(90f);
        this.orgBar.setRotation(90f);
        this.eqpBar.setVisible(false);
        this.leaderButton.setVisible(false);
        this.unitstatusDistance.setVisible(false);
        this.unitstatusNuke.setVisible(false);
        this.hardattack.setVisible(false);
        this.airattack.setVisible(false);
        this.toughness.setVisible(false);
        this.airdefence.setVisible(false);
        this.suppression.setVisible(false);
        this.unitstatusDugin.setVisible(false);
        this.unitLowEquipStrength.setVisible(false);
        this.attrition.setVisible(false);
        this.expForce.setVisible(false);
        this.onClose = () -> {
        };
        this.onLocation = () -> {
        };
        this.onCancelOrder = () -> {
        };
        this.onHover = zone -> {
        };
        this.onExit = () -> {
        };
        ui.onClick(this.cancelOrderButton, () -> this.onCancelOrder.run());
        ui.onHover(this.unitLocationButton, () -> this.onHover.accept(HOVER_LOCATION), () -> this.onExit.run());
        ui.onHover(this.cancelOrderButton, () -> this.onHover.accept(HOVER_CANCEL), () -> this.onExit.run());
        this.hoverZone(HOVER_STRENGTH, 261f, 8f, 62f, 20f);
        this.hoverZone(HOVER_STRENGTH, 324f, 8f, 10f, 42f);
        this.hoverZone(HOVER_ORGANISATION, 335f, 8f, 10f, 42f);
        this.hoverZone(HOVER_EXPERIENCE, 64f, 29f, 108f, 20f);
        this.hoverZone(HOVER_ATTACK, 174f, 29f, 42f, 20f);
        this.hoverZone(HOVER_DEFENCE, 216f, 29f, 42f, 20f);
        this.hoverZone(HOVER_ORGANISATION, 258f, 29f, 63f, 20f);
        this.hoverZone(HOVER_SPEED, 263f, 53f, 80f, 20f);
        this.hoverZone(HOVER_SUPPLY, 14f, 84f, 86f, 20f);
        this.hoverZone(HOVER_RECRUITS, 104f, 84f, 86f, 20f);
        ui.onClick(this.removeUnitFromSelectionButton, () -> this.onClose.run());
        ui.onClick(this.unitLocationButton, () -> this.onLocation.run());
    }

    public void setUnit(Drawable counter, String name, CharSequence location, CharSequence men, float strengthShare, float organisationShare) {
        this.counterType.setDrawable(counter);
        this.unitname.setText(name);
        this.locationLabel.setText(location);
        this.unitstrength.setText(men);
        this.manBar.setWidth(this.barWidth * Math.clamp(strengthShare, 0f, 1f));
        this.orgBar.setWidth(this.barWidth * Math.clamp(organisationShare, 0f, 1f));
    }

    public void setStatistics(CharSequence experience, int stars, CharSequence attack, CharSequence defence, CharSequence organisation, CharSequence speed) {
        this.experienceLabel.setText(experience);
        this.unitPrideStar.setVisible(stars > 0);
        this.unitPrideStar.setDrawable(this.stars[stars]);
        this.softattack.setText(attack);
        this.defence.setText(defence);
        this.organisationLabel.setText(organisation);
        this.speed.setText(speed);
    }

    public void setState(int activity, CharSequence state, CharSequence assignment) {
        this.unitActivity.setVisible(activity > 0);
        this.unitActivity.setDrawable(this.activities[activity]);
        this.state.setText(state);
        this.supplyOrigin.setText(assignment);
    }

    public void setReinforcement(float supply, float recruits) {
        this.ammoIcon.setDrawable(supply < LOW_SUPPLY ? this.suppliesLow : this.suppliesFull);
        this.fuelIcon.setDrawable(recruits < LOW_SUPPLY ? this.recruitsLow : this.recruitsFull);
        this.ammoBar.setWidth(this.supplyWidth * supply);
        this.fuelBar.setWidth(this.supplyWidth * recruits);
    }

    public void setReinforced(boolean reinforced) {
        this.ammoIcon.setVisible(reinforced);
        this.ammoBar.setVisible(reinforced);
        this.fuelIcon.setVisible(reinforced);
        this.fuelBar.setVisible(reinforced);
    }

    public void setOrder(CharSequence order, CharSequence movement, boolean cancellable) {
        this.orderLabel.setText(order);
        this.objectives.setText(movement);
        this.cancelOrderButton.setVisible(cancellable);
    }

    public UnitOrders orders() {
        return this.orders;
    }

    public UiList<UnitBrigade> brigades() {
        return this.brigades;
    }

    public void onCancelOrder(Runnable onCancelOrder) {
        this.onCancelOrder = onCancelOrder;
    }

    public void onHover(IntConsumer onHover, Runnable onExit) {
        this.onHover = onHover;
        this.onExit = onExit;
    }

    public void setDisbandable(boolean disbandable) {
        this.disbandButton.setVisible(disbandable);
    }

    public void onDisband(Runnable onDisband) {
        this.onDisband = onDisband;
    }

    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public void onLocation(Runnable onLocation) {
        this.onLocation = onLocation;
    }

    private void hoverZone(int zone, float x, float y, float width, float height) {
        this.ui.hoverArea(this, x, y, width, height, UiAnchor.UPPER_LEFT, () -> this.onHover.accept(zone), () -> this.onExit.run());
    }
}
