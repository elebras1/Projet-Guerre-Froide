package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.IntList;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.ObjectIntMap;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.protocol.command.ArmyOrder;
import com.populaire.projetguerrefroide.protocol.command.AssignFormationsCommand;
import com.populaire.projetguerrefroide.protocol.command.DisbandFormationCommand;
import com.populaire.projetguerrefroide.protocol.request.MapMode;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.FleetRange;
import com.populaire.projetguerrefroide.protocol.response.FormationRoutes;
import com.populaire.projetguerrefroide.protocol.response.MilitaryOverview;
import com.populaire.projetguerrefroide.protocol.response.PoliticalMap;
import com.populaire.projetguerrefroide.screen.GameFlowHandler;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.UiState;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.LocaleUtils;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.dialog.DefaultConfirm;
import com.populaire.projetguerrefroide.ui.view.dialog.PopupListener;
import com.populaire.projetguerrefroide.ui.view.war.LandUnitOrder;
import com.populaire.projetguerrefroide.ui.view.war.MultiUnitPanel;
import com.populaire.projetguerrefroide.ui.view.war.MultiUnitSelect;
import com.populaire.projetguerrefroide.ui.view.war.NavalUnitOrder;
import com.populaire.projetguerrefroide.ui.view.war.OrderEntry;
import com.populaire.projetguerrefroide.ui.view.war.OrderTargets;
import com.populaire.projetguerrefroide.ui.view.war.Outliner;
import com.populaire.projetguerrefroide.ui.view.war.OutlinerStandardEntry;
import com.populaire.projetguerrefroide.ui.view.war.StanceChange;
import com.populaire.projetguerrefroide.ui.view.war.UnitBrigade;
import com.populaire.projetguerrefroide.ui.view.war.UnitOrders;
import com.populaire.projetguerrefroide.ui.view.war.UnitPanel;
import com.populaire.projetguerrefroide.ui.view.war.WarDrawables;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import static com.populaire.projetguerrefroide.ProjetGuerreFroide.WORLD_WIDTH;

public class MilitaryPresenter extends RequestingPresenter implements PopupListener {
    private static final int ROW_HEADER = 0;
    private static final int ROW_FRONT = 1;
    private static final int ROW_BATTLE = 2;
    private static final int ROW_FORMATION = 3;
    private static final int ROW_FLEET = 4;
    private static final int ROW_WING = 5;
    private static final int ROW_NAVAL_BATTLE = 6;
    private static final int ORDER_HOLD = 0;
    private static final int ORDER_ADVANCE = 1;
    private static final int ORDER_STATION = 2;
    private static final int ORDER_GUERRILLA = 3;
    private static final int ORDER_HUNT = 4;
    private static final int ORDER_PATROL = 5;
    private static final int ORDER_RAID = 6;
    private static final int[] FLEET_ORDERS = {ORDER_PATROL, ORDER_RAID};
    private static final int ACTIVITY_NONE = 0;
    private static final int ACTIVITY_MOVING = 1;
    private static final int ACTIVITY_COMBAT = 2;
    private static final int ACTIVITY_ADVANCING = 3;
    private static final int ACTIVITY_HOLDING = 4;
    private static final int ACTIVITY_ROUTED = 5;
    private static final String[] SLOT_KEYS = {"WAR_SLOT_BATTLE", "WAR_SLOT_ADVANCE", "WAR_SLOT_EN_ROUTE", "WAR_SLOT_ROUTED", "WAR_SLOT_HOLD", "WAR_SLOT_GARRISON"};
    private static final float OUTLINER_FROM_RIGHT = 231f;
    private static final float OUTLINER_TOP = 100f;
    private static final float OUTLINER_WIDTH = 231f;
    private static final float OUTLINER_ROW_HEIGHT = 18f;
    private static final float UNIT_PANEL_TOP = 130f;
    private static final float MULTI_PANEL_LEFT = 8f;
    private static final float MULTI_PANEL_WIDTH = 371f;
    private static final float MULTI_PANEL_HEIGHT = 68f;
    private static final float UNIT_LIST_STEP = 44f;
    private static final float UNIT_ROW_HEIGHT = 41f;
    private static final float SCREEN_MARGIN = 40f;
    private static final int MAXIMUM_STARS = 5;
    private static final float TARGETS_LEFT = 392f;
    private static final float TARGETS_TOP = UNIT_PANEL_TOP - 6f;
    private static final long NO_TARGET = 0L;
    private static final long NO_FORMATION = 0L;
    private static final float ORDER_WINDOW_LEFT = 385f;
    private static final float ORDER_WINDOW_TOP = 115f;
    private static final float ORDER_WINDOW_SIZE = 400f;
    private static final float NAVAL_ORDER_WINDOW_HEIGHT = 444f;
    private final UiContext uiContext;
    private final GameFlowHandler gameFlowHandler;
    private final CombatPresenter combatPresenter;
    private final ProvincePanelPresenter provincePanelPresenter;
    private final TextFormat textFormat;
    private final IntList rowKinds = new IntList();
    private final IntList rowIndexes = new IntList();
    private final IntList sorted = new IntList();
    private final IntList orderKinds = new IntList();
    private final IntList regionDistances = new IntList();
    private final IntList highlighted = new IntList();
    private final LongList targetIds = new LongList();
    private final LongList disbandIds = new LongList();
    private final ObjectIntMap<String> typeCounts = new ObjectIntMap<>();
    private final CharArray info = new CharArray(64);
    private final CharArray entry = new CharArray(32);
    private final CharArray detail = new CharArray(32);
    private final CharArray extra = new CharArray(64);
    private final CharArray date = new CharArray(16);
    private final CharArray tooltip = new CharArray(128);
    private UiBuilder confirmUi;
    private Outliner outliner;
    private UiWindow confirmLayer;
    private DefaultConfirm disbandConfirm;
    private UnitPanel unitPanel;
    private MultiUnitPanel multiPanel;
    private WarDrawables drawables;
    private LandUnitOrder orderWindow;
    private NavalUnitOrder navalOrderWindow;
    private OrderTargets orderTargets;
    private RequestWatch<MilitaryOverview> overviewWatch;
    private RequestWatch<FleetRange> rangeWatch;
    private DateText dateText;
    private float stageWidth;
    private float stageHeight;
    private int boundRows;
    private int boundPanelRows;
    private int boundOrderRows;
    private int boundBrigadeRows;
    private int boundTargetRows;
    private int targetOrder = UnitOrders.NONE;
    private long highlightedTarget;
    private long appliedSelection = -1;
    private int orderProvince = -1;
    private int orderZone = -1;
    private int checkedOrder;
    private int selectionFront;
    private int selectionRegion;
    private boolean selectionAdvancing;
    private boolean selectionOrdered;
    private boolean selectionFleet;
    private int selectionBase;
    private int selectionZone;
    private boolean selectionRaiding;
    private int navalBattles;

    public MilitaryPresenter(GameSession session, UiContext uiContext, GameFlowHandler gameFlowHandler, CombatPresenter combatPresenter, ProvincePanelPresenter provincePanelPresenter, TextFormat textFormat) {
        super(session);
        this.uiContext = uiContext;
        this.gameFlowHandler = gameFlowHandler;
        this.combatPresenter = combatPresenter;
        this.provincePanelPresenter = provincePanelPresenter;
        this.textFormat = textFormat;
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        this.stageWidth = stage.getWidth();
        this.stageHeight = stage.getHeight();
        String language = this.uiContext.getSettings().getLanguage();
        this.dateText = new DateText(this.uiContext.getLocalisation().get("DATE_FORMAT"), LocaleUtils.getLocale(language));
        this.outliner = new Outliner(ui);
        this.outliner.setWidth(OUTLINER_WIDTH);
        this.outliner.fitRows(0f);
        this.placeOutliner();
        this.outliner.onFilterChange(() -> this.applyOverview(this.overviewWatch.response()));
        stage.addActor(this.outliner);
        this.outliner.toBack();
        this.drawables = new WarDrawables(ui);
        this.unitPanel = new UnitPanel(ui);
        this.unitPanel.setPosition(0f, this.stageHeight - UNIT_PANEL_TOP - UnitPanel.HEIGHT);
        this.unitPanel.setVisible(false);
        this.unitPanel.onClose(() -> this.session.uiState().clearFormations());
        this.unitPanel.onLocation(this::moveToSelected);
        this.unitPanel.onDisband(this::confirmDisband);
        this.unitPanel.onCancelOrder(this::stationSelected);
        this.unitPanel.onHover(this::showUnitTooltip, this.gameFlowHandler::hideTooltip);
        this.unitPanel.orders().onOrder(this::chooseOrder);
        this.unitPanel.orders().onHover(this::showOrderTooltip, this.gameFlowHandler::hideTooltip);
        stage.addActor(this.unitPanel);
        this.multiPanel = new MultiUnitPanel(ui);
        this.multiPanel.setSize(MULTI_PANEL_WIDTH, MULTI_PANEL_HEIGHT);
        this.multiPanel.setPosition(MULTI_PANEL_LEFT, this.stageHeight - UNIT_PANEL_TOP - MULTI_PANEL_HEIGHT);
        this.multiPanel.setVisible(false);
        this.multiPanel.onClose(() -> this.session.uiState().clearFormations());
        this.multiPanel.onDisband(this::confirmDisband);
        this.multiPanel.onSlotHover(slot -> this.gameFlowHandler.showTooltip(this.localise(SLOT_KEYS[slot])), this.gameFlowHandler::hideTooltip);
        this.multiPanel.orders().onOrder(this::chooseOrder);
        this.multiPanel.orders().onHover(this::showOrderTooltip, this.gameFlowHandler::hideTooltip);
        stage.addActor(this.multiPanel);
        this.orderWindow = new LandUnitOrder(ui);
        this.orderWindow.setSize(ORDER_WINDOW_SIZE, ORDER_WINDOW_SIZE);
        this.orderWindow.setPosition(ORDER_WINDOW_LEFT, this.stageHeight - ORDER_WINDOW_TOP - ORDER_WINDOW_SIZE);
        this.orderWindow.setVisible(false);
        this.orderWindow.onCancel(this::closeOrders);
        this.orderWindow.onAccept(this::acceptOrders);
        ui.draggable(this.orderWindow);
        stage.addActor(this.orderWindow);
        this.navalOrderWindow = new NavalUnitOrder(ui);
        this.navalOrderWindow.setSize(ORDER_WINDOW_SIZE, NAVAL_ORDER_WINDOW_HEIGHT);
        this.navalOrderWindow.setPosition(ORDER_WINDOW_LEFT, this.stageHeight - ORDER_WINDOW_TOP - NAVAL_ORDER_WINDOW_HEIGHT);
        this.navalOrderWindow.setVisible(false);
        this.navalOrderWindow.onCancel(this::closeOrders);
        this.navalOrderWindow.onAccept(this::acceptOrders);
        UiList<OrderEntry> fleetOrders = this.navalOrderWindow.orders();
        fleetOrders.setRowCount(FLEET_ORDERS.length);
        for (int row = 0; row < FLEET_ORDERS.length; row++) {
            int bound = row;
            fleetOrders.row(row).setOnSelect(() -> this.checkOrder(bound));
        }
        ui.draggable(this.navalOrderWindow);
        stage.addActor(this.navalOrderWindow);
        this.orderTargets = new OrderTargets(ui);
        this.orderTargets.setVisible(false);
        stage.addActor(this.orderTargets);
        this.overviewWatch = this.watch(RequestKind.MILITARY_OVERVIEW, new MilitaryOverview(), new MilitaryOverview(),
            () -> this.outliner.isVisible() || this.hasSelection() || this.session.uiState().mapMode() == MapMode.NAVAL, params -> {
            }, RequestWatch.Staleness.EVERY_REVISION, this::applyOverview);
        this.rangeWatch = this.watch(RequestKind.FLEET_RANGE, new FleetRange(), new FleetRange(), this::hasFleetSelected,
            params -> params.id(this.hasSelection() ? this.session.uiState().selectedFormations().get(0) : NO_FORMATION), RequestWatch.Staleness.EVERY_REVISION, range -> {
            });
        this.confirmUi = ui;
        this.confirmLayer = new UiWindow(ui);
        this.confirmLayer.setSize(stage.getWidth(), stage.getHeight());
        this.confirmLayer.setVisible(false);
        stage.addActor(this.confirmLayer);
    }

