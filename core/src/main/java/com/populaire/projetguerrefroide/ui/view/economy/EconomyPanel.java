package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.request.SortType;
import com.populaire.projetguerrefroide.protocol.response.BuildableBuildings;
import com.populaire.projetguerrefroide.protocol.response.BuildingDetails;
import com.populaire.projetguerrefroide.protocol.response.NationalMarket;
import com.populaire.projetguerrefroide.protocol.response.RegionsBuildings;
import com.populaire.projetguerrefroide.protocol.response.StateFinances;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class EconomyPanel extends UiWindow {
    public static final int BUDGET_TAB = 0;
    public static final int FINANCES_TAB = 1;
    public static final int TRADE_TAB = 2;
    private final Image bgMainshadow;
    private final Image bgEconomyTrade;
    private final Image economyPaper;
    private final Button automateCheckbox;
    private final Button closeButton;
    private final Label headline;
    private final Button sliderCheckbox;
    private final Label sliderCheckboxLabel;
    private final Button aiCheckbox;
    private final Label aiCheckboxLabel;
    private final Button resourceCheckbox;
    private final Label resourceCheckboxLabel;
    private final Button dIButton;
    private final Button populationButton;
    private final Button workersButton;
    private final Button emptyRegionCheckbox;
    private final UiList<RegionBlock> regionsListbox;
    private final EconomyResourceView resourceView;
    private final Label resourceName;
    private final Label resourcePrice;
    private final EconomySliderView sliderView;
    private final EconomyAiView aiView;
    private final FactoryInfo factoryInfo;
    private final FactoryBuild factoryBuild;
    private final EconomyDrawables drawables;
    private final boolean[] collapsedRegions;
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final CharArray text;
    private UiWindow shownView;
    private NationalMarket market;
    private RegionsBuildings regions;
    private boolean hidingEmptyRegions;

    public EconomyPanel(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyPanelListener listener) {
        super(ui, 1120f, 768f);
        this.drawables = new EconomyDrawables(ui, uiCatalog.catalog());
        this.collapsedRegions = new boolean[uiCatalog.catalog().regions().size()];
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        this.text = new CharArray(16);
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        Skin uiSkin = ui.skin(Skins.UI);
        this.bgMainshadow = ui.image(this, economySkin, UiEconomySkin.Drawables.ECONOMY_BG_SHADOW, -22f, -6f, UiAnchor.UPPER_LEFT);
        this.bgEconomyTrade = ui.image(this, economySkin, UiEconomySkin.Drawables.BG_ECONOMY_TRADE, -22f, -5f, UiAnchor.UPPER_LEFT);
        this.economyPaper = ui.image(this, economySkin, UiEconomySkin.Drawables.ECONOMY_PAPER, 38f, 554f, UiAnchor.UPPER_LEFT);
        this.automateCheckbox = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AI_TGL, 61f, 75f, UiAnchor.UPPER_LEFT);
        this.automateCheckbox.setVisible(false);
        this.closeButton = ui.button(this, uiSkin, UiSkin.Styles.Button.CLOSE_BTN, 1035f, 29f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.closeButton, Input.Keys.ESCAPE);
        this.headline = ui.label(this, "ECONOMY", FontsSkin.Styles.Label.JOCKEY_30_GLOW_GREEN, 45f, 30f, -1f, 64f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.sliderCheckbox = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_ECO_TRADE_BTN, 809f, 70f, UiAnchor.UPPER_LEFT);
        this.sliderCheckboxLabel = ui.buttonLabel(this.sliderCheckbox, "ECONOMY", FontsSkin.Styles.Label.JOCKEY_16_DARK);
        this.aiCheckbox = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_TAB_AI_BTN, 900f, 70f, UiAnchor.UPPER_LEFT);
        this.aiCheckboxLabel = ui.buttonLabel(this.aiCheckbox, "FINANCES", FontsSkin.Styles.Label.JOCKEY_16_DARK);
        this.resourceCheckbox = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_TAB_AI_BTN, 978f, 70f, UiAnchor.UPPER_LEFT);
        this.resourceCheckboxLabel = ui.buttonLabel(this.resourceCheckbox, "TRADE", FontsSkin.Styles.Label.JOCKEY_16_DARK);
        // name_button : GFX_filter_all (sans asset PGF)
        this.dIButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ICON_DI_BTN, 505f, 78f, UiAnchor.UPPER_LEFT);
        this.populationButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ICON_POP_BTN, 575f, 78f, UiAnchor.UPPER_LEFT);
        this.workersButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ICON_WORKFORCE_BTN, 662f, 78f, UiAnchor.UPPER_LEFT);
        this.emptyRegionCheckbox = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_REGIONAL_TGL, 751f, 75f, UiAnchor.UPPER_LEFT);
        this.regionsListbox = ui.list(this, -210f, 108f, 980f, 450f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new RegionBlock(rowUi, uiCatalog, textFormat, this.drawables, listener, this.collapsedRegions));
        this.resourceView = ui.add(this, new EconomyResourceView(ui, uiCatalog, textFormat, this.drawables, listener, this::showSelectedGood), 784f, 64f, UiAnchor.UPPER_LEFT);
        this.resourceView.setVisible(false);
        this.resourceName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 813f, 105f, 150f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.resourcePrice = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 835f, 105f, 200f, 28f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.sliderView = ui.add(this, new EconomySliderView(ui, textFormat, listener), 786f, 64f, UiAnchor.UPPER_LEFT);
        this.sliderView.setVisible(false);
        this.aiView = ui.add(this, new EconomyAiView(ui, uiCatalog, textFormat, listener), 784f, 64f, UiAnchor.UPPER_LEFT);
        this.aiView.setVisible(false);
        this.factoryInfo = ui.add(this, new FactoryInfo(ui, uiCatalog, textFormat, this.drawables, listener), 177f, 370f, UiAnchor.UPPER_LEFT);
        this.factoryInfo.setVisible(false);
        this.factoryBuild = ui.add(this, new FactoryBuild(ui, uiCatalog, textFormat, this.drawables, listener), -10f, 0f, UiAnchor.UPPER_LEFT);
        this.factoryBuild.setVisible(false);
        this.economyPaper.setVisible(false);
        this.showView(this.sliderView);
        ui.onClick(this.sliderCheckbox, () -> this.selectTab(BUDGET_TAB, this.sliderView, listener));
        ui.onClick(this.aiCheckbox, () -> this.selectTab(FINANCES_TAB, this.aiView, listener));
        ui.onClick(this.resourceCheckbox, () -> this.selectTab(TRADE_TAB, this.resourceView, listener));
        ui.tooltip(this.dIButton, listener, () -> ui.localise("TIP_SORT_DEVELOPMENT"));
        ui.tooltip(this.populationButton, listener, () -> ui.localise("TIP_SORT_POPULATION"));
        ui.tooltip(this.workersButton, listener, () -> ui.localise("TIP_SORT_WORKERS"));
        ui.tooltip(this.emptyRegionCheckbox, listener, () -> ui.localise(this.hidingEmptyRegions ? "TIP_SHOW_EMPTY" : "TIP_HIDE_EMPTY"));
        ui.onClick(this.emptyRegionCheckbox, () -> {
            this.hidingEmptyRegions = !this.hidingEmptyRegions;
            this.setData(this.regions);
        });
        ui.onClick(this.dIButton, () -> listener.onSortRegions(SortType.DEVELOPPEMENT_INDEX));
        ui.onClick(this.populationButton, () -> listener.onSortRegions(SortType.POPULATION));
        ui.onClick(this.workersButton, () -> listener.onSortRegions(SortType.WORKFORCE));
        ui.onClick(this.closeButton, listener::onCloseEconomyPanelClicked);
    }

    public void setData(RegionsBuildings regions) {
        this.regions = regions;
        int rows = 0;
        for (int position = 0; position < regions.regionCount(); position++) {
            if (this.isListed(regions, position)) {
                rows++;
            }
        }
        this.regionsListbox.setRowCount(rows);
        int row = 0;
        for (int position = 0; position < regions.regionCount(); position++) {
            if (this.isListed(regions, position)) {
                this.regionsListbox.row(row++).bind(regions, position);
            }
        }
    }

    public void setFinances(StateFinances finances) {
        this.sliderView.bind(finances);
        this.aiView.bind(finances);
    }

    public void setMarket(NationalMarket market) {
        this.market = market;
        this.resourceView.bind(market);
        this.showSelectedGood();
    }

    public void showBuild(BuildableBuildings buildings) {
        this.factoryBuild.bind(buildings);
        this.factoryBuild.setVisible(true);
        this.regionsListbox.setVisible(false);
    }

    public void hideBuild() {
        this.factoryBuild.setVisible(false);
        this.regionsListbox.setVisible(true);
    }

    public void updateSelectedBuildingInfoBlock(BuildingDetails building) {
        this.factoryInfo.bind(building);
        this.economyPaper.setVisible(true);
        this.factoryInfo.setVisible(true);
    }

    public long getSelectedBuildingId() {
        return this.factoryInfo.isVisible() ? this.factoryInfo.buildingId() : 0;
    }

    public void clearSelectedBuildingInfoBlock() {
        this.economyPaper.setVisible(false);
        this.factoryInfo.setVisible(false);
    }

    private boolean isListed(RegionsBuildings regions, int position) {
        return !this.hidingEmptyRegions || regions.regionBuildingCount(position) + regions.regionSiteCount(position) > 0;
    }

    private void selectTab(int tab, UiWindow view, EconomyPanelListener listener) {
        this.showView(view);
        listener.onEconomyTabSelected(tab);
    }

    private void showView(UiWindow view) {
        if (this.shownView != null) {
            this.shownView.setVisible(false);
        }
        view.setVisible(true);
        this.shownView = view;
        this.resourceName.setVisible(view == this.resourceView);
        this.resourcePrice.setVisible(view == this.resourceView);
    }

    private void showSelectedGood() {
        int position = this.resourceView.selectedPosition();
        this.resourceName.setText(this.uiCatalog.goodName(this.market.goodIndex(position)));
        this.resourcePrice.setText(this.textFormat.fixed(this.text, this.market.price(position), 2));
    }
}
