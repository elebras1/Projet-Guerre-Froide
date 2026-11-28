package com.populaire.projetguerrefroide.ui.view.lobby;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNewgameSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class LobbyOptions extends UiWindow {
    private static final String[] EVENT_PREFERENCE_KEYS = {
        "EVENT_PREFERENCE_HISTORICAL", "EVENT_PREFERENCE_PLAUSIBLE", "EVENT_PREFERENCE_FREE"};
    private final Image frontendOptionsBg;
    private final Image frontendOptionsBgEnd;
    private final Label optiontext;
    private final Label eventPreferenceLabel;
    private final Label eventPreferenceValue;
    private final Button eventPreferencePrev;
    private final Button eventPreferenceNext;
    private int eventPreference;

    public LobbyOptions(UiBuilder ui) {
        super(ui, 500f, 260f);
        Skin newGameSkin = ui.skin(Skins.UI_NEWGAME);
        this.frontendOptionsBg = ui.regionImage(this, newGameSkin, UiNewgameSkin.Drawables.OPTIONS_BG, 0, 0, 282, 91, 7f, 9f, UiAnchor.UPPER_LEFT);
        this.frontendOptionsBgEnd = ui.regionImage(this, newGameSkin, UiNewgameSkin.Drawables.OPTIONS_BG, 0, 318, 282, 18, 7f, 100f, UiAnchor.UPPER_LEFT);
        this.optiontext = ui.label(this, "OPTIONS", FontsSkin.Styles.Label.JOCKEY_24, 20f, 32f, 256f, 20f, Align.center, UiAnchor.UPPER_LEFT);
        this.eventPreferenceLabel = ui.label(this, "AI_EVENT_PREFERENCE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 23f, 64f, 250f, 20f, Align.center, UiAnchor.UPPER_LEFT);
        this.eventPreferenceValue = ui.label(this, EVENT_PREFERENCE_KEYS[0], FontsSkin.Styles.Label.JOCKEY_14, 23f, 89f, 250f, 20f, Align.center, UiAnchor.UPPER_LEFT);
        this.eventPreferencePrev = ui.button(this, newGameSkin, UiNewgameSkin.Styles.Button.ARROW_LEFT_BTN, 38f, 65f, UiAnchor.UPPER_LEFT);
        this.eventPreferenceNext = ui.button(this, newGameSkin, UiNewgameSkin.Styles.Button.ARROW_RIGHT_BTN, 237f, 65f, UiAnchor.UPPER_LEFT);
        ui.onClick(this.eventPreferencePrev, () -> this.cycleEventPreference(-1));
        ui.onClick(this.eventPreferenceNext, () -> this.cycleEventPreference(1));
    }

    public int eventPreference() {
        return this.eventPreference;
    }

    private void cycleEventPreference(int direction) {
        this.eventPreference = Math.floorMod(this.eventPreference + direction, EVENT_PREFERENCE_KEYS.length);
        this.eventPreferenceValue.setText(this.ui.localise(EVENT_PREFERENCE_KEYS[this.eventPreference]));
    }
}