    public void toggleOutliner() {
        this.outliner.setVisible(!this.outliner.isVisible());
    }

    public boolean hasSelection() {
        return !this.session.uiState().selectedFormations().isEmpty();
    }

    public boolean hasFleetSelected() {
        return this.hasSelection() && this.selectionFleet;
    }

    public void moveSelection(int provinceIndex, int seaZone) {
        MilitaryOverview overview = this.overviewWatch.response();
        if (overview == null || !this.hasSelection()) {
            return;
        }
        if (this.selectionFleet) {
            this.moveFleets(overview, provinceIndex, seaZone);
            return;
        }
        if (provinceIndex < 0) {
            return;
        }
        if (this.choosing()) {
            this.openOrders(provinceIndex);
            return;
        }
        this.closeOrders();
        this.closeTargets();
        int front = overview.provinceFront(provinceIndex);
        if (front >= 0) {
            this.sendOrder(overview.frontId(front), this.selectionAdvancesOn(overview, front) ? ArmyOrder.ADVANCE : ArmyOrder.HOLD);
            return;
        }
        int guerrilla = this.guerrillaAt(overview, provinceIndex);
        if (guerrilla == MilitaryOverview.REGION_GUERRILLA_ALLOWED) {
            this.openOrders(provinceIndex);
        } else if (this.controlled(provinceIndex)) {
            this.sendOrder(this.regionId(provinceIndex), ArmyOrder.HOLD);
        } else if (guerrilla == MilitaryOverview.REGION_GUERRILLA_HOSTILE) {
            this.sendOrder(this.regionId(provinceIndex), ArmyOrder.ADVANCE);
        }
    }

