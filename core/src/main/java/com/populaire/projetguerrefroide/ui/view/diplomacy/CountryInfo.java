package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiDiplomacySkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNewgameSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiScrollbarsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class CountryInfo extends UiWindow {
    private static final float RELATION_BAR_WIDTH = 267f;
    private final Label labelNation;
    private final Label rulerValue;
    private final Image ideologyCircleBg;
    private final Image legendColor;
    private final Image ideologyCircleOverlay;
    private final Label labelRelation;
    private final Label labelRelationValue;
    private final Label labelInfluence;
    private final Label labelInfluenceValue;
    private final Label labelAllies;
    private final Label labelAlliesValue;
    private final Label labelNeutrality;
    private final Label labelNeutralityValue;
    private final Label labelOurNeutrality;
    private final Label labelOurNeutralityValue;
    private final Label labelStatus;
    private final Label labelStatusValue;
    private final FlagImage overlordFlag;
    private final Image relationBar;
    private final Image relationBarOverlay;
    private final Label relationBarValue;
    private final FlagImage countryFlag;
    private final Image factionSymbolIcon;
    private final UiList<DiploStatusEntry> diplostatusList;
    private final RelationListWindow relationListWindow;
    private final Button toggleDiploviewButton;
    private final Label.LabelStyle valueStyle;
    private final Label.LabelStyle negativeValueStyle;
    private boolean showingRelations;

    public CountryInfo(UiBuilder ui) {
        super(ui, 500f, 320f);
        Skin diplomacySkin = ui.skin(Skins.UI_DIPLOMACY);
        Skin uiSkin = ui.skin(Skins.UI);
        Skin newGameSkin = ui.skin(Skins.UI_NEWGAME);
        this.labelNation = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_BLACK, 135f, 14f, 256f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.rulerValue = ui.label(this, "party", FontsSkin.Styles.Label.JOCKEY_14, 178f, 57f, 180f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.ideologyCircleBg = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLO_IDEOLOGY_CIRCLE_BG, 354f, 53f, UiAnchor.UPPER_LEFT);
        this.legendColor = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLO_LEGEND_ICON, 354f, 53f, UiAnchor.UPPER_LEFT);
        this.ideologyCircleOverlay = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLO_IDEOLOGY_CIRCLE_OVERLAY, 354f, 53f, UiAnchor.UPPER_LEFT);
        this.labelRelation = ui.label(this, "DIP_CURRENT_RELATION", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 43f, 101f, 160f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelRelationValue = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 90f, 102f, 100f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelInfluence = ui.label(this, "DIP_OUR_INFLUENCE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 43f, 117f, 160f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelInfluenceValue = ui.label(this, "0", FontsSkin.Styles.Label.COURIER_NEW12, 90f, 118f, 100f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelAllies = ui.label(this, "DIP_ALLY_COUNT", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 43f, 133f, 160f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelAlliesValue = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 90f, 134f, 100f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelNeutrality = ui.label(this, "DIP_NEUTRALITY", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 43f, 150f, 160f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelNeutralityValue = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 90f, 150f, 100f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelOurNeutrality = ui.label(this, "DIP_OUR_NEUTRALITY", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 43f, 166f, 160f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelOurNeutralityValue = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 90f, 166f, 100f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelStatus = ui.label(this, "DIP_STATUS", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 43f, 181f, 160f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.labelStatusValue = ui.label(this, "", FontsSkin.Styles.Label.COURIER_NEW12, 70f, 182f, 100f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.overlordFlag = ui.flag(this, uiSkin, UiSkin.Drawables.SMALL_FLAG_MASK, UiSkin.Drawables.SMALL_FLAG_OVERLAY, 172f, 185f, UiAnchor.UPPER_LEFT);
        this.relationBar = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.SURRENDER_PROGRESS, 105f, 37f, UiAnchor.UPPER_LEFT);
        this.relationBarOverlay = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLOMACY_BAR_OVERLAY, 105f, 37f, UiAnchor.UPPER_LEFT);
        this.relationBarValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16_DARK, 185f, 35f, 100f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.countryFlag = ui.flag(this, uiSkin, UiSkin.Drawables.FLAG_ALPHA2, UiSkin.Drawables.FLAG_OVERLAY, 27f, 5f, UiAnchor.UPPER_LEFT);
        this.factionSymbolIcon = ui.image(this, newGameSkin, UiNewgameSkin.Drawables.ICON_FACTION_NONALIGNED, 333f, -1f, UiAnchor.UPPER_LEFT);
        this.diplostatusList = ui.list(this, UiScrollbarsSkin.Styles.Scrollpane.SHORT, 44f, 224f, 140f, 140f, UiAnchor.UPPER_LEFT, 2f, 4f, 4f, DiploStatusEntry::new);
        this.relationListWindow = ui.add(this, new RelationListWindow(ui), 42f, 186f, UiAnchor.UPPER_LEFT);
        this.relationListWindow.setVisible(false);
        this.toggleDiploviewButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.TOGGLEBUTTON_BTN, 164f, 208f, UiAnchor.UPPER_LEFT);
        this.factionSymbolIcon.setVisible(false);
        this.rulerValue.setEllipsis(true);
        this.labelNation.setEllipsis(true);
        this.valueStyle = this.labelRelationValue.getStyle();
        this.negativeValueStyle = ui.font(FontsSkin.Styles.Label.COURIER_NEW12_RED);
        ui.onClick(this.toggleDiploviewButton, this::toggleView);
    }

    private void toggleView() {
        this.showingRelations = !this.showingRelations;
        this.diplostatusList.setVisible(!this.showingRelations);
        this.relationListWindow.setVisible(this.showingRelations);
    }

    public UiList<DiploStatusEntry> statusList() {
        return this.diplostatusList;
    }

    public RelationListWindow relationListWindow() {
        return this.relationListWindow;
    }

    public Label.LabelStyle valueStyle(boolean negative) {
        return negative ? this.negativeValueStyle : this.valueStyle;
    }

    public void setCountry(TextureRegion flag, CharSequence name, CharSequence ruler, int ideologyColor) {
        this.countryFlag.setFlag(flag);
        this.labelNation.setText(name);
        this.rulerValue.setText(ruler);
        this.legendColor.setVisible(ideologyColor != 0);
        this.legendColor.getColor().set(ideologyColor);
    }

    public void setRelation(int relation, float fraction, CharSequence text) {
        Label.LabelStyle style = this.valueStyle(relation < 0);
        if (this.labelRelationValue.getStyle() != style) {
            this.labelRelationValue.setStyle(style);
        }
        this.labelRelationValue.setText(text);
        this.relationBarValue.setText(text);
        this.relationBar.setWidth(RELATION_BAR_WIDTH * fraction);
        this.relationBar.setVisible(fraction > 0f);
    }

    public void setValues(CharSequence influence, CharSequence allies, CharSequence neutrality, CharSequence ourNeutrality, CharSequence status, TextureRegion overlordFlag) {
        this.labelInfluenceValue.setText(influence);
        this.labelAlliesValue.setText(allies);
        this.labelNeutralityValue.setText(neutrality);
        this.labelOurNeutralityValue.setText(ourNeutrality);
        this.labelStatusValue.setText(status);
        this.overlordFlag.setVisible(overlordFlag != null);
        if (overlordFlag != null) {
            this.overlordFlag.setFlag(overlordFlag);
        }
    }
}
