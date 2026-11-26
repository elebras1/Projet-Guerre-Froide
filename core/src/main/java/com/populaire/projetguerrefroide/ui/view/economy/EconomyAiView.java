package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.StateFinances;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class EconomyAiView extends UiWindow {
    private final Image bgAi;
    private final Label infraOptions;
    private final Label publicFinances;
    private final Label stateFund;
    private final Label privateFund;
    private final Label workersFund;
    private final Label constructionSites;
    private final Label publicDebt;
    private final Label inflation;
    private final Button factoriesOptionCheck;
    private final Button specialOptionCheck;
    private final Button nuclearOptionCheck;
    private final Button upgradeOptionCheck;
    private final Button unitOptionCheck;
    private final Button installationOptionCheck;
    private final Label treasury;
    private final Label treasuryValue;
    private final UiList<AiBuildingEntry> sitesListbox;
    private final Label stateFundValue;
    private final Label privateFundValue;
    private final Label workersFundValue;
    private final Label constructionSitesValue;
    private final Label publicDebtValue;
    private final Label inflationValue;
    private final TextFormat textFormat;
    private final CharArray text;

    public EconomyAiView(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat) {
        super(ui, 300f, 400f);
        this.textFormat = textFormat;
        this.text = new CharArray(32);
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.bgAi = ui.image(this, economySkin, UiEconomySkin.Drawables.BG_ECO_AI, 15f, 43f, UiAnchor.UPPER_LEFT);
        this.infraOptions = ui.label(this, "INVESTMENTS_LABEL", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 32f, 45f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.publicFinances = ui.label(this, "PUBLIC_FINANCES", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 32f, 195f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.stateFund = ui.label(this, "INVESTMENT_STATE_FUND", FontsSkin.Styles.Label.JOCKEY_14_DARK, 38f, 75f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.privateFund = ui.label(this, "INVESTMENT_PRIVATE_FUND", FontsSkin.Styles.Label.JOCKEY_14_DARK, 38f, 104f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.workersFund = ui.label(this, "INVESTMENT_WORKERS_FUND", FontsSkin.Styles.Label.JOCKEY_14_DARK, 38f, 133f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.constructionSites = ui.label(this, "CONSTRUCTION_SITES", FontsSkin.Styles.Label.JOCKEY_14_DARK, 38f, 162f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.publicDebt = ui.label(this, "PUBLIC_DEBT", FontsSkin.Styles.Label.JOCKEY_14_DARK, 38f, 225f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.inflation = ui.label(this, "INFLATION", FontsSkin.Styles.Label.JOCKEY_14_DARK, 38f, 254f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.factoriesOptionCheck = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AIKNOB_TGL, 209f, 66f, UiAnchor.UPPER_LEFT);
        this.specialOptionCheck = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AIKNOB_TGL, 209f, 95f, UiAnchor.UPPER_LEFT);
        this.nuclearOptionCheck = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AIKNOB_TGL, 209f, 124f, UiAnchor.UPPER_LEFT);
        this.upgradeOptionCheck = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AIKNOB_TGL, 209f, 153f, UiAnchor.UPPER_LEFT);
        this.unitOptionCheck = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AIKNOB_TGL, 209f, 216f, UiAnchor.UPPER_LEFT);
        this.installationOptionCheck = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AIKNOB_TGL, 209f, 245f, UiAnchor.UPPER_LEFT);
        this.treasury = ui.label(this, "TREASURY", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 32f, 287f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.treasuryValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16, -40f, 287f, 300f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.sitesListbox = ui.list(this, 32f, 330f, 225f, 300f, UiAnchor.UPPER_LEFT, 15f, 0f, 0f, rowUi -> new AiBuildingEntry(rowUi, uiCatalog));
        this.factoriesOptionCheck.setVisible(false);
        this.specialOptionCheck.setVisible(false);
        this.nuclearOptionCheck.setVisible(false);
        this.upgradeOptionCheck.setVisible(false);
        this.unitOptionCheck.setVisible(false);
        this.installationOptionCheck.setVisible(false);
        this.stateFundValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 120f, 75f, 100f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.privateFundValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 120f, 104f, 100f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.workersFundValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 120f, 133f, 100f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.constructionSitesValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 120f, 162f, 100f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.publicDebtValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 120f, 225f, 100f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.inflationValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 120f, 254f, 100f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
    }

    void bind(StateFinances finances) {
        this.stateFundValue.setText(this.textFormat.compact(this.text, Math.round(finances.stateFund())));
        this.privateFundValue.setText(this.textFormat.compact(this.text, Math.round(finances.privateFund())));
        this.workersFundValue.setText(this.textFormat.compact(this.text, Math.round(finances.workersFund())));
        this.text.clear();
        this.constructionSitesValue.setText(this.text.append(finances.siteCount()));
        this.publicDebtValue.setText(this.textFormat.compact(this.text, Math.round(finances.publicDebt())));
        this.inflationValue.setText(this.textFormat.fixed(this.text, finances.inflation() * 100.0, 1).append('%'));
        this.treasuryValue.setText(this.textFormat.compact(this.text, Math.round(finances.treasury())));
        int siteCount = finances.siteCount();
        this.sitesListbox.setRowCount(siteCount);
        for (int site = 0; site < siteCount; site++) {
            this.sitesListbox.row(site).bind(finances.siteType(site), finances.siteRegion(site));
        }
    }
}
