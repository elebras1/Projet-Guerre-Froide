package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiDiplomacySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.IntConsumer;

public class Alignment extends UiWindow {
    public static final int VIEW_ALL = 0;
    public static final int VIEW_LINKS = 1;
    public static final int FILTER_ALL = 0;
    public static final int FILTER_NEIGHBOURS = 1;
    public static final int FILTER_NEUTRAL = 2;
    public static final int FILTER_UNRECOGNISED = 3;
    public static final int FILTER_SOVEREIGN = 4;
    public static final int FILTER_CONTINENT = 10;
    private static final float CONTINENT_START_X = 111f;
    private static final float CONTINENT_STEP_X = 114f;
    private static final float CONTINENT_START_Y = 135f;
    private static final float CONTINENT_STEP_Y = 20f;
    private static final int CONTINENTS_PER_ROW = 3;
    private final Button bigDiplomacyButton;
    private final Label bigDiplomacyButtonText;
    private final Button linksButton;
    private final Label linksButtonText;
    private final Button bigUnButton;
    private final Label bigUnButtonText;
    private final Button neighboursButton;
    private final Button neutralButton;
    private final Button unrecognisedButton;
    private final Button sovereignButton;
    private final Button allButton;
    private final Button[] filterButtons;
    private final Button.ButtonStyle[] normalStyles;
    private final Button.ButtonStyle[] pressedStyles;
    private final int[] filterValues;

    public Alignment(UiBuilder ui, String[] continentNames, IntConsumer onView, IntConsumer onFilter) {
        super(ui, 1120f, 768f);
        Skin diplomacySkin = ui.skin(Skins.UI_DIPLOMACY);
        this.bigDiplomacyButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_TV_DIPLO_TGL, 60f, 17f, UiAnchor.UPPER_LEFT);
        this.bigDiplomacyButtonText = ui.label(this, "DIP_DIPLOMACY", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 88f, 79f, 140f, 32f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.linksButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_TV_FACTION_TGL, 261f, 17f, UiAnchor.UPPER_LEFT);
        this.linksButtonText = ui.label(this, "DIP_LINKS", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 290f, 79f, 140f, 32f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.bigUnButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_TV_UN_TGL, 462f, 17f, UiAnchor.UPPER_LEFT);
        this.bigUnButtonText = ui.label(this, "DIP_UN_SHORT", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 490f, 79f, 140f, 32f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.neighboursButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_CONTINENT_BTN_2_BTN, 450f, 135f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.neighboursButton, "DIP_NEIGHBOURS", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.neutralButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_CONTINENT_BTN, 556f, 135f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.neutralButton, "DIP_NEUTRALS", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.unrecognisedButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_CONTINENT_BTN_2_BTN, 450f, 155f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.unrecognisedButton, "DIP_UNRECOGNISED", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sovereignButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_CONTINENT_BTN, 556f, 155f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sovereignButton, "DIP_SOVEREIGN", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.allButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_CONTINENT_ALL_BTN, 79f, 135f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.allButton, "DIP_ALL", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);

        this.bigUnButton.setDisabled(true);
        this.bigUnButton.setTouchable(Touchable.disabled);
        this.bigUnButtonText.getColor().a = 0.45f;
        ui.onClick(this.bigDiplomacyButton, () -> onView.accept(VIEW_ALL));
        ui.onClick(this.linksButton, () -> onView.accept(VIEW_LINKS));

        int continentCount = continentNames.length;
        this.filterButtons = new Button[5 + continentCount];
        this.filterValues = new int[5 + continentCount];
        this.filterButtons[0] = this.allButton;
        this.filterValues[0] = FILTER_ALL;
        this.filterButtons[1] = this.neighboursButton;
        this.filterValues[1] = FILTER_NEIGHBOURS;
        this.filterButtons[2] = this.neutralButton;
        this.filterValues[2] = FILTER_NEUTRAL;
        this.filterButtons[3] = this.unrecognisedButton;
        this.filterValues[3] = FILTER_UNRECOGNISED;
        this.filterButtons[4] = this.sovereignButton;
        this.filterValues[4] = FILTER_SOVEREIGN;
        for (int c = 0; c < continentCount; c++) {
            float x = CONTINENT_START_X + (c % CONTINENTS_PER_ROW) * CONTINENT_STEP_X;
            float y = CONTINENT_START_Y + (c / CONTINENTS_PER_ROW) * CONTINENT_STEP_Y;
            Button continentButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_CONTINENT_BTN, x, y, UiAnchor.UPPER_LEFT);
            ui.buttonLabel(continentButton, continentNames[c], FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
            this.filterButtons[5 + c] = continentButton;
            this.filterValues[5 + c] = FILTER_CONTINENT + c;
        }
        this.normalStyles = new Button.ButtonStyle[this.filterButtons.length];
        this.pressedStyles = new Button.ButtonStyle[this.filterButtons.length];
        for (int b = 0; b < this.filterButtons.length; b++) {
            Button button = this.filterButtons[b];
            this.normalStyles[b] = button.getStyle();
            this.pressedStyles[b] = new Button.ButtonStyle(this.normalStyles[b]);
            this.pressedStyles[b].up = this.normalStyles[b].down;
            this.pressedStyles[b].over = this.normalStyles[b].down;
            int value = this.filterValues[b];
            ui.onClick(button, () -> onFilter.accept(value));
        }
    }

    public void setView(int view) {
        this.bigDiplomacyButton.setProgrammaticChangeEvents(false);
        this.linksButton.setProgrammaticChangeEvents(false);
        this.bigDiplomacyButton.setChecked(view == VIEW_ALL);
        this.linksButton.setChecked(view == VIEW_LINKS);
    }

    public void setFilter(int filter) {
        for (int b = 0; b < this.filterButtons.length; b++) {
            Button.ButtonStyle style = this.filterValues[b] == filter ? this.pressedStyles[b] : this.normalStyles[b];
            if (this.filterButtons[b].getStyle() != style) {
                this.filterButtons[b].setStyle(style);
            }
        }
    }
}
