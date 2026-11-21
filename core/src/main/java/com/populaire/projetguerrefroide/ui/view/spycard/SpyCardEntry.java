package com.populaire.projetguerrefroide.ui.view.spycard;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.OverlappingBox;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class SpyCardEntry extends UiWindow {
    private final Image cardPlate;
    private final Label spyCallsign;
    private final Label spyCodenumber;
    private final Image iconRank;
    private final FlagImage countryFlag;
    private final FlagImage countryTargetFlag;
    private final Image photoCorner;
    private final Image spyphoto;
    private final OverlappingBox skillBox;
    private final Label spyname;
    private final Label spybirthLabel;
    private final Label spynatLabel;
    private final Label spybirth;
    private final Label spyrank;
    private final Label spyrankLabel;
    private final Label spygenderLabel;
    private final Label spygender;
    private final Label spysignatureLabel;
    private final Label spysignature;
    private final Button disbandButton;
    private final Label spyActionsLabel;
    private final Label spyMissiontypeLabel;
    private final Image actionIconCost;
    private final Image actionIconChance;
    private final UiList<SpyActionEntry> spyactionList;

    public SpyCardEntry(UiBuilder ui) {
        super(ui, 260f, 402f);
        Skin spycardSkin = ui.skin(Skins.UI_SPYCARD);
        Skin uiSkin = ui.skin(Skins.UI);
        this.cardPlate = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.BG_SPYCARD, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.spyCallsign = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 80f, 12f, 162f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.spyCodenumber = ui.label(this, "", FontsSkin.Styles.Label.DANGER_14, 79f, 54f, 162f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.iconRank = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.SPY_RANK, 110f, 7f, UiAnchor.UPPER_LEFT);
        this.countryFlag = ui.flag(this, uiSkin, UiSkin.Drawables.SMALL_FLAG_MASK, UiSkin.Drawables.SMALL_FLAG_OVERLAY, 195f, 97f, UiAnchor.UPPER_LEFT);
        this.countryTargetFlag = ui.flag(this, uiSkin, UiSkin.Drawables.SMALL_FLAG_MASK, UiSkin.Drawables.SMALL_FLAG_OVERLAY, 225f, 97f, UiAnchor.UPPER_LEFT);
        this.photoCorner = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.SPYCARD_CORNER, 16f, 26f, UiAnchor.UPPER_LEFT);
        this.spyphoto = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.SPY_PHOTO_EMPTY, 20f, 36f, UiAnchor.UPPER_LEFT);
        this.skillBox = ui.overlappingBox(this, 14f, 108f, 64f, 34f, 1f, false, UiAnchor.UPPER_LEFT);
        this.spyname = ui.label(this, "", FontsSkin.Styles.Label.DANGER_14, 105f, 35f, 140f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spybirthLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 108f, 78f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spynatLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 108f, 97f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spybirth = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 194f, 78f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spyrank = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 154f, 115f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spyrankLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 108f, 115f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spygenderLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 187f, 115f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spygender = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 216f, 115f, 240f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spysignatureLabel = ui.label(this, "", FontsSkin.Styles.Label.SIGNATURE_28_BLACK, 30f, 140f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.spysignature = ui.label(this, "", FontsSkin.Styles.Label.SIGNATURE_28_BLACK, -23f, 132f, 240f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.disbandButton = ui.button(this, spycardSkin, UiSpycardSkin.Styles.Button.SPYCARD_DISBAND_BUTTON_BTN, 234f, 138f, UiAnchor.UPPER_LEFT);
        this.spyActionsLabel = ui.label(this, "ACTIONS", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 12f, 175f, 246f, 64f, Align.top, UiAnchor.UPPER_LEFT);
        this.spyMissiontypeLabel = ui.label(this, "spy_action_label", FontsSkin.Styles.Label.DANGER_14, 32f, 204f, 240f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.actionIconCost = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.SPY_ACTION_COST, 193f, 204f, UiAnchor.UPPER_LEFT);
        this.actionIconChance = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.SPY_ACTION_CHANCE, 225f, 204f, UiAnchor.UPPER_LEFT);
        this.spyactionList = ui.list(this, 28f, 224f, 219f, 96f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, SpyActionEntry::new);
    }
}
