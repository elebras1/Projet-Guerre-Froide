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
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.OverlappingBox;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DiplomaticCountryEntry extends UiWindow {
    public static final int MAX_ALLY_FLAGS = 8;
    private final Button countryButton;
    private final Label name;
    private final Label relation;
    private final OverlappingBox agreementsBox;
    private final OverlappingBox organisationsBox;
    private final OverlappingBox membersBox;
    private final Label neutrality;
    private final FlagImage countryIcon;
    private final Image allianceIcon;
    private final Image ourAccessIcon;
    private final Image theirAccessIcon;
    private final FlagImage[] allyFlags = new FlagImage[MAX_ALLY_FLAGS];
    private final Label.LabelStyle positiveStyle;
    private final Label.LabelStyle negativeStyle;
    private Runnable onSelect;

    public DiplomaticCountryEntry(UiBuilder ui) {
        super(ui, 528f, 32f);
        Skin diplomacySkin = ui.skin(Skins.UI_DIPLOMACY);
        Skin uiSkin = ui.skin(Skins.UI);
        this.countryButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_TILE_DIPLO_TGL, -23f, 1f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 1f, 11f, 95f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.relation = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 103f, 11f, 58f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.agreementsBox = ui.overlappingBox(this, 140f, 12f, 130f, 32f, 1f, false, UiAnchor.UPPER_LEFT);
        this.organisationsBox = ui.overlappingBox(this, 299f, 10f, 92f, 16f, 1f, false, UiAnchor.UPPER_LEFT);
        this.membersBox = ui.overlappingBox(this, 397f, 10f, 124f, 16f, 1f, false, UiAnchor.UPPER_LEFT);
        this.neutrality = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 526f, 11f, 56f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.countryIcon = ui.flag(this, uiSkin, UiSkin.Drawables.MINIMASK, UiSkin.Drawables.MINISHIELD, -32f, 2f, UiAnchor.UPPER_LEFT);
        this.name.setEllipsis(true);
        this.allianceIcon = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLOMACY_ICON_ALLIANCE, 168f, 8f, UiAnchor.UPPER_LEFT);
        this.ourAccessIcon = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLOMACY_ICON_MILITARY_ACCESS_THEM, 202f, 7f, UiAnchor.UPPER_LEFT);
        this.theirAccessIcon = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLOMACY_ICON_MILITARY_ACCESS_US, 250f, 7f, UiAnchor.UPPER_LEFT);
        this.agreementsBox.setVisible(false);
        this.organisationsBox.setVisible(false);
        for (int a = 0; a < MAX_ALLY_FLAGS; a++) {
            this.allyFlags[a] = new FlagImage(uiSkin.getRegion(UiSkin.Drawables.SMALL_FLAG_OVERLAY), uiSkin.getRegion(UiSkin.Drawables.SMALL_FLAG_MASK));
        }
        this.positiveStyle = this.relation.getStyle();
        this.negativeStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_GLOW_RED);
        ui.onClick(this.countryButton, () -> {
            if (this.onSelect != null) {
                this.onSelect.run();
            }
        });
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }

    public void setCountry(TextureRegion flag, CharSequence name, CharSequence relation, boolean negative, CharSequence neutrality, boolean selected) {
        this.countryIcon.setFlag(flag);
        this.name.setText(name);
        Label.LabelStyle style = negative ? this.negativeStyle : this.positiveStyle;
        if (this.relation.getStyle() != style) {
            this.relation.setStyle(style);
        }
        this.relation.setText(relation);
        this.neutrality.setText(neutrality);
        this.countryButton.setProgrammaticChangeEvents(false);
        this.countryButton.setChecked(selected);
    }

    public void setAgreements(boolean allied, boolean ourAccess, boolean theirAccess) {
        this.allianceIcon.setVisible(allied);
        this.ourAccessIcon.setVisible(ourAccess);
        this.theirAccessIcon.setVisible(theirAccess);
    }

    public void clearAllies() {
        this.membersBox.clearChildren();
    }

    public void addAlly(int position, TextureRegion flag) {
        FlagImage allyFlag = this.allyFlags[position];
        allyFlag.setFlag(flag);
        this.membersBox.addActor(allyFlag);
    }
}
