package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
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
import java.util.function.IntConsumer;

public class UnitOrders extends UiWindow {
    public static final int HOLD = 0;
    public static final int ADVANCE = 1;
    public static final int STATION = 2;
    public static final int BALANCE = 3;
    public static final int NONE = -1;
    private static final String[] KEYS = {"WAR_BUTTON_HOLD", "WAR_BUTTON_ADVANCE", "WAR_BUTTON_STATION"};
    private static final String[] FLEET_KEYS = {"WAR_BUTTON_PATROL", "WAR_BUTTON_RAID", "WAR_BUTTON_BASE"};
    private static final Color CURRENT = Color.WHITE;
    private static final Color AVAILABLE = new Color(0.62f, 0.62f, 0.62f, 1f);
    private static final Color UNAVAILABLE = new Color(0.3f, 0.3f, 0.3f, 1f);
    private final Button[] orders;
    private final Label[] orderLabels;
    private final String[] orderTexts;
    private final String[] fleetTexts;
    private final Image objectiveProgress;
    private final Label balance;
    private final Label.LabelStyle normalStyle;
    private final Label.LabelStyle currentStyle;
    private final float progressWidth;
    private IntConsumer onOrder;
    private IntConsumer onHover;
    private Runnable onExit;

    public UnitOrders(UiBuilder ui) {
        super(ui, 388f, 46f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.orders = new Button[]{
            ui.button(this, warSkin, UiWarSkin.Styles.Button.UNITPANEL_SIDE_STANCE_BTN, 8f, 0f, UiAnchor.UPPER_LEFT),
            ui.button(this, warSkin, UiWarSkin.Styles.Button.UNITPANEL_MIDDLE_STANCE_BTN, 132f, 0f, UiAnchor.UPPER_LEFT),
            ui.button(this, warSkin, UiWarSkin.Styles.Button.UNITPANEL_SIDE_STANCE_BTN, 254f, 0f, UiAnchor.UPPER_LEFT)};
        this.orderLabels = new Label[this.orders.length];
        this.orderTexts = new String[this.orders.length];
        this.fleetTexts = new String[this.orders.length];
        for (int order = 0; order < this.orders.length; order++) {
            int bound = order;
            this.orderTexts[order] = ui.localise(KEYS[order]);
            this.fleetTexts[order] = ui.localise(FLEET_KEYS[order]);
            this.orderLabels[order] = ui.buttonLabel(this.orders[order], KEYS[order], FontsSkin.Styles.Label.ARIAL12_BOLD);
            ui.onClick(this.orders[order], () -> this.choose(bound));
            ui.onHover(this.orders[order], () -> this.onHover.accept(bound), () -> this.onExit.run());
        }
        this.objectiveProgress = ui.image(this, warSkin, UiWarSkin.Drawables.HUGE_GREENBAR_PROGRESSBAR, 11f, 26f, UiAnchor.UPPER_LEFT);
        this.balance = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 8f, 28f, 372f, 14f, Align.center, UiAnchor.UPPER_LEFT);
        this.objectiveProgress.setSize(366f, 18f);
        this.layout();
        this.progressWidth = this.objectiveProgress.getWidth();
        this.normalStyle = ui.font(FontsSkin.Styles.Label.ARIAL12_BOLD);
        this.currentStyle = ui.font(FontsSkin.Styles.Label.ARIAL12_BOLD_YELLOW);
        ui.hoverArea(this, 8f, 26f, 372f, 18f, UiAnchor.UPPER_LEFT, () -> this.onHover.accept(BALANCE), () -> this.onExit.run());
        this.onOrder = order -> {
        };
        this.onHover = zone -> {
        };
        this.onExit = () -> {
        };
    }

    public static String key(int order, boolean fleet) {
        return fleet ? FLEET_KEYS[order] : KEYS[order];
    }

    public void setOrders(int current, boolean fronts, boolean fleet) {
        for (int order = 0; order < this.orders.length; order++) {
            boolean available = fronts || fleet || order == STATION;
            this.orderLabels[order].setText(fleet ? this.fleetTexts[order] : this.orderTexts[order]);
            this.orders[order].setDisabled(!available);
            this.orders[order].setColor(order == current ? CURRENT : available ? AVAILABLE : UNAVAILABLE);
            this.orderLabels[order].setStyle(order == current ? this.currentStyle : this.normalStyle);
            this.orderLabels[order].setColor(available ? CURRENT : AVAILABLE);
        }
    }

    public void setBalance(CharSequence text, float share) {
        this.balance.setText(text);
        this.objectiveProgress.setWidth(this.progressWidth * Math.clamp(share, 0f, 1f));
    }

    public void onOrder(IntConsumer onOrder) {
        this.onOrder = onOrder;
    }

    public void onHover(IntConsumer onHover, Runnable onExit) {
        this.onHover = onHover;
        this.onExit = onExit;
    }

    private void choose(int order) {
        if (!this.orders[order].isDisabled()) {
            this.onOrder.accept(order);
        }
    }
}
