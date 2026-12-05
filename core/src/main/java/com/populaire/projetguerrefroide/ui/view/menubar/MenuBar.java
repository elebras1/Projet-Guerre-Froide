package com.populaire.projetguerrefroide.ui.view.menubar;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.github.tommyettinger.ds.ObjectObjectMap;
import com.populaire.projetguerrefroide.ui.view.gotobox.GotoWindow;
import com.populaire.projetguerrefroide.ui.view.mission.AlliedMissionWindow;
import com.populaire.projetguerrefroide.ui.view.modifier.ModifierWindow;
import com.populaire.projetguerrefroide.ui.view.nuclear.NuclearTargetList;
import com.populaire.projetguerrefroide.ui.view.nuclear.NuclearWindow;
import com.populaire.projetguerrefroide.ui.view.spycard.SpyCardWindow;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMinimapSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;
import static com.populaire.projetguerrefroide.ProjetGuerreFroide.WORLD_HEIGHT;
import static com.populaire.projetguerrefroide.ProjetGuerreFroide.WORLD_WIDTH;

public class MenuBar extends UiWindow {
    private final MessageLogWindow messagelogWindow;
    private final Button oPENbutton;
    private final ChatWindow chatWindow;
    private final Image menubarPanelBg;
    private final Button menubarMission;
    private final Button menubarNuke;
    private final Button menubarSpy;
    private final Button menubarGoalsButton;
    private final Button menubarModifiersButton;
    private final Button buttonGoto;
    private final Button mapZoomIn;
    private final Button mapZoomOut;
    private final Button mapmode16;
    private final Button mapmode15;
    private final Button mapmode12;
    private final Button mapmode11;
    private final Button mapmode4;
    private final Button mapmode5;
    private final Button mapmode8;
    private final Button mapmode9;
    private final Button mapmode13;
    private final Button mapmode10;
    private final Button mapmode7;
    private final Button mapmode6;
    private final Button mapmode2;
    private final Button mapmode3;
    private final Button mapmode14;
    private final Button mapmode1;
    private final Image minimapBg;
    private final Image minimap;
    private final AlliedMissionWindow alliedMissionWindow;
    private final NuclearWindow nuclearWindow;
    private final NuclearTargetList nuclearTargetList;
    private final SpyCardWindow spyCardWindow;
    private final ModifierWindow modifierWindow;
    private final GotoWindow gotoWindow;
    private final ButtonGroup<Button> mapModes;
    private final ObjectObjectMap<String, Button> mapModeButtons;
    private final MenuBarListener listener;

