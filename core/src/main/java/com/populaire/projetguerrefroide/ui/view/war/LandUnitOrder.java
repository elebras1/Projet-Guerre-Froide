package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMainmenuIgSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class LandUnitOrder extends UiWindow {
    private final Button background;
    private final Label title;
    private final UiList<OrderEntry> ordersList;
    private final Button syncCheckbox;
    private final Label syncTitle;
    private final Button cancel;
    private final Label cancelLabel;
    private final Button accept;
    private final Label acceptLabel;
    private Runnable onCancel;
    private Runnable onAccept;

    public LandUnitOrder(UiBuilder ui) {
        super(ui, 400f, 400f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin uiSkin = ui.skin(Skins.UI);
        Skin ingameSkin = ui.skin(Skins.UI_MAINMENU_IG);
        this.background = ui.button(this, warSkin, UiWarSkin.Styles.Button.ORDER_LAND_BG_BTN, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.title = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_24, 35f, 18f, 260f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.ordersList = ui.list(this, 22f, 64f, 280f, 224f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, builder -> new OrderEntry(builder, UiWarSkin.Drawables.ORDER_LAND_CHKBOX_BG));
        this.syncCheckbox = ui.button(this, uiSkin, UiSkin.Styles.Button.CHECKBUTTON_TGL, 89f, 325f, UiAnchor.UPPER_LEFT);
        this.syncTitle = ui.label(this, "ORDER_SYNC_ARRIVAL", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 122f, 381f, 200f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.cancel = ui.button(this, ingameSkin, UiMainmenuIgSkin.Styles.Button.SETTINGS_CANCEL_BTN, 21f, 344f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.cancel, Input.Keys.ESCAPE);
        this.cancelLabel = ui.label(this, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_GLOW_RED, -62f, 354f, 310f, 18f, Align.top, UiAnchor.UPPER_LEFT);
        this.accept = ui.button(this, ingameSkin, UiMainmenuIgSkin.Styles.Button.SETTINGS_OK_BTN, 174f, 344f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.accept, Input.Keys.ENTER);
        this.acceptLabel = ui.label(this, "OK", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 88f, 354f, 310f, 18f, Align.top, UiAnchor.UPPER_LEFT);
        this.syncCheckbox.setVisible(false);
        this.syncTitle.setVisible(false);
        this.cancelLabel.setTouchable(Touchable.disabled);
        this.acceptLabel.setTouchable(Touchable.disabled);
        this.onCancel = () -> {
        };
        this.onAccept = () -> {
        };
        ui.onClick(this.cancel, () -> this.onCancel.run());
        ui.onClick(this.accept, () -> this.onAccept.run());
    }

    public void setTitle(CharSequence text) {
        this.title.setText(text);
    }

    public UiList<OrderEntry> orders() {
        return this.ordersList;
    }

    public void onCancel(Runnable onCancel) {
        this.onCancel = onCancel;
    }

    public void onAccept(Runnable onAccept) {
        this.onAccept = onAccept;
    }
}
