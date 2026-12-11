package com.populaire.projetguerrefroide.ui.view.mainmenu;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMainmenuIgSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMainmenuSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class MainMenuPanel extends UiWindow {
    private final Image frontendMainmenuBackground;
    private final Button singlePlayerButton;
    private final Label singlePlayerLabel;
    private final Button multiPlayerButton;
    private final Label multiPlayerLabel;
    private final Button settingsButton;
    private final Label settingsLabel;
    private final Button tutorialButton;
    private final Label tutorialLabel;
    private final Button creditsButton;
    private final Label creditsLabel;
    private final Button exitButton;
    private final Label exitLabel;
    private final Button nudgeButton;
    private final Button projectPageButton;
    private final Label projectPageLabel;

    public MainMenuPanel(UiBuilder ui, MainMenu menu) {
        super(ui, 1024f, 768f);
        Skin mainMenuSkin = ui.skin(Skins.UI_MAINMENU);
        Skin ingameSkin = ui.skin(Skins.UI_MAINMENU_IG);
        this.frontendMainmenuBackground = ui.image(this, mainMenuSkin, UiMainmenuSkin.Drawables.FRONTEND_MAINMENU_BG, -185f, -321f, UiAnchor.CENTER);
        this.singlePlayerButton = ui.button(this, mainMenuSkin, UiMainmenuSkin.Styles.Button.FRONTEND_BIG_BTN, -133f, -183f, UiAnchor.CENTER);
        this.singlePlayerLabel = ui.buttonLabel(this.singlePlayerButton, "SINGLEPLAYER", FontsSkin.Styles.Label.JOCKEY_24_GLOW_BLUE);
        this.multiPlayerButton = ui.button(this, mainMenuSkin, UiMainmenuSkin.Styles.Button.FRONTEND_BIG_BTN, -133f, -102f, UiAnchor.CENTER);
        this.multiPlayerLabel = ui.buttonLabel(this.multiPlayerButton, "MULTIPLAYER", FontsSkin.Styles.Label.JOCKEY_24_GLOW_BLUE);
        this.settingsButton = ui.button(this, mainMenuSkin, UiMainmenuSkin.Styles.Button.FRONTEND_SMALL_BTN, -133f, -26f, UiAnchor.CENTER);
        this.settingsLabel = ui.buttonLabel(this.settingsButton, "OPTIONS", FontsSkin.Styles.Label.JOCKEY_20_GLOW_BLUE);
        this.tutorialButton = ui.button(this, mainMenuSkin, UiMainmenuSkin.Styles.Button.FRONTEND_SMALL_BTN, -133f, 16f, UiAnchor.CENTER);
        this.tutorialLabel = ui.buttonLabel(this.tutorialButton, "TUTORIAL", FontsSkin.Styles.Label.JOCKEY_20_GLOW_BLUE);
        this.creditsButton = ui.button(this, mainMenuSkin, UiMainmenuSkin.Styles.Button.FRONTEND_SMALL_BTN, -133f, 58f, UiAnchor.CENTER);
        this.creditsLabel = ui.buttonLabel(this.creditsButton, "CREDITS", FontsSkin.Styles.Label.JOCKEY_20_GLOW_BLUE);
        this.exitButton = ui.button(this, mainMenuSkin, UiMainmenuSkin.Styles.Button.FRONTEND_EXIT_BTN, -133f, 157f, UiAnchor.CENTER);
        this.exitLabel = ui.buttonLabel(this.exitButton, "EXIT", FontsSkin.Styles.Label.JOCKEY_24_GLOW_RED);
        this.nudgeButton = ui.button(this, mainMenuSkin, UiMainmenuSkin.Styles.Button.FRONTEND_BIG_BTN, 210f, 75f, UiAnchor.CENTER);
        ui.buttonLabel(this.nudgeButton, "Nudge", FontsSkin.Styles.Label.JOCKEY_24_GLOW_BLUE);
        this.nudgeButton.setVisible(false);
        this.projectPageButton = ui.button(this, ingameSkin, UiMainmenuIgSkin.Styles.Button.SETTINGS_OK_BTN, 219f, 200f, UiAnchor.CENTER);
        this.projectPageLabel = ui.buttonLabel(this.projectPageButton, "PROJECT_PAGE", FontsSkin.Styles.Label.JOCKEY_20_GLOW_BLUE);
        ui.onClick(this.singlePlayerButton, menu::onSinglePlayerClicked);
        ui.onClick(this.multiPlayerButton, menu::showMultiplayerMenu);
        ui.onClick(this.settingsButton, menu::showSettings);
        ui.onClick(this.tutorialButton, menu::showTutorial);
        ui.onClick(this.creditsButton, menu::showCredits);
        ui.onClick(this.exitButton, menu::onExitClicked);
        ui.onClick(this.projectPageButton, menu::onProjectPageClicked);
    }
}
