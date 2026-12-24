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

import static com.populaire.projetguerrefroide.simulation.Constants.PLAN_MAXIMUM_MODERNIZATION;
import static com.populaire.projetguerrefroide.simulation.Constants.PLAN_MODERNIZATION_STEP;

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
    private final Label industry;
    private final Label industryValue;
    private final Label machines;
    private final Label machinesValue;
    private final Label limit;
    private final Label limitValue;
    private final Label modernization;
    private final Label modernizationValue;
    private final Label modernizationEffect;
    private final Label modernizationCost;
    private final Label modernizationCostValue;
    private final Label modernizationPace;
    private final Label modernizationPaceValue;
    private final Button modernizationLess;
    private final Button modernizationMore;
    private final String effectNow;
    private final String effectLater;
    private float planModernization;
    private final TextFormat textFormat;
    private final CharArray text;

    public EconomyAiView(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyPanelListener listener) {
        super(ui, 300f, 400f);
        this.textFormat = textFormat;
        this.text = new CharArray(64);
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.bgAi = ui.image(this, economySkin, UiEconomySkin.Drawables.BG_ECO_AI, 15f, 43f, UiAnchor.UPPER_LEFT);
        this.infraOptions = ui.label(this, "INVESTMENTS_LABEL", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 29f, 45f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.publicFinances = ui.label(this, "PUBLIC_FINANCES", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 29f, 195f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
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
        this.treasury = ui.label(this, "TREASURY", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 29f, 287f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.treasuryValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16, -49f, 287f, 300f, 64f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.sitesListbox = ui.list(this, 32f, 478f, 225f, 152f, UiAnchor.UPPER_LEFT, 4f, 0f, 0f, rowUi -> new AiBuildingEntry(rowUi, uiCatalog));
        this.sitesListbox.setScrollingDisabled(true, false);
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
        this.industry = ui.label(this, "INDUSTRY_POTENTIAL", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 32f, 318f, 170f, 24f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.industryValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16, 151f, 318f, 100f, 24f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.machines = ui.label(this, "INDUSTRY_MACHINES", FontsSkin.Styles.Label.JOCKEY_14, 32f, 342f, 120f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.machinesValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 111f, 342f, 140f, 20f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.limit = ui.label(this, "INDUSTRY_LIMIT", FontsSkin.Styles.Label.JOCKEY_14, 32f, 362f, 120f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.limitValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 91f, 362f, 160f, 20f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.modernization = ui.label(this, "PLAN_MODERNIZATION", FontsSkin.Styles.Label.JOCKEY_14_YELLOW, 32f, 388f, 150f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.modernizationValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_YELLOW, 194f, 388f, 44f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.modernizationLess = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_TRIANGLE_LEFT_BTN, 180f, 386f, UiAnchor.UPPER_LEFT);
        this.modernizationMore = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_TRIANGLE_RIGHT_BTN, 240f, 386f, UiAnchor.UPPER_LEFT);
        this.modernizationEffect = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 32f, 410f, 220f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.modernizationCost = ui.label(this, "PLAN_MODERNIZATION_COST", FontsSkin.Styles.Label.JOCKEY_14, 32f, 430f, 170f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.modernizationCostValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 151f, 430f, 100f, 20f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.modernizationPace = ui.label(this, "PLAN_MODERNIZATION_PACE", FontsSkin.Styles.Label.JOCKEY_14, 32f, 450f, 170f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.modernizationPaceValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 151f, 450f, 100f, 20f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.explain(listener, this.stateFund, "TIP_STATE_FUND");
        this.explain(listener, this.privateFund, "TIP_PRIVATE_FUND");
        this.explain(listener, this.workersFund, "TIP_WORKERS_FUND");
        this.explain(listener, this.constructionSites, "TIP_SITES");
        this.explain(listener, this.publicDebt, "TIP_DEBT");
        this.explain(listener, this.inflation, "TIP_INFLATION");
        this.explain(listener, this.treasury, "TIP_TREASURY");
        this.explain(listener, this.industry, "TIP_INDUSTRY");
        this.explain(listener, this.machines, "TIP_EQUIPMENT");
        this.explain(listener, this.limit, "TIP_LIMIT");
        this.explain(listener, this.modernization, "TIP_MODERNIZATION");
        this.effectNow = ui.localise("PLAN_OUTPUT_NOW");
        this.effectLater = ui.localise("PLAN_OUTPUT_LATER");
        ui.onClick(this.modernizationLess, () -> listener.onPlanModernizationChanged(Math.max(0f, this.planModernization - PLAN_MODERNIZATION_STEP)));
        ui.onClick(this.modernizationMore, () -> listener.onPlanModernizationChanged(Math.min(PLAN_MAXIMUM_MODERNIZATION, this.planModernization + PLAN_MODERNIZATION_STEP)));
    }

    void bind(StateFinances finances) {
        this.stateFundValue.setText(this.textFormat.compact(this.text, Math.round(finances.stateFund())));
        this.privateFundValue.setText(this.textFormat.compact(this.text, Math.round(finances.privateFund())));
        this.workersFundValue.setText(this.textFormat.compact(this.text, Math.round(finances.workersFund())));
        this.text.clear();
        this.constructionSitesValue.setText(this.text.append(finances.levelCount()));
        this.publicDebtValue.setText(this.textFormat.compact(this.text, Math.round(finances.publicDebt())));
        this.inflationValue.setText(this.textFormat.fixed(this.text, finances.inflation() * 100.0, 1).append('%'));
        this.treasuryValue.setText(this.textFormat.compact(this.text, Math.round(finances.treasury())));
        this.text.clear();
        this.industryValue.setText(this.text.append(Math.round(finances.potentialShare() * 100f)).append('%'));
        this.text.clear();
        this.machinesValue.setText(this.text.append(finances.machineYear()).append(" (").append(Math.round(finances.equipmentShare() * 100f)).append("%)"));
        this.limitValue.setText(this.ui.localise(finances.industryLimit().key()));
        this.bindPlan(finances);
        int siteCount = finances.siteCount();
        this.sitesListbox.setRowCount(siteCount);
        for (int site = 0; site < siteCount; site++) {
            this.sitesListbox.row(site).bind(finances.siteType(site), finances.siteRegion(site), finances.siteLevels(site), finances.siteDaysLeft(site));
        }
    }

    private void explain(EconomyPanelListener listener, Label label, String key) {
        this.ui.tooltip(label, listener, () -> this.ui.localise(key));
    }

    private void bindPlan(StateFinances finances) {
        boolean planned = finances.planned();
        this.planModernization = finances.planModernization();
        this.modernization.setVisible(planned);
        this.modernizationValue.setVisible(planned);
        this.modernizationLess.setVisible(planned);
        this.modernizationMore.setVisible(planned);
        this.modernizationEffect.setVisible(planned);
        this.modernizationCost.setVisible(planned);
        this.modernizationCostValue.setVisible(planned);
        this.modernizationPace.setVisible(planned);
        this.modernizationPaceValue.setVisible(planned);
        if (!planned) {
            return;
        }
        this.text.clear();
        this.modernizationValue.setText(this.text.append(Math.round(this.planModernization * 100f)).append('%'));
        this.text.clear();
        this.text.append(this.effectNow).append(' ');
        this.textFormat.appendSignedPercent(this.text, -finances.planOutputLoss(), 0);
        this.text.append(", ").append(this.effectLater).append(' ');
        this.modernizationEffect.setText(this.textFormat.appendSignedPercent(this.text, finances.planOutputGain(), 0));
        this.modernizationCostValue.setText(this.textFormat.compact(this.text, Math.round(finances.planModernizationCost())));
        this.modernizationPaceValue.setText(this.textFormat.fixed(this.text, finances.planModernizationPace() * 100.0, 1).append('%'));
    }
}
