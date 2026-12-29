package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNuclearSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.IntConsumer;

public class MultiUnitPanel extends UiWindow {
    private static final float UNIT_LIST_X = 0f;
    public static final float UNIT_LIST_Y = 148f;
    private static final float ORDERS_X = -8f;
    private static final float ORDERS_Y = 72f;
    private static final float UNIT_LIST_SPACING = 3f;
    private static final float UNIT_LIST_STEP = 44f;
    private static final float[] SLOT_X = {0f, 52f, 172f, 220f, 288f, 336f};
    private static final float SLOT_Y = 46f;
    public static final int SLOT_BATTLE = 0;
    public static final int SLOT_ADVANCE = 1;
    public static final int SLOT_EN_ROUTE = 2;
    public static final int SLOT_ROUTED = 3;
    public static final int SLOT_HOLD = 4;
    public static final int SLOT_GARRISON = 5;
    private final Image multiselectBg;
    private final Label desc;
    private final Button multiunitValhallaButton;
    private final Button multiunitScorchEarthButton;
    private final Button multiunitPriorityButton;
    private final Button multiunitReinforceButton;
    private final Button multiunitUpgradeButton;
    private final Button closeMultiunit;
    private final Button loadMultiunitOobAttach;
    private final Button loadMultiunitOobDetach;
    private final Button loadMultiunitHierachy;
    private final Button unloadMultiunit;
    private final Button loadMultiunitPlane;
    private final Button loadMultiunitBoat;
    private final Button reorganizebutton;
    private final Button mergebutton;
    private final Button disbandButton;
    private final Image ordersTop;
    private final Image ordersMiddle;
    private final Image ordersBottom;
    private final UnitOrders orders;
    private final UiList<MultiUnitSelect> unitList;
    private final Label summary;
    private final Label assignment;
    private final Image[] slotIcons;
    private final Label[] slotCounts;
    private Runnable onClose;
    private Runnable onDisband;
    private IntConsumer onSlotHover;
    private Runnable onSlotExit;

