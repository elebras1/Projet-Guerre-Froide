package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.StateFinances;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class EconomySliderView extends UiWindow {
    private static final int PUBLIC_WAGES = 0;
    private static final int SOCIAL_PROTECTION = 1;
    private static final int STATE_CONSUMPTION = 2;
    private static final int PUBLIC_INVESTMENT = 3;
    private static final int ENTERPRISE_SUPPORT = 4;
    private static final int PUBLIC_SERVICE_COUNT = 5;
    private final Image bgSlider;
    private final Label monthlyIncome;
    private final Label totalIncome;
    private final Label fixedExpenses;
    private final Label totalExpense;
    private final Button enableExtraMoney;
    private final Label budget;
    private final Label totalBudget;
    private final Label balance;
    private final Label budgetBalance;
    private final Label taxIncome;
    private final Label tariffIncome;
    private final Label stateProfitIncome;
    private final Label taxIncomeValue;
    private final Label tariffIncomeValue;
    private final Label stateProfitIncomeValue;
    private final Label natstockpile;
    private final Label natstockpileValue;
    private final Label militaryUpkeep;
    private final Label militaryUpkeepValue;
    private final Label maintenance;
    private final Label maintenanceValue;
    private final Image enableNukeIcon;
    private final Image enableSatIcon;
    private final Button enableNukeBuy;
    private final Button enableSatBuy;
    private final Image suppliesIcon;
    private final Label suppliesValue;
    private final Slider suppliesScrollbar;
    private final Image fuelIcon;
    private final Label fuelValue;
    private final Slider fuelScrollbar;
    private final Label spendingCoverage;
    private final Button sliderArrowLeft;
    private final Button sliderArrowRight;
    private final Button stockAi;
    private final UiList<DomesticPanelSlider> slidersListbox;
    private final TextFormat textFormat;
    private final CharArray text;
    private final Label suppliesLabel;
    private final Label coverageLabel;
    private final String fundedPrefix;
    private final Drawable suppliesSatisfied;
    private final Drawable suppliesShort;
    private final Label.LabelStyle positiveStyle;
    private final Label.LabelStyle negativeStyle;

    public EconomySliderView(UiBuilder ui, TextFormat textFormat, EconomyPanelListener listener) {
        super(ui, 302f, 400f);
        this.textFormat = textFormat;
        this.text = new CharArray(32);
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.bgSlider = ui.image(this, economySkin, UiEconomySkin.Drawables.BG_ECO_BUDGET, 13f, 43f, UiAnchor.UPPER_LEFT);
        this.monthlyIncome = ui.label(this, "DAILY_INCOME", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 25f, 42f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT, 2f, 3f);
        this.totalIncome = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_16, 167f, 41f, 82f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.fixedExpenses = ui.label(this, "FIXED_EXPENSES", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 25f, 146f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT, 2f, 3f);
        this.totalExpense = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16, 167f, 145f, 82f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.enableExtraMoney = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_DOLLAR_TGL, 25f, 300f, UiAnchor.UPPER_LEFT);
        this.budget = ui.label(this, "BUDGET", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 45f, 299f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT, 2f, 3f);
        this.totalBudget = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16, 167f, 298f, 82f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.balance = ui.label(this, "BALANCE", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 25f, 623f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT, 2f, 3f);
        this.budgetBalance = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16, 167f, 622f, 82f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.taxIncome = ui.label(this, "BUDGET_TAXES", FontsSkin.Styles.Label.JOCKEY_14_DARK, 28f, 67f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.tariffIncome = ui.label(this, "BUDGET_TARIFFS", FontsSkin.Styles.Label.JOCKEY_14_DARK, 28f, 91f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.stateProfitIncome = ui.label(this, "BUDGET_STATE_PROFITS", FontsSkin.Styles.Label.JOCKEY_14_DARK, 28f, 115f, 300f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.taxIncomeValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 190f, 71f, 54f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.tariffIncomeValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 190f, 95f, 54f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.stateProfitIncomeValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 190f, 119f, 54f, 64f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.natstockpile = ui.label(this, "NAT_STOCKPILE_LABEL", FontsSkin.Styles.Label.JOCKEY_14_DARK, 28f, 175f, 145f, 24f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.natstockpileValue = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 190f, 179f, 56f, 24f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.militaryUpkeep = ui.label(this, "MILITARY_UPKEEP", FontsSkin.Styles.Label.JOCKEY_14_DARK, 28f, 248f, 145f, 24f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.militaryUpkeepValue = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 190f, 252f, 56f, 24f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.maintenance = ui.label(this, "BUDGET_MAINTENANCE", FontsSkin.Styles.Label.JOCKEY_14_DARK, 28f, 272f, 145f, 24f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.maintenanceValue = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 190f, 276f, 56f, 24f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.enableNukeIcon = ui.image(this, economySkin, UiEconomySkin.Drawables.ECO_ICON_NUKE_GREEN, 38f, 591f, UiAnchor.UPPER_LEFT);
        this.enableSatIcon = ui.image(this, economySkin, UiEconomySkin.Drawables.ECO_ICON_SAT_GREEN, 168f, 590f, UiAnchor.UPPER_LEFT);
        this.enableNukeBuy = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AIKNOB_TGL, 92f, 585f, UiAnchor.UPPER_LEFT);
        this.enableSatBuy = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AIKNOB_TGL, 212f, 585f, UiAnchor.UPPER_LEFT);
        this.suppliesIcon = ui.image(this, economySkin, UiEconomySkin.Drawables.ECO_ICON_AMMO_GREEN, 152f, 200f, UiAnchor.UPPER_LEFT);
        this.suppliesValue = ui.label(this, "xx", FontsSkin.Styles.Label.JOCKEY_14, 164f, 203f, 62f, 20f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.suppliesScrollbar = ui.slider(this, 33f, 196f, 113f, 16f, UiAnchor.UPPER_LEFT, 0f, 100f, 0.001f, 0f);
        this.fuelIcon = ui.image(this, economySkin, UiEconomySkin.Drawables.ECO_ICON_FUEL_GREEN, 153f, 224f, UiAnchor.UPPER_LEFT);
        this.fuelValue = ui.label(this, "xx", FontsSkin.Styles.Label.JOCKEY_14, 164f, 227f, 62f, 20f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.fuelScrollbar = ui.slider(this, 33f, 220f, 113f, 16f, UiAnchor.UPPER_LEFT, 0f, 100f, 0.001f, 0f);
        this.spendingCoverage = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_YELLOW, 55f, 327f, 168f, 26f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.sliderArrowLeft = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_TRIANGLE_LEFT_BTN, 41f, 326f, UiAnchor.UPPER_LEFT);
        this.sliderArrowRight = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_TRIANGLE_RIGHT_BTN, 235f, 326f, UiAnchor.UPPER_LEFT);
        this.stockAi = ui.button(this, economySkin, UiEconomySkin.Styles.Button.AC_LONG_TGL, 243f, 198f, UiAnchor.UPPER_LEFT);
        this.slidersListbox = ui.list(this, 32f, 354f, 235f, 252f, UiAnchor.UPPER_LEFT, 0f, 25f, 6f, DomesticPanelSlider::new);
        this.enableExtraMoney.setVisible(false);
        this.enableNukeIcon.setVisible(false);
        this.enableSatIcon.setVisible(false);
        this.enableNukeBuy.setVisible(false);
        this.enableSatBuy.setVisible(false);
        this.suppliesScrollbar.setVisible(false);
        this.fuelIcon.setVisible(false);
        this.fuelScrollbar.setVisible(false);
        this.sliderArrowLeft.setVisible(false);
        this.sliderArrowRight.setVisible(false);
        this.stockAi.setVisible(false);
        this.fundedPrefix = ui.localise("BUDGET_FUNDED");
        Color paper = new Color(0.64f, 0.68f, 0.66f, 1f);
        for (float y = 196f; y <= 220f; y += 24f) {
            Image cover = new Image(ui.context().getColorTexturePool().get(Color.rgba8888(paper)));
            cover.setSize(116f, 20f);
            cover.setTouchable(Touchable.disabled);
            ui.add(this, cover, 32f, y, UiAnchor.UPPER_LEFT);
        }
        this.suppliesLabel = ui.label(this, "MILITARY_SUPPLIES", FontsSkin.Styles.Label.JOCKEY_14_DARK, 33f, 199f, 122f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.coverageLabel = ui.label(this, "SUPPLIES_COVERED", FontsSkin.Styles.Label.JOCKEY_14_DARK, 33f, 224f, 122f, 20f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.explain(listener, this.monthlyIncome, "TIP_INCOME");
        this.explain(listener, this.taxIncome, "TIP_TAXES");
        this.explain(listener, this.tariffIncome, "TIP_TARIFFS");
        this.explain(listener, this.stateProfitIncome, "TIP_STATE_PROFITS");
        this.explain(listener, this.fixedExpenses, "TIP_FIXED");
        this.explain(listener, this.natstockpile, "TIP_STOCKPILE");
        this.explain(listener, this.suppliesLabel, "TIP_SUPPLIES");
        this.explain(listener, this.coverageLabel, "TIP_SUPPLIES");
        this.explain(listener, this.militaryUpkeep, "TIP_MILITARY_PAY");
        this.explain(listener, this.maintenance, "TIP_MAINTENANCE");
        this.explain(listener, this.budget, "TIP_SERVICES");
        this.explain(listener, this.spendingCoverage, "TIP_FUNDED");
        this.explain(listener, this.balance, "TIP_BALANCE");
        this.suppliesSatisfied = economySkin.getDrawable(UiEconomySkin.Drawables.ECO_ICON_AMMO_GREEN);
        this.suppliesShort = economySkin.getDrawable(UiEconomySkin.Drawables.ECO_ICON_AMMO_RED);
        this.positiveStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_16);
        this.negativeStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_16_RED);
        this.slidersListbox.setRowCount(PUBLIC_SERVICE_COUNT);
        this.slidersListbox.row(PUBLIC_WAGES).setService(economySkin.getDrawable(UiEconomySkin.Drawables.ECO_ICON_WORKERS_2), ui.localise("BUDGET_PUBLIC_WAGES"));
        this.slidersListbox.row(SOCIAL_PROTECTION).setService(economySkin.getDrawable(UiEconomySkin.Drawables.ECO_ICON_REINFORCE), ui.localise("BUDGET_SOCIAL_PROTECTION"));
        this.slidersListbox.row(STATE_CONSUMPTION).setService(economySkin.getDrawable(UiEconomySkin.Drawables.ECO_ICON_PROD), ui.localise("BUDGET_STATE_CONSUMPTION"));
        this.slidersListbox.row(PUBLIC_INVESTMENT).setService(economySkin.getDrawable(UiEconomySkin.Drawables.ECO_ICON_INVEST), ui.localise("BUDGET_PUBLIC_INVESTMENT"));
        String[] tips = {"TIP_PUBLIC_WAGES", "TIP_SOCIAL", "TIP_PURCHASES", "TIP_INVESTMENT", "TIP_SUBSIDIES"};
        for (int service = 0; service < PUBLIC_SERVICE_COUNT; service++) {
            this.slidersListbox.row(service).setTooltip(listener, tips[service]);
        }
        this.slidersListbox.row(ENTERPRISE_SUPPORT).setService(economySkin.getDrawable(UiEconomySkin.Drawables.ECO_ICON_INDUSTRY), ui.localise("BUDGET_ENTERPRISE_SUPPORT"));
    }

    void bind(StateFinances finances) {
        this.setMoney(this.totalIncome, finances.income());
        this.setMoney(this.taxIncomeValue, finances.taxes());
        this.setMoney(this.tariffIncomeValue, finances.tariffs());
        this.setMoney(this.stateProfitIncomeValue, finances.stateProfits());
        this.setMoney(this.totalExpense, finances.fixedExpenses());
        this.setMoney(this.natstockpileValue, finances.strategicStock());
        this.setMoney(this.suppliesValue, finances.militarySupplies());
        Drawable supplies = Math.round(finances.militarySupplySatisfaction() * 100f) >= 100 ? this.suppliesSatisfied : this.suppliesShort;
        if (this.suppliesIcon.getDrawable() != supplies) {
            this.suppliesIcon.setDrawable(supplies);
        }
        this.text.clear();
        this.fuelValue.setText(this.text.append(Math.round(finances.militarySupplySatisfaction() * 100f)).append('%'));
        this.setMoney(this.militaryUpkeepValue, finances.militaryPay());
        this.setMoney(this.maintenanceValue, finances.maintenance());
        this.setMoney(this.totalBudget, finances.publicServices());
        this.text.clear();
        this.text.append(this.fundedPrefix).append(' ').append(Math.round(finances.spendingRatio() * 100f)).append('%');
        this.spendingCoverage.setText(this.text);
        this.slidersListbox.row(PUBLIC_WAGES).setValue(this.textFormat.compact(this.text, Math.round(finances.publicWages())));
        this.slidersListbox.row(SOCIAL_PROTECTION).setValue(this.textFormat.compact(this.text, Math.round(finances.socialProtection())));
        this.slidersListbox.row(STATE_CONSUMPTION).setValue(this.textFormat.compact(this.text, Math.round(finances.stateConsumption())));
        this.slidersListbox.row(PUBLIC_INVESTMENT).setValue(this.textFormat.compact(this.text, Math.round(finances.publicInvestment())));
        this.slidersListbox.row(ENTERPRISE_SUPPORT).setValue(this.textFormat.compact(this.text, Math.round(finances.enterpriseSupport())));
        double balance = finances.balance();
        this.setMoney(this.budgetBalance, balance);
        Label.LabelStyle balanceStyle = balance < 0.0 ? this.negativeStyle : this.positiveStyle;
        if (this.budgetBalance.getStyle() != balanceStyle) {
            this.budgetBalance.setStyle(balanceStyle);
        }
    }

    private void explain(EconomyPanelListener listener, Label label, String key) {
        this.ui.tooltip(label, listener, () -> this.ui.localise(key));
    }

    private void setMoney(Label label, double value) {
        label.setText(this.textFormat.compact(this.text, Math.round(value)));
    }
}
