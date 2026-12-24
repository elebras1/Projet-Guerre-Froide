package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.command.BuildBuildingCommand;
import com.populaire.projetguerrefroide.protocol.command.DemolishBuildingCommand;
import com.populaire.projetguerrefroide.protocol.command.ExpandBuildingCommand;
import com.populaire.projetguerrefroide.protocol.command.ResumeBuildingCommand;
import com.populaire.projetguerrefroide.protocol.command.SetPlanModernizationCommand;
import com.populaire.projetguerrefroide.protocol.command.SuspendBuildingCommand;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.request.SortType;
import com.populaire.projetguerrefroide.protocol.response.BuildableBuildings;
import com.populaire.projetguerrefroide.protocol.response.BuildingDetails;
import com.populaire.projetguerrefroide.protocol.response.NationalMarket;
import com.populaire.projetguerrefroide.protocol.response.RegionsBuildings;
import com.populaire.projetguerrefroide.protocol.response.StateFinances;
import com.populaire.projetguerrefroide.screen.GameFlowHandler;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.UiState;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.economy.EconomyPanel;
import com.populaire.projetguerrefroide.ui.view.economy.EconomyPanelListener;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class EconomyPanelPresenter extends RequestingPresenter implements EconomyPanelListener {
    private final UiContext uiContext;
    private final TextFormat textFormat;
    private final GameFlowHandler gameFlowHandler;
    private EconomyPanel economyPanel;
    private RequestWatch<RegionsBuildings> regionsWatch;
    private boolean opening;

    public EconomyPanelPresenter(GameSession session, UiContext uiContext, GameFlowHandler gameFlowHandler, TextFormat textFormat) {
        super(session);
        this.uiContext = uiContext;
        this.textFormat = textFormat;
        this.gameFlowHandler = gameFlowHandler;
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        UiWindow layer = new UiWindow(ui);
        layer.setSize(stage.getWidth(), stage.getHeight());
        this.economyPanel = ui.add(layer, new EconomyPanel(ui, this.session.uiCatalog(), this.textFormat, this), -555f, -340f, UiAnchor.CENTER);
        this.economyPanel.setVisible(false);
        stage.addActor(layer);
        UiState uiState = this.session.uiState();
        this.regionsWatch = this.watch(RequestKind.REGIONS_BUILDINGS, new RegionsBuildings(), new RegionsBuildings(),
            uiState::economyPanelOpen, params -> params.option(uiState.regionSort().ordinal()), RequestWatch.Staleness.EVERY_REVISION, this::applyRegions);
        this.watch(RequestKind.BUILDING_DETAILS, new BuildingDetails(), new BuildingDetails(),
            () -> uiState.economyPanelOpen() && uiState.selectedBuilding() != 0, params -> params.id(uiState.selectedBuilding()), RequestWatch.Staleness.EVERY_REVISION, this::applyBuilding);
        this.watch(RequestKind.STATE_FINANCES, new StateFinances(), new StateFinances(),
            () -> uiState.economyPanelOpen() && uiState.economyTab() != EconomyPanel.TRADE_TAB, params -> { }, RequestWatch.Staleness.EVERY_REVISION, this::applyFinances);
        this.watch(RequestKind.NATIONAL_MARKET, new NationalMarket(), new NationalMarket(),
            () -> uiState.economyPanelOpen() && uiState.economyTab() == EconomyPanel.TRADE_TAB, params -> { }, RequestWatch.Staleness.EVERY_REVISION, this::applyMarket);
        this.watch(RequestKind.BUILDABLE_BUILDINGS, new BuildableBuildings(), new BuildableBuildings(),
            () -> uiState.economyPanelOpen() && uiState.buildRegion() >= 0, params -> params.index(uiState.buildRegion()), RequestWatch.Staleness.EVERY_REVISION, this::applyBuildable);
    }

    public void open() {
        UiState uiState = this.session.uiState();
        uiState.regionSort(SortType.DEFAULT);
        uiState.economyPanelOpen(true);
        this.opening = true;
        this.regionsWatch.invalidate();
    }

    public void close() {
        this.session.uiState().economyPanelOpen(false);
        this.closeBuild();
        this.opening = false;
        this.economyPanel.setTouchable(Touchable.disabled);
        this.economyPanel.setVisible(false);
    }

    private void applyRegions(RegionsBuildings regions) {
        if (!regions.found()) {
            return;
        }
        this.economyPanel.setData(regions);
        if (this.opening) {
            this.opening = false;
            this.economyPanel.setTouchable(Touchable.enabled);
            this.economyPanel.setVisible(true);
        }
    }

    private void applyBuilding(BuildingDetails building) {
        if (!building.found()) {
            this.session.uiState().selectBuilding(0);
            this.economyPanel.clearSelectedBuildingInfoBlock();
            return;
        }
        this.economyPanel.updateSelectedBuildingInfoBlock(building);
    }

    private void applyFinances(StateFinances finances) {
        if (finances.found()) {
            this.economyPanel.setFinances(finances);
        }
    }

    private void applyMarket(NationalMarket market) {
        if (market.found()) {
            this.economyPanel.setMarket(market);
        }
    }

    private void applyBuildable(BuildableBuildings buildings) {
        if (!buildings.found()) {
            this.closeBuild();
            return;
        }
        this.economyPanel.showBuild(buildings);
    }

    private void closeBuild() {
        this.session.uiState().buildRegion(-1);
        this.economyPanel.hideBuild();
    }

    @Override
    public void onCloseEconomyPanelClicked() {
        this.close();
    }

    @Override
    public void onSortRegions(SortType sortType) {
        this.session.uiState().regionSort(sortType);
    }

    @Override
    public void onEconomyTabSelected(int tab) {
        this.session.uiState().economyTab(tab);
    }

    @Override
    public void onEmptySlotClicked(int regionIndex) {
        this.session.uiState().buildRegion(regionIndex);
    }

    @Override
    public void onBuildBuildingClicked(int regionIndex, int buildingTypeIndex) {
        Catalog catalog = this.session.uiCatalog().catalog();
        this.session.channel().send(new BuildBuildingCommand(catalog.regions().entityId(regionIndex), catalog.buildingTypes().entityId(buildingTypeIndex)));
        this.closeBuild();
    }

    @Override
    public void onCloseBuildClicked() {
        this.closeBuild();
    }

    @Override
    public void onPlanModernizationChanged(float share) {
        this.session.channel().send(new SetPlanModernizationCommand(share));
    }

    @Override
    public void onBuildingClicked(long buildingId) {
        this.session.uiState().selectBuilding(buildingId);
    }

    @Override
    public void onExpandBuildingClicked(long buildingId) {
        this.session.channel().send(new ExpandBuildingCommand(buildingId));
    }

    @Override
    public void onSuspendBuildingClicked(long buildingId) {
        this.session.channel().send(new SuspendBuildingCommand(buildingId));
    }

    @Override
    public void onResumeBuildingClicked(long buildingId) {
        this.session.channel().send(new ResumeBuildingCommand(buildingId));
    }

    @Override
    public void onDemolishBuildingClicked(long buildingId) {
        this.session.channel().send(new DemolishBuildingCommand(buildingId));
    }

    @Override
    public void showTooltip(String content) {
        this.gameFlowHandler.showTooltip(content);
    }

    @Override
    public void hideTooltip() {
        this.gameFlowHandler.hideTooltip();
    }

    @Override
    public void dispose() {
    }
}