    private boolean choosing() {
        return Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);
    }

    private void moveFleets(MilitaryOverview overview, int provinceIndex, int seaZone) {
        this.closeTargets();
        if (this.reachable(seaZone) && this.choosing()) {
            this.openFleetOrders(seaZone);
            return;
        }
        this.closeOrders();
        if (this.reachable(seaZone)) {
            this.sendOrder(this.zoneId(seaZone), this.selectionRaiding ? ArmyOrder.RAID : ArmyOrder.PATROL);
        } else if (overview.isPort(provinceIndex)) {
            this.sendOrder(this.provinceId(provinceIndex), ArmyOrder.HOLD);
        }
    }

    private boolean reachable(int seaZone) {
        return seaZone >= 0 && this.rangeWatch.hasCurrentResponse() && this.rangeWatch.response().found() && this.rangeWatch.response().reachable(seaZone);
    }

    public CharSequence describeSea(int seaZone) {
        CharArray description = this.tooltip;
        description.clear();
        description.append(this.session.uiCatalog().seaZoneName(seaZone));
        MilitaryOverview overview = this.overviewWatch.response();
        if (overview != null && overview.found() && overview.zoneOwnForce(seaZone) + overview.zoneEnemyForce(seaZone) > 0f) {
            this.appendControl(description, "WAR_SEA_OWN", overview.zoneOwnForce(seaZone), overview.zoneOwnCoverage(seaZone));
            this.appendControl(description, "WAR_SEA_ENEMY", overview.zoneEnemyForce(seaZone), overview.zoneEnemyCoverage(seaZone));
        }
        if (this.hasFleetSelected() && this.reachable(seaZone)) {
            FleetRange range = this.rangeWatch.response();
            description.append('\n').append(this.localise("WAR_PRESENCE")).append(" : ");
            this.textFormat.appendPercent(description, range.presence(seaZone), 0).append(" - ").append(this.localise("WAR_CROSSING")).append(" : ");
            description.append(range.days(seaZone)).append(' ').append(this.localise("WAR_DAYS"));
        }
        return description;
    }

    private void appendControl(CharArray description, String key, float force, float coverage) {
        description.append('\n').append(this.localise(key)).append(" : ");
        this.textFormat.appendFixed(description, force, 1).append(" (").append(this.localise("WAR_COVERAGE")).append(' ');
        this.textFormat.appendPercent(description, coverage, 0).append(')');
    }

    public void hoverTarget(int provinceIndex, int seaZone) {
        MilitaryOverview overview = this.overviewWatch.response();
        if (overview == null || this.orderTargets.isVisible()) {
            return;
        }
        long targetId = NO_TARGET;
        if (this.hasFleetSelected()) {
            targetId = this.reachable(seaZone) ? this.zoneId(seaZone) : overview.isPort(provinceIndex) ? this.provinceId(provinceIndex) : NO_TARGET;
        } else if (provinceIndex >= 0 && this.hasSelection()) {
            int front = overview.provinceFront(provinceIndex);
            if (front >= 0) {
                targetId = overview.frontId(front);
            } else if (this.controlled(provinceIndex) || this.guerrillaAt(overview, provinceIndex) != MilitaryOverview.REGION_NONE) {
                targetId = this.regionId(provinceIndex);
            }
        }
        this.highlightTarget(overview, targetId);
    }

    private void highlightTarget(MilitaryOverview overview, long targetId) {
        if (targetId != this.highlightedTarget) {
            this.highlightedTarget = targetId;
            this.applyHighlight(overview);
        }
    }

    private void applyHighlight(MilitaryOverview overview) {
        this.highlighted.clear();
        ProvinceTable provinces = this.session.uiCatalog().catalog().provinces();
        int target = this.highlightedTarget == NO_TARGET ? -1 : provinces.indexOf(this.highlightedTarget);
        int zone = this.highlightedTarget == NO_TARGET ? -1 : this.session.uiCatalog().catalog().seaZones().indexOf(this.highlightedTarget);
        if (target >= 0) {
            this.highlighted.add(target);
        } else if (zone >= 0) {
            for (int province = provinces.size(); province < provinces.mapSize(); province++) {
                if (provinces.seaZoneIndex(province) == zone) {
                    this.highlighted.add(province);
                }
            }
        } else if (this.highlightedTarget != NO_TARGET) {
            PoliticalMap politicalMap = this.session.mapView().politicalMap();
            int player = this.session.uiState().playerCountry();
            int front = overview.indexOfFront(this.highlightedTarget);
            int region = front < 0 ? this.session.uiCatalog().catalog().regions().indexOf(this.highlightedTarget) : -1;
            boolean guerrilla = region >= 0 && overview.regionGuerrilla(region) != MilitaryOverview.REGION_NONE;
            for (int province = 0; province < provinces.size(); province++) {
                if (front >= 0 ? overview.provinceFront(province) == front : region >= 0 && provinces.regionIndex(province) == region && (guerrilla || politicalMap.controller(province) == player)) {
                    this.highlighted.add(province);
                }
            }
        }
        this.session.mapView().highlightProvinces(this.highlighted);
    }

    private void openOrders(int provinceIndex) {
        MilitaryOverview overview = this.overviewWatch.response();
        int front = overview.provinceFront(provinceIndex);
        int guerrilla = this.guerrillaAt(overview, provinceIndex);
        this.orderKinds.clear();
        if (front >= 0) {
            this.orderKinds.add(ORDER_HOLD);
            this.orderKinds.add(ORDER_ADVANCE);
        } else if (guerrilla != MilitaryOverview.REGION_GUERRILLA_ALLOWED && this.controlled(provinceIndex)) {
            this.orderKinds.add(ORDER_STATION);
        }
        if (guerrilla != MilitaryOverview.REGION_NONE) {
            this.orderKinds.add(guerrilla == MilitaryOverview.REGION_GUERRILLA_ALLOWED ? ORDER_GUERRILLA : ORDER_HUNT);
        }
        if (this.orderKinds.isEmpty()) {
            this.closeOrders();
            return;
        }
        this.orderProvince = provinceIndex;
        this.checkedOrder = front >= 0 && this.selectionAdvancesOn(overview, front) ? ORDER_ADVANCE : this.orderKinds.get(0);
        CharArray title = this.info;
        title.clear();
        if (front >= 0) {
            title.append(this.localise("WAR_FRONT")).append(" : ");
            this.appendFrontName(title, overview, front);
        } else {
            title.append(this.session.uiCatalog().regionName(this.session.uiCatalog().catalog().provinces().regionIndex(provinceIndex)));
        }
        this.orderWindow.setTitle(title);
        this.fillOrders();
        this.orderWindow.setVisible(true);
        this.orderWindow.toFront();
    }

    private void openFleetOrders(int seaZone) {
        this.closeOrders();
        this.orderZone = seaZone;
        this.orderKinds.clear();
        this.orderKinds.addAll(FLEET_ORDERS);
        this.checkedOrder = this.selectionRaiding ? ORDER_RAID : ORDER_PATROL;
        FleetRange range = this.rangeWatch.response();
        CharArray presence = this.info;
        CharArray crossing = this.entry;
        presence.clear();
        crossing.clear();
        this.textFormat.appendPercent(presence, range.presence(seaZone), 0);
        crossing.append(range.days(seaZone)).append(' ').append(this.localise("WAR_DAYS"));
        this.navalOrderWindow.setTitle(this.session.uiCatalog().seaZoneName(seaZone));
        this.navalOrderWindow.setRange(presence, crossing);
        this.fillOrders();
        this.navalOrderWindow.setVisible(true);
        this.navalOrderWindow.toFront();
    }

    public void closeOrders() {
        this.orderWindow.setVisible(false);
        this.navalOrderWindow.setVisible(false);
        this.orderProvince = -1;
        this.orderZone = -1;
    }

    public boolean openBattleAt(int provinceIndex, int seaZone) {
        MilitaryOverview overview = this.overviewWatch.response();
        if (overview == null) {
            return false;
        }
        int battle = provinceIndex >= 0 ? this.battleAt(overview, provinceIndex) : this.battleIn(overview, seaZone);
        if (battle < 0) {
            return false;
        }
        this.combatPresenter.open(overview.battleProvince(battle));
        return true;
    }

    private int battleIn(MilitaryOverview overview, int seaZone) {
        ProvinceTable provinces = this.session.uiCatalog().catalog().provinces();
        for (int battle = 0; battle < overview.battleCount(); battle++) {
            if (seaZone >= 0 && provinces.seaZoneIndex(overview.battleProvince(battle)) == seaZone) {
                return battle;
            }
        }
        return -1;
    }

    @Override
    protected void afterRequests(float delta) {
        long version = this.session.uiState().formationSelectionVersion();
        if (version != this.appliedSelection && this.overviewWatch.response() != null) {
            this.appliedSelection = version;
            this.gameFlowHandler.hideTooltip();
            this.closeTargets();
            if (this.orderZone >= 0) {
                this.closeOrders();
            }
            this.applyOverview(this.overviewWatch.response());
        }
    }

    private void fillOrders() {
        boolean naval = this.orderZone >= 0;
        UiList<OrderEntry> list = naval ? this.navalOrderWindow.orders() : this.orderWindow.orders();
        list.setRowCount(this.orderKinds.size());
        if (!naval) {
            for (int row = this.boundOrderRows; row < list.getRowCount(); row++) {
                int bound = row;
                list.row(row).setOnSelect(() -> this.checkOrder(bound));
            }
            this.boundOrderRows = Math.max(this.boundOrderRows, list.getRowCount());
        }
        for (int row = 0; row < this.orderKinds.size(); row++) {
            int kind = this.orderKinds.get(row);
            list.row(row).setOrder(this.localise(this.orderKey(kind)), kind == this.checkedOrder);
        }
        list.layout();
    }

    private void checkOrder(int row) {
        if (row < this.orderKinds.size()) {
            this.checkedOrder = this.orderKinds.get(row);
            this.fillOrders();
        }
    }

    private void acceptOrders() {
        MilitaryOverview overview = this.overviewWatch.response();
        if (this.orderZone >= 0) {
            this.sendOrder(this.zoneId(this.orderZone), this.checkedOrder == ORDER_RAID ? ArmyOrder.RAID : ArmyOrder.PATROL);
        } else if (overview != null && this.orderProvince >= 0) {
            int front = overview.provinceFront(this.orderProvince);
            boolean frontOrder = front >= 0 && (this.checkedOrder == ORDER_HOLD || this.checkedOrder == ORDER_ADVANCE);
            this.sendOrder(frontOrder ? overview.frontId(front) : this.regionId(this.orderProvince), switch (this.checkedOrder) {
                case ORDER_ADVANCE, ORDER_HUNT -> ArmyOrder.ADVANCE;
                case ORDER_GUERRILLA -> ArmyOrder.GUERRILLA;
                default -> ArmyOrder.HOLD;
            });
        }
        this.closeOrders();
    }

    private boolean controlled(int provinceIndex) {
        return this.session.mapView().politicalMap().controller(provinceIndex) == this.session.uiState().playerCountry();
    }

    private int guerrillaAt(MilitaryOverview overview, int provinceIndex) {
        return overview.regionGuerrilla(this.session.uiCatalog().catalog().provinces().regionIndex(provinceIndex));
    }

    private void sendOrder(long targetId, ArmyOrder order) {
        LongList selected = this.session.uiState().selectedFormations();
        if (!selected.isEmpty()) {
            this.session.channel().send(new AssignFormationsCommand(selected.toArray(), targetId, order));
        }
    }

    private long provinceId(int provinceIndex) {
        return this.session.uiCatalog().catalog().provinces().entityId(provinceIndex);
    }

    private long zoneId(int seaZone) {
        return this.session.uiCatalog().catalog().seaZones().entityId(seaZone);
    }

    private long regionId(int provinceIndex) {
        UiCatalog catalog = this.session.uiCatalog();
        return catalog.catalog().regions().entityId(catalog.catalog().provinces().regionIndex(provinceIndex));
    }

    private boolean selectionAdvancesOn(MilitaryOverview overview, int front) {
        LongList selected = this.session.uiState().selectedFormations();
        for (int i = 0; i < selected.size(); i++) {
            int index = overview.indexOfFormation(selected.get(i));
            if (index < 0 || overview.formationFront(index) != front || !overview.formationAdvancing(index)) {
                return false;
            }
        }
        return true;
    }

    private String orderKey(int kind) {
        return switch (kind) {
            case ORDER_ADVANCE -> "WAR_ORDER_ADVANCE";
            case ORDER_STATION -> "WAR_ORDER_STATION";
            case ORDER_GUERRILLA -> "WAR_ORDER_GUERRILLA";
            case ORDER_HUNT -> "WAR_ORDER_HUNT";
            case ORDER_PATROL -> "WAR_ORDER_PATROL";
            case ORDER_RAID -> "WAR_ORDER_RAID";
            default -> "WAR_ORDER_HOLD";
        };
    }

    private void applyOverview(MilitaryOverview overview) {
        if (overview == null) {
            return;
        }
        this.pruneSelection(overview);
        this.fillOutliner(overview);
        this.fillPanel(overview);
    }

    private void pruneSelection(MilitaryOverview overview) {
        UiState uiState = this.session.uiState();
        LongList selected = uiState.selectedFormations();
        for (int i = selected.size() - 1; i >= 0; i--) {
            long formationId = selected.get(i);
            if (!overview.found() || overview.indexOfFormation(formationId) < 0) {
                uiState.deselectFormation(formationId);
            }
        }
    }

    private void fillOutliner(MilitaryOverview overview) {
        this.rowKinds.clear();
        this.rowIndexes.clear();
        int fronts = overview.found() ? overview.frontCount() : 0;
        int battles = overview.found() ? overview.battleCount() : 0;
        this.navalBattles = 0;
        for (int battle = 0; battle < battles; battle++) {
            this.navalBattles += this.isNaval(overview, battle) ? 1 : 0;
        }
        int fleets = overview.found() ? overview.fleetCount() : 0;
        int formations = overview.found() ? overview.formationCount() - fleets : 0;
        int wings = overview.found() ? overview.wingCount() : 0;
        if (this.outliner.showsFronts() && fronts > 0) {
            this.sorted.clear();
            for (int front = 0; front < fronts; front++) {
                this.sorted.add(front);
            }
            this.addRows(ROW_FRONT);
        }
        if (this.outliner.showsBattles() && battles > this.navalBattles) {
            this.sortBattles(overview, battles, false);
            this.addRows(ROW_BATTLE);
        }
        if (this.outliner.showsNavalBattles() && this.navalBattles > 0) {
            this.sortBattles(overview, battles, true);
            this.addRows(ROW_NAVAL_BATTLE);
        }
        if (this.outliner.showsFormations() && formations > 0) {
            this.sortByName(overview, ROW_FORMATION, overview.formationCount());
            this.addRows(ROW_FORMATION);
        }
        if (this.outliner.showsFleets() && fleets > 0) {
            this.sortByName(overview, ROW_FLEET, overview.formationCount());
            this.addRows(ROW_FLEET);
        }
        if (this.outliner.showsWings() && wings > 0) {
            this.sortByName(overview, ROW_WING, wings);
            this.addRows(ROW_WING);
        }
        UiList<OutlinerStandardEntry> list = this.outliner.entries();
        list.setRowCount(this.rowKinds.size());
        this.bindRows(list);
        UiCatalog catalog = this.session.uiCatalog();
        UiState uiState = this.session.uiState();
        for (int row = 0; row < this.rowKinds.size(); row++) {
            int kind = this.rowKinds.get(row);
            int index = this.rowIndexes.get(row);
            OutlinerStandardEntry rowEntry = list.row(row);
            CharArray info = this.info;
            CharArray entry = this.entry;
            info.clear();
            entry.clear();
            switch (kind) {
                case ROW_HEADER -> {
                    info.append(this.localise(this.headerKey(index))).append(" (");
                    info.append(this.headerCount(overview, index)).append(')');
                    rowEntry.setHeader(info);
                }
                case ROW_FRONT -> {
                    this.appendFrontRegion(info, overview, index);
                    this.textFormat.appendFixed(entry, overview.frontOwnStrength(index), 1).append(" / ");
                    this.textFormat.appendFixed(entry, overview.frontEnemyStrength(index), 1);
                    rowEntry.setEntry(info, entry, this.frontSelected(overview, index) ? OutlinerStandardEntry.STYLE_SELECTED : OutlinerStandardEntry.STYLE_NORMAL);
                    rowEntry.setFlag(catalog.flagDrawable(overview.frontEnemy(index)));
                }
                case ROW_BATTLE, ROW_NAVAL_BATTLE -> {
                    float own = this.battleOwnStrength(overview, index);
                    float enemy = this.battleEnemyStrength(overview, index);
                    info.append(catalog.provinceName(overview.battleProvince(index)));
                    this.textFormat.appendFixed(entry, own, 1).append(" / ");
                    this.textFormat.appendFixed(entry, enemy, 1);
                    rowEntry.setEntry(info, entry, own >= enemy ? OutlinerStandardEntry.STYLE_GOOD : OutlinerStandardEntry.STYLE_BAD);
                    rowEntry.setActivity(ACTIVITY_COMBAT);
                }
                case ROW_FLEET -> {
                    info.append(this.formationName(overview, index));
                    int zone = overview.formationZone(index);
                    entry.append(zone >= 0 ? catalog.seaZoneName(zone) : catalog.provinceName(overview.formationBase(index)));
                    rowEntry.setEntry(info, entry, uiState.formationSelected(overview.formationId(index)) ? OutlinerStandardEntry.STYLE_SELECTED : OutlinerStandardEntry.STYLE_NORMAL);
                    rowEntry.setActivity(this.activity(overview, index));
                }
                case ROW_WING -> {
                    info.append(this.rowName(overview, kind, index));
                    entry.append(catalog.provinceName(overview.wingProvince(index)));
                    rowEntry.setEntry(info, entry, OutlinerStandardEntry.STYLE_NORMAL);
                    rowEntry.setActivity(0);
                }
                default -> {
                    info.append(this.formationName(overview, index));
                    this.appendState(entry, overview, index);
                    rowEntry.setEntry(info, entry, uiState.formationSelected(overview.formationId(index)) ? OutlinerStandardEntry.STYLE_SELECTED : OutlinerStandardEntry.STYLE_NORMAL);
                    rowEntry.setActivity(this.activity(overview, index));
                }
            }
        }
        list.layout();
        this.outliner.fitRows(this.rowKinds.size() * OUTLINER_ROW_HEIGHT);
        this.placeOutliner();
    }

    private void placeOutliner() {
        this.outliner.setPosition(this.stageWidth - OUTLINER_FROM_RIGHT, this.stageHeight - OUTLINER_TOP - this.outliner.getHeight());
    }

    private void addRows(int kind) {
        this.rowKinds.add(ROW_HEADER);
        this.rowIndexes.add(kind);
        for (int i = 0; i < this.sorted.size(); i++) {
            this.rowKinds.add(kind);
            this.rowIndexes.add(this.sorted.get(i));
        }
    }

    private boolean isNaval(MilitaryOverview overview, int battle) {
        return this.session.uiCatalog().catalog().provinces().isSea(overview.battleProvince(battle));
    }

    private void sortBattles(MilitaryOverview overview, int battles, boolean naval) {
        this.sorted.clear();
        UiCatalog catalog = this.session.uiCatalog();
        for (int battle = 0; battle < battles; battle++) {
            if (this.isNaval(overview, battle) != naval) {
                continue;
            }
            int position = this.sorted.size();
            while (position > 0) {
                int other = this.sorted.get(position - 1);
                int byDay = Integer.compare(overview.battleStartDay(other), overview.battleStartDay(battle));
                if (byDay < 0 || (byDay == 0 && compareNatural(catalog.provinceName(overview.battleProvince(other)), catalog.provinceName(overview.battleProvince(battle))) <= 0)) {
                    break;
                }
                position--;
            }
            this.sorted.insert(position, battle);
        }
    }

    private void sortByName(MilitaryOverview overview, int kind, int count) {
        this.sorted.clear();
        for (int index = 0; index < count; index++) {
            if (kind != ROW_WING && overview.formationFleet(index) != (kind == ROW_FLEET)) {
                continue;
            }
            String name = this.rowName(overview, kind, index);
            int position = this.sorted.size();
            while (position > 0 && compareNatural(this.rowName(overview, kind, this.sorted.get(position - 1)), name) > 0) {
                position--;
            }
            this.sorted.insert(position, index);
        }
    }

    private String rowName(MilitaryOverview overview, int kind, int index) {
        String nameId = kind == ROW_WING ? overview.wingName(index) : overview.formationName(index);
        return this.uiContext.getLocalisation().getOrDefault(nameId, nameId);
    }

    private static int compareNatural(String left, String right) {
        int i = 0;
        int j = 0;
        while (i < left.length() && j < right.length()) {
            char a = left.charAt(i);
            char b = right.charAt(j);
            if (Character.isDigit(a) && Character.isDigit(b)) {
                long first = 0;
                while (i < left.length() && Character.isDigit(left.charAt(i))) {
                    first = first * 10 + (left.charAt(i++) - '0');
                }
                long second = 0;
                while (j < right.length() && Character.isDigit(right.charAt(j))) {
                    second = second * 10 + (right.charAt(j++) - '0');
                }
                if (first != second) {
                    return Long.compare(first, second);
                }
                continue;
            }
            if (a != b) {
                return Character.compare(a, b);
            }
            i++;
            j++;
        }
        return Integer.compare(left.length() - i, right.length() - j);
    }

    private void bindRows(UiList<OutlinerStandardEntry> list) {
        for (int row = this.boundRows; row < list.getRowCount(); row++) {
            int bound = row;
            list.row(row).setOnSelect(() -> this.selectRow(bound));
        }
        this.boundRows = Math.max(this.boundRows, list.getRowCount());
    }

    private void selectRow(int row) {
        MilitaryOverview overview = this.overviewWatch.response();
        if (overview == null || row >= this.rowKinds.size()) {
            return;
        }
        int index = this.rowIndexes.get(row);
        UiState uiState = this.session.uiState();
        switch (this.rowKinds.get(row)) {
            case ROW_FRONT -> {
                uiState.clearFormations();
                for (int f = 0; f < overview.formationCount(); f++) {
                    if (overview.formationFront(f) == index) {
                        uiState.selectFormation(overview.formationId(f), true);
                    }
                }
                this.moveTo(overview.frontProvince(index));
            }
            case ROW_BATTLE, ROW_NAVAL_BATTLE -> {
                this.combatPresenter.open(overview.battleProvince(index));
                this.moveTo(overview.battleProvince(index));
            }
            case ROW_FORMATION, ROW_FLEET -> {
                boolean add = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)
                    || Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);
                uiState.selectFormation(overview.formationId(index), add);
                this.moveTo(overview.formationProvince(index));
            }
            case ROW_WING -> this.moveTo(overview.wingProvince(index));
            default -> {
            }
        }
    }

    private void confirmDisband() {
        this.closeDisbandConfirm();
        this.disbandIds.clear();
        this.disbandIds.addAll(this.session.uiState().selectedFormations());
        this.gameFlowHandler.hideTooltip();
        TextureRegion flag = this.session.uiCatalog().flag(this.session.uiState().playerCountry());
        this.disbandConfirm = new DefaultConfirm(this.confirmUi, "WAR_DISBAND_TITLE", "WAR_DISBAND_DESC", flag, flag, this);
        this.disbandConfirm.setPosition((this.confirmLayer.getWidth() - this.disbandConfirm.getWidth()) / 2f, (this.confirmLayer.getHeight() - this.disbandConfirm.getHeight()) / 2f);
        this.confirmLayer.addActor(this.disbandConfirm);
        this.confirmLayer.setVisible(true);
        this.confirmLayer.toFront();
    }

    private void closeDisbandConfirm() {
        if (this.disbandConfirm != null) {
            this.disbandConfirm.remove();
            this.disbandConfirm = null;
        }
        this.confirmLayer.setVisible(false);
    }

    @Override
    public void onOkClicked() {
        for (int i = 0; i < this.disbandIds.size(); i++) {
            this.session.channel().send(new DisbandFormationCommand(this.disbandIds.get(i)));
        }
        this.closeDisbandConfirm();
        this.session.uiState().clearFormations();
    }

    @Override
    public void onCancelClicked() {
        this.closeDisbandConfirm();
    }

    private void fillPanel(MilitaryOverview overview) {
        LongList selected = this.session.uiState().selectedFormations();
        boolean wasEmpty = !this.unitPanel.isVisible() && !this.multiPanel.isVisible();
        boolean single = selected.size() == 1;
        this.unitPanel.setVisible(single);
        this.multiPanel.setVisible(selected.size() > 1);
        if (selected.isEmpty()) {
            if (!wasEmpty) {
                this.gameFlowHandler.hideTooltip();
            }
            this.closeOrders();
            this.closeTargets();
            return;
        }
        if (wasEmpty) {
            this.provincePanelPresenter.close();
        }
        this.scanSelection(overview, selected);
        if (single) {
            int index = overview.indexOfFormation(selected.get(0));
            this.fillUnitPanel(overview, index);
            this.unitPanel.setDisbandable(overview.formationState(index) != MilitaryOverview.IN_BATTLE);
            this.fillBrigades(overview, index);
            this.fillOrderButtons(overview, selected, this.unitPanel.orders());
        } else {
            this.fillMultiPanel(overview, selected);
            this.fillOrderButtons(overview, selected, this.multiPanel.orders());
        }
        if (this.orderTargets.isVisible()) {
            this.fillTargets(overview);
        }
        this.applyHighlight(overview);
    }

    private void fillOrderButtons(MilitaryOverview overview, LongList selected, UnitOrders orders) {
        int current = UnitOrders.NONE;
        if (this.selectionFleet) {
            current = this.selectionZone < 0 ? UnitOrders.STATION : this.selectionRaiding ? UnitOrders.ADVANCE : UnitOrders.HOLD;
        } else if (this.selectionOrdered) {
            current = this.selectionFront < 0 ? UnitOrders.STATION : this.selectionAdvancing ? UnitOrders.ADVANCE : UnitOrders.HOLD;
        }
        orders.setOrders(current, overview.frontCount() > 0, this.selectionFleet);
        int index = overview.indexOfFormation(selected.get(0));
        int battle = selected.size() == 1 && overview.formationState(index) == MilitaryOverview.IN_BATTLE ? this.battleAt(overview, overview.formationProvince(index)) : -1;
        CharArray balance = this.extra;
        balance.clear();
        boolean sea = this.selectionFleet && this.selectionZone >= 0 && overview.zoneEnemyForce(this.selectionZone) > 0f;
        if (battle < 0 && this.selectionFront < 0 && !sea) {
            float men = 0f;
            float fullMen = 0f;
            for (int i = 0; i < selected.size(); i++) {
                int formation = overview.indexOfFormation(selected.get(i));
                men += overview.formationMen(formation);
                fullMen += overview.formationFullMen(formation);
            }
            float share = men / fullMen;
            balance.append(this.localise("WAR_STRENGTH")).append(" : ");
            this.textFormat.appendPercent(balance, share, 0);
            orders.setBalance(balance, share);
            return;
        }
        float own = battle >= 0 ? this.battleOwnStrength(overview, battle) : sea ? overview.zoneOwnForce(this.selectionZone) : overview.frontOwnStrength(this.selectionFront);
        float enemy = battle >= 0 ? this.battleEnemyStrength(overview, battle) : sea ? overview.zoneEnemyForce(this.selectionZone) : overview.frontEnemyStrength(this.selectionFront);
        balance.append(this.localise(battle >= 0 ? "WAR_BALANCE_BATTLE" : sea ? "WAR_BALANCE_SEA" : "WAR_BALANCE_FRONT")).append(" : ");
        this.textFormat.appendFixed(balance, own, 1).append(' ').append(this.localise("WAR_POWER_AGAINST")).append(' ');
        this.textFormat.appendFixed(balance, enemy, 1);
        orders.setBalance(balance, own + enemy == 0f ? 0f : own / (own + enemy));
    }

    private void chooseOrder(int order) {
        if (this.orderTargets.isVisible() && this.targetOrder == order) {
            this.closeTargets();
            return;
        }
        this.closeOrders();
        this.gameFlowHandler.hideTooltip();
        this.targetOrder = order;
        this.fillTargets(this.overviewWatch.response());
    }

    private void fillTargets(MilitaryOverview overview) {
        this.targetIds.clear();
        this.sorted.clear();
        boolean station = this.targetOrder == UnitOrders.STATION;
        boolean inPlace = station && this.session.uiState().selectedFormations().size() > 1;
        boolean zones = this.selectionFleet && !station;
        if (zones) {
            this.sortZones();
            for (int i = 0; i < this.sorted.size(); i++) {
                this.targetIds.add(this.zoneId(this.sorted.get(i)));
            }
        } else if (this.selectionFleet) {
            this.sortPorts(overview);
            for (int i = 0; i < this.sorted.size(); i++) {
                this.targetIds.add(this.provinceId(this.sorted.get(i)));
            }
        } else if (station) {
            this.sortRegions(overview);
            if (inPlace) {
                this.targetIds.add(NO_TARGET);
            }
            for (int i = 0; i < this.sorted.size(); i++) {
                this.targetIds.add(this.session.uiCatalog().catalog().regions().entityId(this.sorted.get(i)));
            }
        } else {
            for (int front = 0; front < overview.frontCount(); front++) {
                this.targetIds.add(overview.frontId(front));
            }
        }
        if (this.targetIds.isEmpty()) {
            this.closeTargets();
            return;
        }
        UiList<StanceChange> list = this.orderTargets.targets();
        list.setRowCount(this.targetIds.size());
        for (int row = this.boundTargetRows; row < list.getRowCount(); row++) {
            int bound = row;
            list.row(row).setOnSelect(() -> this.chooseTarget(bound));
            list.row(row).setOnHover(() -> this.highlightTarget(this.overviewWatch.response(), this.targetIds.get(bound)), () -> this.highlightTarget(this.overviewWatch.response(), NO_TARGET));
        }
        this.boundTargetRows = Math.max(this.boundTargetRows, list.getRowCount());
        for (int row = 0; row < this.targetIds.size(); row++) {
            CharArray name = this.info;
            name.clear();
            if (zones) {
                int zone = this.sorted.get(row);
                FleetRange range = this.rangeWatch.response();
                name.append(this.session.uiCatalog().seaZoneName(zone)).append("  (").append(this.localise("WAR_PRESENCE")).append(' ');
                this.textFormat.appendPercent(name, range.presence(zone), 0).append(", ").append(range.days(zone)).append(' ').append(this.localise("WAR_DAYS")).append(')');
                list.row(row).setStance(name, zone == this.selectionZone);
            } else if (this.selectionFleet) {
                int port = this.sorted.get(row);
                int controller = this.session.mapView().politicalMap().controller(port);
                name.append(this.session.uiCatalog().provinceName(port));
                if (controller != this.session.uiState().playerCountry()) {
                    name.append(" - ").append(this.session.uiCatalog().countryName(controller));
                }
                list.row(row).setStance(name, port == this.selectionBase);
            } else if (!station) {
                this.appendFrontName(name, overview, row);
                this.textFormat.appendFixed(name.append("  ("), overview.frontOwnStrength(row), 1).append(" / ");
                this.textFormat.appendFixed(name, overview.frontEnemyStrength(row), 1).append(')');
                list.row(row).setStance(name, this.selectionOrdered && row == this.selectionFront);
            } else if (inPlace && row == 0) {
                list.row(row).setStance(name.append(this.localise("WAR_STATION_IN_PLACE")), false);
            } else {
                int region = this.sorted.get(inPlace ? row - 1 : row);
                name.append(this.session.uiCatalog().regionName(region));
                if (overview.regionGuerrilla(region) == MilitaryOverview.REGION_GUERRILLA_ALLOWED) {
                    this.textFormat.appendPercent(name.append("  (").append(this.localise("WAR_STATE_GUERRILLA")).append(", ").append(this.localise("WAR_GUERRILLA_SUPPORT")).append(' '), overview.regionSupport(region), 0).append(')');
                }
                list.row(row).setStance(name, this.selectionOrdered && region == this.selectionRegion);
            }
        }
        list.layout();
        this.orderTargets.fit(this.localise(UnitOrders.key(this.targetOrder, this.selectionFleet)), this.targetIds.size(), TARGETS_LEFT, this.stageHeight - TARGETS_TOP);
        this.showTargets(true);
        this.orderTargets.toFront();
    }

    private void sortZones() {
        FleetRange range = this.rangeWatch.response();
        for (int zone = 0; zone < this.session.uiCatalog().catalog().seaZones().size(); zone++) {
            if (!this.reachable(zone)) {
                continue;
            }
            int position = this.sorted.size();
            while (position > 0 && range.presence(this.sorted.get(position - 1)) < range.presence(zone)) {
                position--;
            }
            this.sorted.insert(position, zone);
        }
    }

    private void sortPorts(MilitaryOverview overview) {
        ProvinceTable provinces = this.session.uiCatalog().catalog().provinces();
        int from = overview.formationProvince(overview.indexOfFormation(this.session.uiState().selectedFormations().get(0)));
        for (int i = 0; i < overview.portCount(); i++) {
            int port = overview.port(i);
            int distance = squaredDistance(provinces, from, port);
            int position = this.sorted.size();
            while (position > 0 && squaredDistance(provinces, from, this.sorted.get(position - 1)) > distance) {
                position--;
            }
            this.sorted.insert(position, port);
        }
    }

    private void sortRegions(MilitaryOverview overview) {
        ProvinceTable provinces = this.session.uiCatalog().catalog().provinces();
        PoliticalMap politicalMap = this.session.mapView().politicalMap();
        int player = this.session.uiState().playerCountry();
        int from = overview.formationProvince(overview.indexOfFormation(this.session.uiState().selectedFormations().get(0)));
        this.regionDistances.clear();
        for (int region = 0; region < this.session.uiCatalog().catalog().regions().size(); region++) {
            this.regionDistances.add(Integer.MAX_VALUE);
        }
        for (int province = 0; province < provinces.size(); province++) {
            int region = provinces.regionIndex(province);
            if (politicalMap.controller(province) == player || overview.regionGuerrilla(region) == MilitaryOverview.REGION_GUERRILLA_ALLOWED) {
                this.regionDistances.set(region, Math.min(this.regionDistances.get(region), squaredDistance(provinces, from, province)));
            }
        }
        for (int region = 0; region < this.regionDistances.size(); region++) {
            int distance = this.regionDistances.get(region);
            if (distance == Integer.MAX_VALUE) {
                continue;
            }
            int position = this.sorted.size();
            while (position > 0 && this.regionDistances.get(this.sorted.get(position - 1)) > distance) {
                position--;
            }
            this.sorted.insert(position, region);
        }
    }

    private static int squaredDistance(ProvinceTable provinces, int from, int to) {
        int across = Math.abs(provinces.positionX(from) - provinces.positionX(to));
        int dx = Math.min(across, WORLD_WIDTH - across);
        int dy = provinces.positionY(from) - provinces.positionY(to);
        return dx * dx + dy * dy;
    }

    private void chooseTarget(int row) {
        long targetId = this.targetIds.get(row);
        if (this.selectionFleet) {
            this.sendOrder(targetId, this.targetOrder == UnitOrders.STATION ? ArmyOrder.HOLD : this.targetOrder == UnitOrders.ADVANCE ? ArmyOrder.RAID : ArmyOrder.PATROL);
        } else if (targetId == NO_TARGET) {
            this.stationSelected();
        } else {
            MilitaryOverview overview = this.overviewWatch.response();
            int region = this.session.uiCatalog().catalog().regions().indexOf(targetId);
            boolean guerrilla = this.targetOrder == UnitOrders.STATION && overview.regionGuerrilla(region) == MilitaryOverview.REGION_GUERRILLA_ALLOWED;
            this.sendOrder(targetId, guerrilla ? ArmyOrder.GUERRILLA : this.targetOrder == UnitOrders.ADVANCE ? ArmyOrder.ADVANCE : ArmyOrder.HOLD);
        }
        this.closeTargets();
    }

    private void showTargets(boolean shown) {
        this.orderTargets.setVisible(shown);
    }

    private void closeTargets() {
        this.showTargets(false);
        this.targetOrder = UnitOrders.NONE;
        this.highlightTarget(this.overviewWatch.response(), NO_TARGET);
    }

    private void stationSelected() {
        MilitaryOverview overview = this.overviewWatch.response();
        LongList selected = this.session.uiState().selectedFormations();
        for (int i = 0; i < selected.size(); i++) {
            long formationId = selected.get(i);
            int index = overview.indexOfFormation(formationId);
            this.session.channel().send(new AssignFormationsCommand(new long[]{formationId}, this.selectionFleet ? this.provinceId(overview.formationBase(index)) : this.regionId(overview.formationProvince(index)), ArmyOrder.HOLD));
        }
    }

    private void showOrderTooltip(int zone) {
        if (this.orderTargets.isVisible()) {
            return;
        }
        this.tooltip.clear();
        this.tooltip.append(this.localise(switch (zone) {
            case UnitOrders.HOLD -> this.selectionFleet ? "WAR_TIP_PATROL" : "WAR_TIP_HOLD";
            case UnitOrders.ADVANCE -> this.selectionFleet ? "WAR_TIP_RAID" : "WAR_TIP_ADVANCE";
            case UnitOrders.STATION -> this.selectionFleet ? "WAR_TIP_FLEET_BASE" : "WAR_TIP_STATION";
            default -> "WAR_TIP_BALANCE";
        }).replace("\\n", "\n"));
        if (zone != UnitOrders.BALANCE && (!this.selectionFleet || zone != UnitOrders.STATION)) {
            this.tooltip.append('\n').append(this.localise("WAR_TIP_TARGET"));
        }
        this.gameFlowHandler.showTooltip(this.tooltip.toString());
    }

    private void showUnitTooltip(int zone) {
        MilitaryOverview overview = this.overviewWatch.response();
        LongList selected = this.session.uiState().selectedFormations();
        if (selected.isEmpty()) {
            return;
        }
        int index = overview.indexOfFormation(selected.get(0));
        CharArray tooltip = this.tooltip;
        tooltip.clear();
        tooltip.append(this.localise(switch (zone) {
            case UnitPanel.HOVER_STRENGTH -> "WAR_TIP_STRENGTH";
            case UnitPanel.HOVER_EXPERIENCE -> "WAR_TIP_EXPERIENCE";
            case UnitPanel.HOVER_ATTACK -> "WAR_TIP_ATTACK";
            case UnitPanel.HOVER_DEFENCE -> "WAR_TIP_DEFENCE";
            case UnitPanel.HOVER_ORGANISATION -> "WAR_TIP_ORGANISATION";
            case UnitPanel.HOVER_SPEED -> "WAR_TIP_SPEED";
            case UnitPanel.HOVER_SUPPLY -> "WAR_TIP_SUPPLY";
            case UnitPanel.HOVER_RECRUITS -> "WAR_TIP_RECRUITS";
            case UnitPanel.HOVER_LOCATION -> this.selectionFleet ? "WAR_TIP_FLEET_LOCATION" : "WAR_TIP_LOCATION";
            default -> this.selectionFleet ? "WAR_TIP_FLEET_CANCEL" : "WAR_TIP_CANCEL";
        }).replace("\\n", "\n"));
        switch (zone) {
            case UnitPanel.HOVER_STRENGTH -> tooltip.append("\n").append(Math.round(overview.formationMen(index))).append(" / ").append(Math.round(overview.formationFullMen(index)));
            case UnitPanel.HOVER_EXPERIENCE -> this.textFormat.appendPercent(tooltip.append("\n"), overview.formationExperience(index), 0);
            case UnitPanel.HOVER_ORGANISATION -> this.textFormat.appendPercent(tooltip.append("\n"), overview.formationOrganisation(index), 0);
            case UnitPanel.HOVER_SUPPLY -> this.textFormat.appendPercent(tooltip.append("\n"), overview.supply(), 0);
            case UnitPanel.HOVER_RECRUITS -> this.textFormat.appendPercent(tooltip.append("\n"), overview.recruits(), 0);
            default -> {
            }
        }
        this.gameFlowHandler.showTooltip(tooltip.toString());
    }

    private void showBrigadeTooltip(int row) {
        MilitaryOverview overview = this.overviewWatch.response();
        LongList selected = this.session.uiState().selectedFormations();
        if (selected.size() != 1) {
            return;
        }
        int unit = this.brigadeUnit(overview, overview.indexOfFormation(selected.get(0)), row);
        if (unit < 0) {
            return;
        }
        CharArray tooltip = this.tooltip;
        tooltip.clear();
        tooltip.append(this.localise(overview.unitName(unit))).append("\n").append(this.localise(overview.unitType(unit)));
        tooltip.append("\n").append(this.localise("WAR_STRENGTH")).append(" : ").append(Math.round(overview.unitMen(unit))).append(" (");
        this.textFormat.appendPercent(tooltip, overview.unitStrength(unit), 0).append(")\n").append(this.localise("WAR_ORGANISATION")).append(" : ");
        this.textFormat.appendPercent(tooltip, overview.unitOrganisation(unit), 0).append("\n").append(this.localise("WAR_EXPERIENCE")).append(" : ");
        this.textFormat.appendPercent(tooltip, overview.unitExperience(unit), 0);
        this.gameFlowHandler.showTooltip(tooltip.toString());
    }

    private int brigadeUnit(MilitaryOverview overview, int formation, int row) {
        int position = 0;
        for (int unit = 0; unit < overview.unitCount(); unit++) {
            if (overview.unitFormation(unit) == formation && position++ == row) {
                return unit;
            }
        }
        return -1;
    }

    private void fillBrigades(MilitaryOverview overview, int index) {
        UiList<UnitBrigade> list = this.unitPanel.brigades();
        list.setRowCount(overview.formationUnits(index));
        for (int row = this.boundBrigadeRows; row < list.getRowCount(); row++) {
            int bound = row;
            list.row(row).onHover(() -> this.showBrigadeTooltip(bound), this.gameFlowHandler::hideTooltip);
        }
        this.boundBrigadeRows = Math.max(this.boundBrigadeRows, list.getRowCount());
        int row = 0;
        for (int unit = 0; unit < overview.unitCount(); unit++) {
            if (overview.unitFormation(unit) != index) {
                continue;
            }
            CharArray men = this.entry;
            men.clear();
            this.textFormat.appendCompact(men, Math.round(overview.unitMen(unit)));
            list.row(row).setUnit(this.drawables.smallCounter(overview.unitType(unit)), this.localise(overview.unitName(unit)), men, overview.unitStrength(unit), overview.unitOrganisation(unit));
            row++;
        }
        list.layout();
    }

    private String mainType(MilitaryOverview overview, int formation) {
        this.typeCounts.clear();
        String mainType = null;
        for (int unit = 0; unit < overview.unitCount(); unit++) {
            if (overview.unitFormation(unit) != formation) {
                continue;
            }
            String type = overview.unitType(unit);
            this.typeCounts.getAndIncrement(type, 0, 1);
            if (mainType == null || this.typeCounts.get(type) > this.typeCounts.get(mainType)) {
                mainType = type;
            }
        }
        return mainType;
    }

    private static int stars(float experience) {
        return Math.min((int) (experience * MAXIMUM_STARS), MAXIMUM_STARS);
    }

    private void fillMultiPanel(MilitaryOverview overview, LongList selected) {
        CharArray info = this.info;
        info.clear();
        info.append(selected.size()).append(' ').append(this.localise("WAR_SELECTED_FORMATIONS"));
        this.multiPanel.setDescription(info);
        UiList<MultiUnitSelect> list = this.multiPanel.units();
        list.setRowCount(selected.size());
        float maximum = this.stageHeight - UNIT_PANEL_TOP - MultiUnitPanel.UNIT_LIST_Y - SCREEN_MARGIN;
        float listHeight = Math.max(Math.min(selected.size() * UNIT_LIST_STEP, maximum), UNIT_ROW_HEIGHT);
        this.multiPanel.setUnitListHeight(listHeight);
        this.bindPanelRows(list);
        UiCatalog catalog = this.session.uiCatalog();
        float men = 0f;
        float organisation = 0f;
        int units = 0;
        int battle = 0;
        int advance = 0;
        int enRoute = 0;
        int routed = 0;
        int hold = 0;
        int garrison = 0;
        for (int row = 0; row < selected.size(); row++) {
            int index = overview.indexOfFormation(selected.get(row));
            CharArray location = this.info;
            CharArray amount = this.entry;
            location.clear();
            amount.clear();
            int provinceIndex = overview.formationProvince(index);
            if (provinceIndex >= 0) {
                location.append(catalog.provinceName(provinceIndex)).append(" - ");
            }
            this.appendState(location, overview, index);
            this.textFormat.appendCompact(amount, Math.round(overview.formationMen(index)));
            int formationUnits = overview.formationUnits(index);
            float strengthShare = formationUnits == 0 ? 0f : overview.formationStrength(index) / formationUnits;
            MultiUnitSelect select = list.row(row);
            select.setFormation(this.drawables.counter(this.mainType(overview, index)), overview.formationFleet(index), stars(overview.formationExperience(index)), this.formationName(overview, index), location, amount, strengthShare, overview.formationOrganisation(index));
            int activity = this.activity(overview, index);
            select.setActivity(activity);
            men += overview.formationMen(index);
            organisation += overview.formationOrganisation(index) * formationUnits;
            units += formationUnits;
            switch (activity) {
                case ACTIVITY_COMBAT -> battle++;
                case ACTIVITY_ADVANCING -> advance++;
                case ACTIVITY_MOVING -> enRoute++;
                case ACTIVITY_ROUTED -> routed++;
                case ACTIVITY_HOLDING -> hold++;
                default -> garrison++;
            }
        }
        list.layout();
        this.multiPanel.setSlotCount(MultiUnitPanel.SLOT_BATTLE, battle);
        this.multiPanel.setSlotCount(MultiUnitPanel.SLOT_ADVANCE, advance);
        this.multiPanel.setSlotCount(MultiUnitPanel.SLOT_EN_ROUTE, enRoute);
        this.multiPanel.setSlotCount(MultiUnitPanel.SLOT_ROUTED, routed);
        this.multiPanel.setSlotCount(MultiUnitPanel.SLOT_HOLD, hold);
        this.multiPanel.setSlotCount(MultiUnitPanel.SLOT_GARRISON, garrison);
        CharArray summary = this.extra;
        summary.clear();
        this.textFormat.appendCompact(summary, Math.round(men)).append(' ').append(this.localise("WAR_MEN")).append(" - ").append(this.localise("WAR_ORGANISATION_SHORT")).append(' ');
        this.textFormat.appendPercent(summary, units == 0 ? 0f : organisation / units, 0);
        CharArray assignment = this.detail;
        assignment.clear();
        if (this.selectionFront >= 0) {
            assignment.append(this.localise("WAR_FRONT")).append(" : ");
            this.appendFrontRegion(assignment, overview, this.selectionFront);
        } else if (this.selectionRegion >= 0) {
            assignment.append(this.localise("WAR_REGION")).append(" : ").append(this.session.uiCatalog().regionName(this.selectionRegion));
        } else if (this.selectionZone >= 0) {
            assignment.append(this.localise("WAR_SEA")).append(" : ").append(this.session.uiCatalog().seaZoneName(this.selectionZone));
        } else if (this.selectionBase >= 0) {
            assignment.append(this.localise("WAR_FLEET_BASE")).append(" : ").append(this.session.uiCatalog().provinceName(this.selectionBase));
        } else {
            assignment.append(this.localise("WAR_SEVERAL_ASSIGNMENTS"));
        }
        this.multiPanel.setSummary(summary, assignment);
    }

    private void fillUnitPanel(MilitaryOverview overview, int index) {
        UiCatalog catalog = this.session.uiCatalog();
        CharArray location = this.info;
        CharArray men = this.entry;
        location.clear();
        men.clear();
        int provinceIndex = overview.formationProvince(index);
        if (provinceIndex >= 0) {
            location.append(catalog.provinceName(provinceIndex));
        }
        this.textFormat.appendCompact(men, Math.round(overview.formationMen(index)));
        int units = overview.formationUnits(index);
        float organisationShare = overview.formationOrganisation(index);
        float strengthShare = units == 0 ? 0f : overview.formationStrength(index) / units;
        this.unitPanel.setUnit(this.drawables.counter(this.mainType(overview, index)), overview.formationFleet(index), this.formationName(overview, index), location, men, strengthShare, organisationShare);
        CharArray experience = this.info;
        CharArray attack = this.entry;
        CharArray defence = this.detail;
        CharArray organisation = this.date;
        CharArray speed = this.extra;
        experience.clear();
        attack.clear();
        defence.clear();
        organisation.clear();
        speed.clear();
        experience.append(this.localise("WAR_EXPERIENCE")).append(' ');
        this.textFormat.appendPercent(experience, overview.formationExperience(index), 0);
        this.textFormat.appendFixed(attack, overview.formationAttack(index), 0);
        this.textFormat.appendFixed(defence, overview.formationDefence(index), 0);
        this.textFormat.appendPercent(organisation, organisationShare, 0);
        if (units > 0) {
            this.textFormat.appendFixed(speed, overview.formationSpeed(index), 0).append(' ').append(this.localise(this.selectionFleet ? "WAR_SPEED_KNOTS" : "WAR_SPEED_UNIT"));
        }
        this.unitPanel.setStatistics(experience, stars(overview.formationExperience(index)), attack, defence, organisation, speed);
        this.unitPanel.setReinforcement(overview.supply(), overview.recruits());
        CharArray state = this.info;
        CharArray assignment = this.extra;
        state.clear();
        assignment.clear();
        this.appendStateName(state, overview, index);
        this.appendAssignment(assignment, overview, index);
        this.unitPanel.setState(this.activity(overview, index), state, assignment);
        CharArray order = this.info;
        CharArray movement = this.extra;
        order.clear();
        movement.clear();
        order.append(this.localise("WAR_ORDER_CURRENT")).append(" : ").append(this.localise(this.orderName(overview, index)));
        FormationRoutes routes = this.session.mapView().routes();
        int route = routes == null ? -1 : routes.indexOfFormation(overview.formationId(index));
        if (route >= 0) {
            movement.append(this.localise("WAR_MOVE_TO")).append(' ').append(catalog.provinceName(routes.destination(route))).append(" - ").append(this.localise("WAR_ARRIVAL")).append(' ');
            movement.append(this.dateText.format(this.date, routes.arrivalDay(route)));
        } else if (overview.formationState(index) == MilitaryOverview.IN_BATTLE) {
            movement.append(this.localise(this.selectionFleet ? "WAR_BATTLE_SEA" : "WAR_BATTLE_OF")).append(' ').append(catalog.provinceName(provinceIndex));
        } else if (overview.formationState(index) == MilitaryOverview.AT_SEA) {
            this.textFormat.appendPercent(movement.append(this.localise("WAR_PRESENCE")).append(" : "), overview.formationPresence(index), 0);
        } else {
            movement.append(this.localise(this.haltReason(overview, index)));
        }
        this.unitPanel.setOrder(order, movement, route >= 0 || overview.formationZone(index) >= 0);
    }

    private String haltReason(MilitaryOverview overview, int index) {
        if (this.selectionFleet) {
            return overview.formationState(index) == MilitaryOverview.IN_REPAIR ? "WAR_MOVE_REPAIR" : "WAR_STATE_PORT";
        }
        int front = overview.formationFront(index);
        int region = overview.formationRegion(index);
        int provinceIndex = overview.formationProvince(index);
        if (!overview.formationOrdered(index) || provinceIndex < 0 || front < 0 && region < 0) {
            return "WAR_MOVE_NONE";
        }
        if (front >= 0) {
            return overview.provinceFront(provinceIndex) == front ? "WAR_MOVE_ON_FRONT" : "WAR_MOVE_FRONT_UNREACHABLE";
        }
        return this.session.uiCatalog().catalog().provinces().regionIndex(provinceIndex) == region ? "WAR_MOVE_IN_REGION" : "WAR_MOVE_UNREACHABLE";
    }

    private String orderName(MilitaryOverview overview, int index) {
        if (!overview.formationOrdered(index)) {
            return "WAR_ORDER_NONE";
        }
        if (overview.formationFleet(index)) {
            return overview.formationZone(index) < 0 ? "WAR_ORDER_FLEET_BASE" : overview.formationRaiding(index) ? "WAR_ORDER_RAID" : "WAR_ORDER_PATROL";
        }
        if (overview.formationGuerrilla(index)) {
            return "WAR_ORDER_GUERRILLA";
        }
        if (overview.formationFront(index) < 0) {
            return overview.formationAdvancing(index) ? "WAR_ORDER_HUNT" : "WAR_ORDER_STATION";
        }
        return overview.formationAdvancing(index) ? "WAR_ORDER_ADVANCE" : "WAR_ORDER_HOLD";
    }

    private void scanSelection(MilitaryOverview overview, LongList selected) {
        int front = overview.formationFront(overview.indexOfFormation(selected.get(0)));
        int region = overview.formationRegion(overview.indexOfFormation(selected.get(0)));
        int base = overview.formationBase(overview.indexOfFormation(selected.get(0)));
        int zone = overview.formationZone(overview.indexOfFormation(selected.get(0)));
        boolean fleet = true;
        boolean raiding = true;
        boolean advancing = true;
        boolean ordered = true;
        for (int i = 0; i < selected.size(); i++) {
            int index = overview.indexOfFormation(selected.get(i));
            front = overview.formationFront(index) == front ? front : -1;
            region = overview.formationRegion(index) == region ? region : -1;
            base = overview.formationBase(index) == base ? base : -1;
            zone = overview.formationZone(index) == zone ? zone : -1;
            raiding &= overview.formationRaiding(index);
            fleet &= overview.formationFleet(index);
            advancing &= overview.formationAdvancing(index);
            ordered &= overview.formationOrdered(index);
        }
        this.selectionFront = front;
        this.selectionRegion = region;
        this.selectionBase = base;
        this.selectionZone = zone;
        this.selectionRaiding = raiding;
        this.selectionFleet = fleet;
        this.selectionAdvancing = advancing;
        this.selectionOrdered = ordered && (front >= 0 || region >= 0);
    }

    private int battleAt(MilitaryOverview overview, int provinceIndex) {
        for (int battle = 0; battle < overview.battleCount(); battle++) {
            if (overview.battleProvince(battle) == provinceIndex) {
                return battle;
            }
        }
        return -1;
    }

    private float battleOwnStrength(MilitaryOverview overview, int battle) {
        return overview.battlePlayerAttacks(battle) ? overview.battleAttackerStrength(battle) : overview.battleDefenderStrength(battle);
    }

    private float battleEnemyStrength(MilitaryOverview overview, int battle) {
        return overview.battlePlayerAttacks(battle) ? overview.battleDefenderStrength(battle) : overview.battleAttackerStrength(battle);
    }

    private int activity(MilitaryOverview overview, int index) {
        return switch (overview.formationState(index)) {
            case MilitaryOverview.EN_ROUTE -> ACTIVITY_MOVING;
            case MilitaryOverview.IN_BATTLE -> ACTIVITY_COMBAT;
            case MilitaryOverview.ROUTED -> ACTIVITY_ROUTED;
            case MilitaryOverview.ON_FRONT -> overview.formationAdvancing(index) ? ACTIVITY_ADVANCING : ACTIVITY_HOLDING;
            default -> ACTIVITY_NONE;
        };
    }

    private void appendAssignment(CharArray out, MilitaryOverview overview, int index) {
        int front = overview.formationFront(index);
        int region = overview.formationRegion(index);
        if (overview.formationZone(index) >= 0) {
            out.append(this.localise("WAR_SEA")).append(" : ").append(this.session.uiCatalog().seaZoneName(overview.formationZone(index)));
        } else if (overview.formationFleet(index)) {
            out.append(this.localise("WAR_FLEET_BASE")).append(" : ").append(this.session.uiCatalog().provinceName(overview.formationBase(index)));
        } else if (front >= 0 && (overview.formationOrdered(index) || overview.formationState(index) != MilitaryOverview.GARRISON)) {
            out.append(this.localise("WAR_FRONT")).append(" : ");
            this.appendFrontRegion(out, overview, front);
        } else if (region >= 0) {
            out.append(this.localise("WAR_REGION")).append(" : ").append(this.session.uiCatalog().regionName(region));
        } else {
            int provinceIndex = overview.formationProvince(index);
            out.append(this.localise("WAR_STATE_GARRISON"));
            if (provinceIndex >= 0) {
                UiCatalog catalog = this.session.uiCatalog();
                out.append(" - ").append(catalog.regionName(catalog.catalog().provinces().regionIndex(provinceIndex)));
            }
        }
    }

    private void appendFrontName(CharArray out, MilitaryOverview overview, int front) {
        out.append(this.session.uiCatalog().countryName(overview.frontEnemy(front))).append(" - ");
        this.appendFrontRegion(out, overview, front);
    }

    private void appendFrontRegion(CharArray out, MilitaryOverview overview, int front) {
        UiCatalog catalog = this.session.uiCatalog();
        int provinceIndex = overview.frontProvince(front);
        out.append(provinceIndex >= 0 ? catalog.regionName(catalog.catalog().provinces().regionIndex(provinceIndex)) : catalog.countryName(overview.frontEnemy(front)));
    }

    private void moveToSelected() {
        MilitaryOverview overview = this.overviewWatch.response();
        LongList selected = this.session.uiState().selectedFormations();
        if (overview != null && !selected.isEmpty()) {
            this.moveTo(overview.formationProvince(overview.indexOfFormation(selected.get(0))));
        }
    }

    private void bindPanelRows(UiList<MultiUnitSelect> list) {
        for (int row = this.boundPanelRows; row < list.getRowCount(); row++) {
            int bound = row;
            MultiUnitSelect select = list.row(row);
            select.setOnRemove(() -> this.removeSelected(bound, false));
            select.setOnOnly(() -> this.removeSelected(bound, true));
        }
        this.boundPanelRows = Math.max(this.boundPanelRows, list.getRowCount());
    }

    private void removeSelected(int row, boolean keepOnly) {
        UiState uiState = this.session.uiState();
        LongList selected = uiState.selectedFormations();
        if (row >= selected.size()) {
            return;
        }
        long formationId = selected.get(row);
        if (keepOnly) {
            uiState.selectFormation(formationId, false);
        } else {
            uiState.deselectFormation(formationId);
        }
    }

    private void appendState(CharArray out, MilitaryOverview overview, int index) {
        this.appendStateName(out, overview, index);
        if (overview.formationAdvancing(index)) {
            out.append(" - ").append(this.localise(overview.formationRegion(index) >= 0 ? "WAR_ORDER_HUNT" : "WAR_ORDER_ADVANCE"));
        }
    }

    private void appendStateName(CharArray out, MilitaryOverview overview, int index) {
        String key = switch (overview.formationState(index)) {
            case MilitaryOverview.EN_ROUTE -> "WAR_STATE_EN_ROUTE";
            case MilitaryOverview.ON_FRONT -> "WAR_STATE_ON_FRONT";
            case MilitaryOverview.IN_REGION -> "WAR_STATE_IN_REGION";
            case MilitaryOverview.IN_BATTLE -> "WAR_STATE_IN_BATTLE";
            case MilitaryOverview.ROUTED -> "WAR_STATE_ROUTED";
            case MilitaryOverview.GUERRILLA -> "WAR_STATE_GUERRILLA";
            case MilitaryOverview.AT_SEA -> overview.formationRaiding(index) ? "WAR_STATE_RAID" : "WAR_STATE_PATROL";
            case MilitaryOverview.IN_REPAIR -> "WAR_STATE_REPAIR";
            default -> overview.formationFleet(index) ? "WAR_STATE_PORT" : "WAR_STATE_GARRISON";
        };
        out.append(this.localise(key));
    }

    private boolean frontSelected(MilitaryOverview overview, int front) {
        UiState uiState = this.session.uiState();
        boolean any = false;
        for (int f = 0; f < overview.formationCount(); f++) {
            if (overview.formationFront(f) == front) {
                if (!uiState.formationSelected(overview.formationId(f))) {
                    return false;
                }
                any = true;
            }
        }
        return any;
    }

    private String formationName(MilitaryOverview overview, int index) {
        String nameId = overview.formationName(index);
        return this.uiContext.getLocalisation().getOrDefault(nameId, nameId);
    }

    private String headerKey(int kind) {
        return switch (kind) {
            case ROW_FRONT -> "WAR_OUTLINER_FRONTS";
            case ROW_BATTLE -> "WAR_OUTLINER_BATTLES";
            case ROW_NAVAL_BATTLE -> "WAR_OUTLINER_NAVAL_BATTLES";
            case ROW_FLEET -> "WAR_OUTLINER_FLEETS";
            case ROW_WING -> "WAR_OUTLINER_WINGS";
            default -> "WAR_OUTLINER_FORMATIONS";
        };
    }

    private int headerCount(MilitaryOverview overview, int kind) {
        return switch (kind) {
            case ROW_FRONT -> overview.frontCount();
            case ROW_BATTLE -> overview.battleCount() - this.navalBattles;
            case ROW_NAVAL_BATTLE -> this.navalBattles;
            case ROW_FLEET -> overview.fleetCount();
            case ROW_WING -> overview.wingCount();
            default -> overview.formationCount() - overview.fleetCount();
        };
    }

    private String localise(String key) {
        return this.uiContext.getLocalisation().getOrDefault(key, key);
    }

    private void moveTo(int provinceIndex) {
        if (provinceIndex < 0) {
            return;
        }
        ProvinceTable provinces = this.session.uiCatalog().catalog().provinces();
        this.gameFlowHandler.moveCameraTo(provinces.positionX(provinceIndex), provinces.positionY(provinceIndex));
    }

    @Override
    public void dispose() {
    }
}
