package com.populaire.projetguerrefroide.ui.view.mission;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMissionSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class AlliedMissionWindow extends UiWindow {
    private final Image background;
    private final UiList<AlliedMissionItem> alliedItemsList;
    private final Label countryName;
    private final Label currentlyAvailable;
    private final Label currentlyAssigned;
    private final Button cancelAll;
    private final Label cancelAllLabel;
    private final Button start;
    private final Label startMissionLabel;
    private final Button finish;
    private final Label finishLabel;
    private final Button selectAll;
    private final Label selectAllLabel;

    public AlliedMissionWindow(UiBuilder ui) {
        super(ui, 350f, 250f);
        Skin missionSkin = ui.skin(Skins.UI_MISSION);
        this.background = ui.image(this, missionSkin, UiMissionSkin.Drawables.MISSION_MAPMODE_BG, -130f, 40f, UiAnchor.UPPER_LEFT);
        this.alliedItemsList = ui.list(this, -110f, 96f, 260f, 100f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, AlliedMissionItem::new);
        this.countryName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, -110f, 62f, 55f, 50f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.currentlyAvailable = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 85f, 62f, 80f, 50f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.currentlyAssigned = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, -18f, 62f, 80f, 50f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.cancelAll = ui.button(this, missionSkin, UiMissionSkin.Styles.Button.MISSIONMAP_BUTTON_BTN, 177f, 55f, UiAnchor.UPPER_LEFT);
        this.cancelAllLabel = ui.label(this, "CANCEL_ALL_MISSION", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 106f, 60f, 250f, 32f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.start = ui.button(this, missionSkin, UiMissionSkin.Styles.Button.MISSIONMAP_BUTTON_BTN, 177f, 90f, UiAnchor.UPPER_LEFT);
        this.startMissionLabel = ui.label(this, "START_MISSION", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 106f, 95f, 250f, 32f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.finish = ui.button(this, missionSkin, UiMissionSkin.Styles.Button.MISSIONMAP_BUTTON_BTN, 177f, 125f, UiAnchor.UPPER_LEFT);
        this.finishLabel = ui.label(this, "DONE_MISSION", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 106f, 130f, 250f, 32f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.selectAll = ui.button(this, missionSkin, UiMissionSkin.Styles.Button.MISSIONMAP_BUTTON_BTN, 177f, 160f, UiAnchor.UPPER_LEFT);
        this.selectAllLabel = ui.label(this, "SELECT_ALL_MISSION", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 106f, 165f, 250f, 32f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
    }
}
