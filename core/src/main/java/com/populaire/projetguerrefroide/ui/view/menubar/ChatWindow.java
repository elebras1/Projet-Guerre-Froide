package com.populaire.projetguerrefroide.ui.view.menubar;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMinimapSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.Consumer;

public class ChatWindow extends UiWindow {
    private final Image chatBg;
    private final Button none;
    private final Button allies;
    private final Button enemies;
    private final Button all;
    private final Button closebutton;
    private final TextField chatMessage;
    private String channel;

    public ChatWindow(UiBuilder ui, Consumer<String> onSend) {
        super(ui, 720f, 150f);
        this.channel = "all";
        Skin minimapSkin = ui.skin(Skins.UI_MINIMAP);
        this.chatBg = ui.image(this, minimapSkin, UiMinimapSkin.Drawables.BG_INGAME_CHAT, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.none = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.SMALL_BUTTON_TGL, 5f, 16f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.none, "CHAT_NONE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.allies = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.SMALL_BUTTON_TGL, 5f, 41f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.allies, "CHAT_ALLIES", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.enemies = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.SMALL_BUTTON_TGL, 5f, 66f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.enemies, "CHAT_FOES", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.all = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.SMALL_BUTTON_TGL, 5f, 91f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.all, "CHAT_ALL", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        ButtonGroup<Button> channels = new ButtonGroup<>(this.none, this.allies, this.enemies, this.all);
        channels.setMinCheckCount(1);
        channels.setMaxCheckCount(1);
        this.all.setChecked(true);
        ui.onClick(this.none, () -> this.channel = "none");
        ui.onClick(this.allies, () -> this.channel = "allies");
        ui.onClick(this.enemies, () -> this.channel = "enemies");
        ui.onClick(this.all, () -> this.channel = "all");
        this.closebutton = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.CLOSE_INGAME_CHAT_BTN, 666f, 8f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.closebutton, Input.Keys.ESCAPE);
        this.chatMessage = ui.textField(this, null, null, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 90f, 82f, 560f, 32f, UiAnchor.UPPER_LEFT, 8f, 8f);
        this.chatMessage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode != Input.Keys.ENTER && keycode != Input.Keys.NUMPAD_ENTER) {
                    return false;
                }
                String message = ChatWindow.this.chatMessage.getText().trim();
                if (!message.isEmpty()) {
                    onSend.accept(message);
                }
                ChatWindow.this.chatMessage.setText("");
                return true;
            }
        });
        ui.onClick(this.closebutton, this::close);
    }

    public String channel() {
        return this.channel;
    }

    public void show(boolean visible) {
        this.setVisible(visible);
        if (visible) {
            if (this.getStage() != null) {
                this.getStage().setKeyboardFocus(this.chatMessage);
            }
        } else {
            if (this.getStage() != null) {
                this.getStage().setKeyboardFocus(null);
            }
        }
    }

    private void close() {
        this.show(false);
    }
}
