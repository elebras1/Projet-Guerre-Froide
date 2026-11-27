package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiPoliticsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class PoliticalLegendItem extends UiWindow {
    private final Image ideologyCircleBg;
    private final Image legendColor;
    private final Image ideologyCircleOverlay;
    private final Image electedCrown;
    private final Image popularStar;
    private final Label title;
    private final Label share;
    private final Label percent;
    private final Button supportParty;
    private final Button outlawParty;

    public PoliticalLegendItem(UiBuilder ui) {
        super(ui, 210f, 24f);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.ideologyCircleBg = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.IDEOLOGY_CIRCLE_BG, 0f, -3f, UiAnchor.UPPER_LEFT);
        this.legendColor = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.LEGEND_ICON, 0f, -3f, UiAnchor.UPPER_LEFT);
        this.ideologyCircleOverlay = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.IDEOLOGY_CIRCLE_OVERLAY, 0f, -3f, UiAnchor.UPPER_LEFT);
        this.electedCrown = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.ELECTED_CROWN, 2f, 0f, UiAnchor.UPPER_LEFT);
        this.popularStar = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.POPULAR_STAR, 7f, 4f, UiAnchor.UPPER_LEFT);
        this.title = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 31f, 2f, 124f, 20f, Align.left, UiAnchor.UPPER_LEFT);
        this.title.setEllipsis(true);
        this.share = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 159f, 2f, 20f, 20f, Align.center, UiAnchor.UPPER_LEFT);
        this.percent = ui.label(this, "%", FontsSkin.Styles.Label.ARIAL12, 183f, 2f, 21f, 20f, Align.center, UiAnchor.UPPER_LEFT);
        this.supportParty = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.PARTY_PLUS_BTN, 159f, 2f, UiAnchor.UPPER_LEFT);
        this.outlawParty = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.PARTY_BAN_BTN, 182f, 2f, UiAnchor.UPPER_LEFT);
        this.supportParty.setVisible(false);
        this.outlawParty.setVisible(false);
    }

    public void setIdeology(int color, CharSequence title, CharSequence share, boolean ruling, boolean popular) {
        this.legendColor.getColor().set(color);
        this.title.setText(title);
        this.share.setText(share);
        this.electedCrown.setVisible(ruling);
        this.popularStar.setVisible(popular);
    }
}