    public MenuBar(UiBuilder ui, MenuBarListener listener) {
        super(ui);
        this.listener = listener;
        Skin minimapSkin = ui.skin(Skins.UI_MINIMAP);
        this.minimapBg = ui.image(this, minimapSkin, UiMinimapSkin.Drawables.MINIMAP_BG, -417f, -164f, UiAnchor.LOWER_RIGHT);
        this.minimap = ui.image(this, minimapSkin, UiMinimapSkin.Drawables.MINIMAP, -406f, -128f, UiAnchor.LOWER_RIGHT);
        this.messagelogWindow = ui.add(this, new MessageLogWindow(ui, listener::onMessageCategoriesChanged), -826f, -156f, UiAnchor.LOWER_RIGHT);
        this.messagelogWindow.setVisible(false);
        this.oPENbutton = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.OPENLOG_BUTTON_BTN, -436f, -22f, UiAnchor.LOWER_RIGHT);
        this.chatWindow = ui.add(this, new ChatWindow(ui, listener::onChatMessage), 0f, -136f, UiAnchor.LOWER_LEFT);
        this.chatWindow.setVisible(false);
        ui.shortcut(this, this, Input.Keys.ENTER, listener::onChatHotkey);
        this.menubarPanelBg = ui.image(this, minimapSkin, UiMinimapSkin.Drawables.MENUBAR_PANEL_BG, -60f, -295f, UiAnchor.LOWER_RIGHT);
        this.menubarMission = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MINIMAP_MISSION_TGL, -41f, -224f, UiAnchor.LOWER_RIGHT);
        this.menubarNuke = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MINIMAP_NUKE_TGL, -41f, -187f, UiAnchor.LOWER_RIGHT);
        this.menubarSpy = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MINIMAP_SPY_TGL, -41f, -150f, UiAnchor.LOWER_RIGHT);
        this.menubarGoalsButton = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MINIMAP_VICTORY_TGL, -41f, -113f, UiAnchor.LOWER_RIGHT);
        this.menubarModifiersButton = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MINIMAP_STRATEGIC_TGL, -41f, -76f, UiAnchor.LOWER_RIGHT);
        this.buttonGoto = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MINIMAP_FIND_PROV_TGL, -41f, -39f, UiAnchor.LOWER_RIGHT);
        this.mapZoomIn = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAP_ZOOM_IN_BTN, -85f, -130f, UiAnchor.LOWER_RIGHT);
        ui.shortcut(this, this.mapZoomIn, Input.Keys.PAGE_DOWN);
        this.mapZoomOut = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAP_ZOOM_OUT_BTN, -85f, -37f, UiAnchor.LOWER_RIGHT);
        ui.shortcut(this, this.mapZoomOut, Input.Keys.PAGE_UP);
        this.mapmode16 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_NAVAL_TGL, -77f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode15 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_AIR_TGL, -99f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode12 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_STRENGTH_TGL, -121f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode11 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_THEATRE_TGL, -143f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode4 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_INTEL_TGL, -165f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode5 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_REVOLT_TGL, -187f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode8 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_SUPPLY_TGL, -209f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode9 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_INFRA_TGL, -231f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode13 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_RESOURCES_TGL, -253f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode10 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_ECONOMICAL_TGL, -275f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode7 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_REGION_TGL, -297f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode6 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_DIPLOMATIC_TGL, -319f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode2 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_POLITICAL_TGL, -341f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode3 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_WEATHER_TGL, -363f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode14 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_TERRAIN_2_TGL, -385f, -154f, UiAnchor.LOWER_RIGHT);
        this.mapmode1 = ui.button(this, minimapSkin, UiMinimapSkin.Styles.Button.MAPMODE_TERRAIN_TGL, -407f, -154f, UiAnchor.LOWER_RIGHT);
        this.alliedMissionWindow = ui.add(this, new AlliedMissionWindow(ui), -725f, -207f, UiAnchor.LOWER_RIGHT);
        this.alliedMissionWindow.setVisible(false);
        this.nuclearTargetList = ui.add(this, new NuclearTargetList(ui), -424f, -532f, UiAnchor.LOWER_RIGHT);
        this.nuclearTargetList.setVisible(false);
        this.nuclearTargetList.onClose(() -> this.nuclearTargetList.setVisible(false));
        this.nuclearTargetList.onOpenLedger(listener::onOpenLedger);
        this.nuclearWindow = ui.add(this, new NuclearWindow(ui), -932f, -172f, UiAnchor.LOWER_RIGHT);
        this.nuclearWindow.setVisible(false);
        this.nuclearWindow.onClose(() -> this.close(this.nuclearWindow, this.menubarNuke));
        this.nuclearWindow.onToggleTargetList(() -> this.nuclearTargetList.setVisible(!this.nuclearTargetList.isVisible()));
        this.spyCardWindow = ui.add(this, new SpyCardWindow(ui), -512f, -344f, UiAnchor.CENTER);
        this.spyCardWindow.setVisible(false);
        this.spyCardWindow.onClose(() -> this.close(this.spyCardWindow, this.menubarSpy));
        this.modifierWindow = ui.add(this, new ModifierWindow(ui), -380f, -320f, UiAnchor.CENTER);
        this.modifierWindow.setVisible(false);
        this.modifierWindow.onClose(() -> this.close(this.modifierWindow, this.menubarModifiersButton));
        this.gotoWindow = ui.add(this, new GotoWindow(ui), -306f, -206f, UiAnchor.CENTER);
        this.gotoWindow.setVisible(false);
        this.gotoWindow.onClose(() -> {
            this.close(this.gotoWindow, this.buttonGoto);
            this.gotoWindow.unfocusEdit();
        });
        this.gotoWindow.onSearch(listener::onGotoSearch);
        this.gotoWindow.onGoto(listener::onGotoSelected);
        this.mapModes = new ButtonGroup<>();
        this.mapModes.setMinCheckCount(1);
        this.mapModes.setMaxCheckCount(1);
        this.mapModeButtons = new ObjectObjectMap<>();
        this.mapMode(this.mapmode16, "mapmode_naval");
        this.mapMode(this.mapmode15, "mapmode_air");
        this.mapMode(this.mapmode12, "mapmode_strength");
        this.mapMode(this.mapmode11, "mapmode_theatre");
        this.mapMode(this.mapmode4, "mapmode_intel");
        this.mapMode(this.mapmode5, "mapmode_revolt");
        this.mapMode(this.mapmode8, "mapmode_supply");
        this.mapMode(this.mapmode9, "mapmode_infra");
        this.mapMode(this.mapmode13, "mapmode_resources");
        this.mapMode(this.mapmode10, "mapmode_economical");
        this.mapMode(this.mapmode7, "mapmode_region");
        this.mapMode(this.mapmode6, "mapmode_diplomatic");
        this.mapMode(this.mapmode2, "mapmode_political");
        this.mapMode(this.mapmode3, "mapmode_weather");
        this.mapMode(this.mapmode14, "mapmode_terrain_2");
        this.mapMode(this.mapmode1, "mapmode_terrain");
        this.mapmode2.setChecked(true);
        this.minimap.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                listener.moveCamera((int) (x / MenuBar.this.minimap.getWidth() * WORLD_WIDTH), (int) (y / MenuBar.this.minimap.getHeight() * WORLD_HEIGHT));
            }
        });
        ui.onClick(this.mapZoomIn, listener::zoomIn);
        ui.onClick(this.mapZoomOut, listener::zoomOut);
        ui.onClick(this.oPENbutton, () -> this.messagelogWindow.setVisible(!this.messagelogWindow.isVisible()));
        ui.onClick(this.menubarMission, () -> this.toggle(this.alliedMissionWindow, this.menubarMission));
        ui.onClick(this.menubarNuke, () -> this.toggle(this.nuclearWindow, this.menubarNuke));
        ui.onClick(this.menubarSpy, () -> this.toggle(this.spyCardWindow, this.menubarSpy));
        ui.onClick(this.menubarGoalsButton, () -> ui.context().getAudioContext().playError());
        ui.onClick(this.menubarModifiersButton, () -> this.toggle(this.modifierWindow, this.menubarModifiersButton));
        ui.onClick(this.buttonGoto, () -> {
            this.toggle(this.gotoWindow, this.buttonGoto);
            if (this.gotoWindow.isVisible()) {
                this.gotoWindow.focusEdit();
                listener.onGotoSearch();
            } else {
                this.gotoWindow.unfocusEdit();
            }
        });
    }

    public void showChat(boolean visible) {
        this.chatWindow.show(visible);
    }

    public void toggleChat() {
        this.showChat(!this.chatWindow.isVisible());
    }

    public boolean isTextFieldFocused() {
        return this.getStage() != null && this.getStage().getKeyboardFocus() instanceof TextField;
    }

    public MessageLogWindow messageLog() {
        return this.messagelogWindow;
    }

    public GotoWindow gotoWindow() {
        return this.gotoWindow;
    }

    public ModifierWindow modifierWindow() {
        return this.modifierWindow;
    }

    public void checkMapMode(String mapMode) {
        Button button = this.mapModeButtons.get(mapMode);
        if (button != null) {
            button.setChecked(true);
        }
    }

    private void toggle(UiWindow window, Button button) {
        boolean visible = !window.isVisible();
        window.setVisible(visible);
        button.setChecked(visible);
    }

    private void close(UiWindow window, Button button) {
        window.setVisible(false);
        button.setChecked(false);
    }

    private void mapMode(Button button, String mapMode) {
        this.mapModes.add(button);
        this.mapModeButtons.put(mapMode, button);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (button.isChecked()) {
                    MenuBar.this.listener.changeMapMode(mapMode);
                }
            }
        });
        button.addListener(new InputListener() {
            @Override
            public boolean mouseMoved(InputEvent event, float x, float y) {
                MenuBar.this.listener.updateHoverTooltip(MenuBar.this.ui.localise(mapMode.toUpperCase()));
                return true;
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                MenuBar.this.listener.hideUiTooltip();
            }
        });
    }
}
