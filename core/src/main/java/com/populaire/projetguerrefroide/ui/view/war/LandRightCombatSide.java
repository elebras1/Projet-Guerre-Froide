package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class LandRightCombatSide extends UiWindow {
    private final Label behaviorLabel;
    private final Label committedSummaryLabel;
    private final Label reservesSummaryLabel;
    private final Label combatWidthLabel;
    private final Image committedIcon;
    private final Image reservesIcon;
    private final Image lengthIcon;
    private final UiList<DivisionOption> committed;
    private final Label reservesLabel;
    private final UiList<DivisionOption> reserves;
    private final FlagImage shield;

    public LandRightCombatSide(UiBuilder ui) {
        super(ui, 256f, 320f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin uiSkin = ui.skin(Skins.UI);
        this.behaviorLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 20f, 101f, 189f, 32f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.committedSummaryLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 20f, 127f, 189f, 32f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.reservesSummaryLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 22f, 153f, 189f, 32f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.combatWidthLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 80f, 97f, 160f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.committedIcon = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_ICON_BATTLE_MP, 68f, 123f, UiAnchor.UPPER_LEFT);
        this.reservesIcon = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_ICON_BATTLE_RESERVE, 61f, 149f, UiAnchor.UPPER_LEFT);
        this.lengthIcon = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_ICON_BATTLE_LENGTH, 61f, 97f, UiAnchor.UPPER_LEFT);
        this.committed = ui.list(this, 18f, 182f, 181f, 239f, UiAnchor.UPPER_LEFT, 1f, 0f, 0f, DivisionOption::new);
        this.reservesLabel = ui.label(this, "WAR_BATTLE_SECOND_LINE", FontsSkin.Styles.Label.JOCKEY_14, 35f, 431f, 160f, 32f, Align.top, UiAnchor.UPPER_LEFT);
        this.reserves = ui.list(this, 18f, 455f, 181f, 123f, UiAnchor.UPPER_LEFT, 1f, 0f, 0f, DivisionOption::new);
        this.shield = ui.flag(this, uiSkin, UiSkin.Drawables.FLAG_ALPHA, UiSkin.Drawables.FLAG_OVERLAY, 114f, -66f, UiAnchor.UPPER_LEFT);
    }

    public void setSide(TextureRegion flag, CharSequence country, CharSequence dice, CharSequence engaged, CharSequence reserves) {
        this.shield.setFlag(flag);
        this.behaviorLabel.setText(country);
        this.combatWidthLabel.setText(dice);
        this.committedSummaryLabel.setText(engaged);
        this.reservesSummaryLabel.setText(reserves);
    }

    public UiList<DivisionOption> committed() {
        return this.committed;
    }

    public UiList<DivisionOption> reserves() {
        return this.reserves;
    }
}