    public MultiUnitPanel(UiBuilder ui) {
        super(ui, 371f, 68f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin nuclearSkin = ui.skin(Skins.UI_NUCLEAR);
        this.multiselectBg = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_MULTI_BG, -5f, -10f, UiAnchor.UPPER_LEFT);
        this.desc = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 12f, 7f, 136f, 17f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.multiunitValhallaButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTI_UNIT_VALHALLA_TGL, 180f, 2f, UiAnchor.UPPER_LEFT);
        this.multiunitScorchEarthButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTI_UNIT_SCORCH_EARTH_TGL, 210f, 2f, UiAnchor.UPPER_LEFT);
        this.multiunitPriorityButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTI_UNIT_PRIORITY_TGL, 240f, 2f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.multiunitPriorityButton, Input.Keys.N);
        this.multiunitReinforceButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTI_UNIT_REINFORCE_TGL, 270f, 2f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.multiunitReinforceButton, Input.Keys.I);
        this.multiunitUpgradeButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTI_UNIT_UPGRADE_TGL, 300f, 2f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.multiunitUpgradeButton, Input.Keys.U);
        this.closeMultiunit = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.PANEL_CLOSE_BTN, 338f, 3f, UiAnchor.UPPER_LEFT);
        this.loadMultiunitOobAttach = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTIUNIT_ATTACH_BUTTON_BTN, 7f, 43f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.loadMultiunitOobAttach, Input.Keys.A);
        this.loadMultiunitOobDetach = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTIUNIT_DETACH_BUTTON_BTN, 7f, 43f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.loadMultiunitOobDetach, Input.Keys.D);
        this.loadMultiunitHierachy = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTIUNIT_HIERACHY_BTN, 54f, 43f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.loadMultiunitHierachy, Input.Keys.C);
        this.unloadMultiunit = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTIUNIT_UNLOAD_BTN, 148f, 43f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.unloadMultiunit, Input.Keys.L);
        this.loadMultiunitPlane = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTIUNIT_LOAD_PLANE_BTN, 174f, 43f, UiAnchor.UPPER_LEFT);
        this.loadMultiunitBoat = ui.button(this, warSkin, UiWarSkin.Styles.Button.MULTIUNIT_LOAD_BOAT_BTN, 221f, 43f, UiAnchor.UPPER_LEFT);
        this.reorganizebutton = ui.button(this, warSkin, UiWarSkin.Styles.Button.UNIT_REORG_BUTTON_BTN, 308f, 43f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.reorganizebutton, Input.Keys.R);
        this.mergebutton = ui.button(this, warSkin, UiWarSkin.Styles.Button.UNIT_MERGE_BUTTON_BTN, 286f, 43f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.mergebutton, Input.Keys.G);
        this.disbandButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.DISBAND_MULTIUNIT_BUTTON_BTN, 341f, 43f, UiAnchor.UPPER_LEFT);
        this.ordersTop = ui.regionImage(this, warSkin, UiWarSkin.Drawables.UNITPANEL_STATUS_BG, 0, 0, 400, 14, ORDERS_X - 5f, ORDERS_Y, UiAnchor.UPPER_LEFT);
        this.ordersMiddle = ui.regionImage(this, warSkin, UiWarSkin.Drawables.UNITPANEL_STANCES_BG, 0, 1, 400, 46, ORDERS_X - 5f, ORDERS_Y + 14f, UiAnchor.UPPER_LEFT);
        this.ordersBottom = ui.regionImage(this, warSkin, UiWarSkin.Drawables.UNITPANEL_SUPPORT_BG, 0, 30, 400, 18, ORDERS_X - 5f, ORDERS_Y + 60f, UiAnchor.UPPER_LEFT);
        this.orders = ui.add(this, new UnitOrders(ui), ORDERS_X, ORDERS_Y + 14f, UiAnchor.UPPER_LEFT);
        this.unitList = ui.list(this, UNIT_LIST_X, UNIT_LIST_Y, 370f, 41f, UiAnchor.UPPER_LEFT, UNIT_LIST_SPACING, 0f, 0f, MultiUnitSelect::new);
        this.unitList.setScrollStep(UNIT_LIST_STEP);
        this.summary = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 166f, 4f, 196f, 13f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.assignment = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 166f, 16f, 196f, 13f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.slotIcons = new Image[]{
            ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_2, SLOT_X[SLOT_BATTLE] + 6f, SLOT_Y, UiAnchor.UPPER_LEFT),
            ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_3, SLOT_X[SLOT_ADVANCE] + 6f, SLOT_Y, UiAnchor.UPPER_LEFT),
            ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_1, SLOT_X[SLOT_EN_ROUTE] + 6f, SLOT_Y, UiAnchor.UPPER_LEFT),
            ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_5, SLOT_X[SLOT_ROUTED] + 6f, SLOT_Y, UiAnchor.UPPER_LEFT),
            ui.image(this, warSkin, UiWarSkin.Drawables.UNITSTATUS_DUGIN, SLOT_X[SLOT_HOLD] + 6f, SLOT_Y - 4f, UiAnchor.UPPER_LEFT),
            ui.image(this, warSkin, UiWarSkin.Drawables.COUNTER_SMALL_GARRISON, SLOT_X[SLOT_GARRISON] - 5f, SLOT_Y - 7f, UiAnchor.UPPER_LEFT)};
        this.slotCounts = new Label[SLOT_X.length];
        for (int slot = 0; slot < SLOT_X.length; slot++) {
            this.slotCounts[slot] = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, SLOT_X[slot] + 26f, SLOT_Y + 1f, 22f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
            this.slotCounts[slot].setTouchable(Touchable.disabled);
            this.slotIcons[slot].addListener(this.slotListener(slot));
        }
        this.onSlotHover = slot -> {
        };
        this.onSlotExit = () -> {
        };
        this.multiunitValhallaButton.setVisible(false);
        this.multiunitScorchEarthButton.setVisible(false);
        this.multiunitPriorityButton.setVisible(false);
        this.multiunitReinforceButton.setVisible(false);
        this.multiunitUpgradeButton.setVisible(false);
        this.loadMultiunitOobAttach.setVisible(false);
        this.loadMultiunitOobDetach.setVisible(false);
        this.loadMultiunitHierachy.setVisible(false);
        this.unloadMultiunit.setVisible(false);
        this.loadMultiunitPlane.setVisible(false);
        this.loadMultiunitBoat.setVisible(false);
        this.reorganizebutton.setVisible(false);
        this.mergebutton.setVisible(false);
        this.onClose = () -> {
        };
        ui.onClick(this.closeMultiunit, () -> this.onClose.run());
        ui.onClick(this.disbandButton, () -> this.onDisband.run());
    }

    public UnitOrders orders() {
        return this.orders;
    }

    public UiList<MultiUnitSelect> units() {
        return this.unitList;
    }

    public void setUnitListHeight(float height) {
        this.unitList.setHeight(height);
        this.layout();
    }

    public void setDescription(CharSequence text) {
        this.desc.setText(text);
    }

    public void setSummary(CharSequence summary, CharSequence assignment) {
        this.summary.setText(summary);
        this.assignment.setText(assignment);
    }

    public void setSlotCount(int slot, int count) {
        this.slotCounts[slot].setText(count);
    }

    public void onSlotHover(IntConsumer onSlotHover, Runnable onSlotExit) {
        this.onSlotHover = onSlotHover;
        this.onSlotExit = onSlotExit;
    }

    private InputListener slotListener(int slot) {
        return new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer == -1) {
                    MultiUnitPanel.this.onSlotHover.accept(slot);
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer == -1) {
                    MultiUnitPanel.this.onSlotExit.run();
                }
            }
        };
    }

    public void onDisband(Runnable onDisband) {
        this.onDisband = onDisband;
    }

    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }
}
