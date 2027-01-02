package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.IntList;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.request.MapMode;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.request.SortType;
import com.populaire.projetguerrefroide.protocol.response.CountryModifiers;
import com.populaire.projetguerrefroide.protocol.response.RegionsBuildings;
import com.populaire.projetguerrefroide.screen.GameFlowHandler;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.LocaleUtils;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.gotobox.GotoWindow;
import com.populaire.projetguerrefroide.ui.view.modifier.ModifierEntry;
import com.populaire.projetguerrefroide.ui.view.gotobox.ProvinceGotoEntry;
import com.populaire.projetguerrefroide.ui.view.menubar.ChatEntry;
import com.populaire.projetguerrefroide.ui.view.menubar.LogText;
import com.populaire.projetguerrefroide.ui.view.menubar.MenuBar;
import com.populaire.projetguerrefroide.ui.view.menubar.MenuBarListener;
import com.populaire.projetguerrefroide.ui.view.menubar.MessageCategory;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;

import java.util.Map;

public class MenuMapPresenter extends RequestingPresenter implements MenuBarListener {
    private static final int MAX_GOTO_RESULTS = 50;
    private static final int MAX_MESSAGES = 100;

    private final UiContext uiContext;
    private final GameFlowHandler gameFlowHandler;
    private MenuBar menuBar;
    private UiList<ChatEntry> chatlog;
    private RequestWatch<RegionsBuildings> regionsWatch;
    private RequestWatch<CountryModifiers> modifiersWatch;
    private final IntList gotoProvinces;
    private final ObjectList<Long> pendingBuildingLevelUps;
    private final ObjectList<Message> messages;
    private final TextFormat textFormat;
    private static final String[] DIPLOMATIC_ACTION_KEYS = diplomaticActionKeys();
    private final CharArray lawText = new CharArray(96);
    private final CharArray modifierEffect = new CharArray(160);
    private final CharArray modifierStatus = new CharArray(32);
    private DateText dateText;

    private record Message(MessageCategory category, String text) {
    }

    public MenuMapPresenter(GameSession session, UiContext uiContext, GameFlowHandler gameFlowHandler) {
        super(session);
        this.uiContext = uiContext;
        this.gameFlowHandler = gameFlowHandler;
        this.gotoProvinces = new IntList();
        this.pendingBuildingLevelUps = new ObjectList<>();
        this.messages = new ObjectList<>();
        this.textFormat = new TextFormat(uiContext.getLocalisation());
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        this.menuBar = new MenuBar(ui, this);
        stage.addActor(this.menuBar);
        // chat_list EvW (racine de menubar.gui, rendue par le moteur) : messages en haut à gauche
        // allwaystransparent dans EvW : affichage seul, la zone reste cliquable pour la carte
        this.chatlog = ui.list(this.menuBar, 5f, 120f, 265f, 246f, UiAnchor.UPPER_LEFT, 1f, 32f, 32f, ChatEntry::new);
        this.chatlog.setTouchable(Touchable.disabled);
        this.regionsWatch = this.watch(RequestKind.REGIONS_BUILDINGS, new RegionsBuildings(), new RegionsBuildings(),
            () -> !this.pendingBuildingLevelUps.isEmpty(), params -> params.option(SortType.DEFAULT.ordinal()),
            RequestWatch.Staleness.NEVER, this::applyRegions);
        this.dateText = new DateText(this.uiContext.getLocalisation().get("DATE_FORMAT"), LocaleUtils.getLocale(this.uiContext.getSettings().getLanguage()));
        this.modifiersWatch = this.watch(RequestKind.COUNTRY_MODIFIERS, new CountryModifiers(), new CountryModifiers(),
            () -> this.menuBar.modifierWindow().isVisible(), params -> {
            }, RequestWatch.Staleness.EVERY_REVISION, this::applyModifiers);
    }

    @Override
    protected void afterRequests(float delta) {
        ObjectList<Long> levelUps = this.session.pendingBuildingLevelUps();
        if (!levelUps.isEmpty()) {
            for (int i = 0; i < levelUps.size(); i++) {
                this.pendingBuildingLevelUps.add(levelUps.get(i));
            }
            levelUps.clear();
            this.regionsWatch.invalidate();
        }
        ObjectList<GameSession.LawResult> lawResults = this.session.pendingLawResults();
        if (!lawResults.isEmpty()) {
            UiCatalog catalog = this.session.uiCatalog();
            for (int i = 0; i < lawResults.size(); i++) {
                GameSession.LawResult result = lawResults.get(i);
                int lawIndex = catalog.catalog().laws().indexOf(result.lawId());
                String law = lawIndex >= 0 ? catalog.localized(catalog.catalog().laws().nameId(lawIndex)) : "";
                String key = result.passed() ? "LOG_LAW_ENACTED" : "LOG_LAW_REJECTED";
                CharArray text = this.lawText;
                text.clear();
                text.append(this.uiContext.getLocalisation().getOrDefault(key, key)).append(' ').append(law).append(" (")
                    .append(this.uiContext.getLocalisation().getOrDefault("LAW_NET_SUPPORT", "LAW_NET_SUPPORT")).append(' ');
                this.textFormat.appendSignedPercent(text, result.support(), 0).append(')');
                this.addMessage(new Message(MessageCategory.OTHERS, text.toString()));
            }
            lawResults.clear();
            this.refreshMessages();
        }
        ObjectList<GameSession.DiplomacyResult> diplomacyResults = this.session.pendingDiplomacyResults();
        if (!diplomacyResults.isEmpty()) {
            UiCatalog catalog = this.session.uiCatalog();
            for (int i = 0; i < diplomacyResults.size(); i++) {
                GameSession.DiplomacyResult result = diplomacyResults.get(i);
                int countryIndex = catalog.catalog().countries().indexOf(result.countryId());
                String actionKey = DIPLOMATIC_ACTION_KEYS[result.action().ordinal()];
                String key = result.accepted() ? "LOG_DIPLOMACY_ACCEPTED" : "LOG_DIPLOMACY_DECLINED";
                CharArray text = this.lawText;
                text.clear();
                text.append(this.uiContext.getLocalisation().getOrDefault(key, key)).append(' ')
                    .append(this.uiContext.getLocalisation().getOrDefault(actionKey, actionKey)).append(" : ")
                    .append(catalog.localized(catalog.catalog().countries().nameId(countryIndex)));
                this.addMessage(new Message(MessageCategory.OTHERS, text.toString()));
            }
            diplomacyResults.clear();
            this.refreshMessages();
        }
        ObjectList<GameSession.WarNews> warNews = this.session.pendingWarNews();
        if (!warNews.isEmpty()) {
            UiCatalog catalog = this.session.uiCatalog();
            for (int i = 0; i < warNews.size(); i++) {
                GameSession.WarNews news = warNews.get(i);
                String key = switch (news.kind()) {
                    case WAR_DECLARED -> "war_declared";
                    case PEACE_OFFERED -> "peace_offered";
                    case CAPITULATION_NEAR -> "capitulation_near";
                    case BATTLE_STARTED -> "battle_started";
                    case BATTLE_ENDED -> news.value() > 0d ? "battle_won" : "battle_lost";
                    case PROVINCE_OCCUPIED -> "province_occupied";
                    default -> "peace_signed";
                };
                CharArray text = this.lawText;
                text.clear();
                text.append(this.uiContext.getLocalisation().getOrDefault(key, key));
                boolean provinceNews = news.kind() == EventKind.BATTLE_STARTED || news.kind() == EventKind.BATTLE_ENDED || news.kind() == EventKind.PROVINCE_OCCUPIED;
                int provinceIndex = provinceNews ? catalog.catalog().provinces().mapIndexOf(news.entityId()) : -1;
                if (provinceIndex >= 0) {
                    text.append(" : ").append(catalog.provinceName(provinceIndex));
                }
                int countryIndex = news.kind() == EventKind.BATTLE_STARTED || news.kind() == EventKind.BATTLE_ENDED ? -1 : catalog.catalog().countries().indexOf(news.countryId());
                if (countryIndex >= 0) {
                    text.append(provinceIndex >= 0 ? " (" : " : ").append(catalog.localized(catalog.catalog().countries().nameId(countryIndex)));
                    if (provinceIndex >= 0) {
                        text.append(')');
                    }
                }
                this.addMessage(new Message(MessageCategory.OTHERS, text.toString()));
            }
            warNews.clear();
            this.refreshMessages();
        }
        ObjectList<GameSession.UnitDelivery> unitDeliveries = this.session.pendingUnitDeliveries();
        if (!unitDeliveries.isEmpty()) {
            UiCatalog catalog = this.session.uiCatalog();
            for (int i = 0; i < unitDeliveries.size(); i++) {
                GameSession.UnitDelivery delivery = unitDeliveries.get(i);
                CharArray text = this.lawText;
                text.clear();
                text.append(this.uiContext.getLocalisation().getOrDefault("unit_delivered", "unit_delivered")).append(" : ")
                    .append(catalog.localized(catalog.catalog().unitTypes().nameId(catalog.catalog().unitTypes().indexOf(delivery.unitTypeId()))))
                    .append(" (").append(catalog.provinceName(catalog.catalog().provinces().mapIndexOf(delivery.provinceId()))).append(')');
                this.addMessage(new Message(MessageCategory.OTHERS, text.toString()));
            }
            unitDeliveries.clear();
            this.refreshMessages();
        }
        ObjectList<GameSession.WorldNews> worldNews = this.session.pendingWorldNews();
        if (!worldNews.isEmpty()) {
            UiCatalog catalog = this.session.uiCatalog();
            for (int i = 0; i < worldNews.size(); i++) {
                GameSession.WorldNews news = worldNews.get(i);
                int countryIndex = catalog.catalog().countries().indexOf(news.countryId());
                int eventIndex = catalog.catalog().events().eventIndexOf(news.eventId());
                String title = catalog.catalog().events().title(eventIndex);
                CharArray text = this.lawText;
                text.clear();
                text.append(this.uiContext.getLocalisation().getOrDefault("LOG_WORLD_NEWS", "LOG_WORLD_NEWS")).append(' ')
                    .append(catalog.localized(catalog.catalog().countries().nameId(countryIndex))).append(" : ")
                    .append(this.uiContext.getLocalisation().getOrDefault(title, title));
                this.addMessage(new Message(MessageCategory.OTHERS, text.toString()));
            }
            worldNews.clear();
            this.refreshMessages();
        }
    }

    @Override
    public void moveCamera(int x, int y) {
        this.gameFlowHandler.moveCameraTo(x, y);
    }

    @Override
    public void zoomIn() {
        this.gameFlowHandler.zoomIn();
    }

    @Override
    public void zoomOut() {
        this.gameFlowHandler.zoomOut();
    }

    @Override
    public void changeMapMode(String mapMode) {
        MapMode mode = switch (mapMode) {
            case "mapmode_political" -> MapMode.POLITICAL;
            case "mapmode_strength" -> MapMode.IDEOLOGICAL;
            case "mapmode_diplomatic" -> MapMode.CULTURAL;
            case "mapmode_intel" -> MapMode.RELIGIOUS;
            case "mapmode_terrain" -> MapMode.TERRAIN;
            case "mapmode_terrain_2" -> MapMode.TERRAIN_2;
            case "mapmode_resources" -> MapMode.RESOURCES;
            case "mapmode_region" -> MapMode.REGION;
            case "mapmode_theatre" -> MapMode.RELATIONS;
            case "mapmode_weather" -> MapMode.POPULATION;
            case "mapmode_naval" -> MapMode.NAVAL;
            default -> null;
        };
        if (mode == null) {
            // mode EvW conservé sans donnée PGF (aérien, révolte, ravitaillement,
            // infrastructures, économique) : le mode ne change pas, on recoche le mode actif
            this.menuBar.checkMapMode(this.mapModeName(this.session.uiState().mapMode()));
            this.uiContext.getAudioContext().playError();
            return;
        }
        this.session.uiState().mapMode(mode);
    }

    private String mapModeName(MapMode mode) {
        return switch (mode) {
            case POLITICAL -> "mapmode_political";
            case IDEOLOGICAL -> "mapmode_strength";
            case CULTURAL -> "mapmode_diplomatic";
            case RELIGIOUS -> "mapmode_intel";
            case TERRAIN -> "mapmode_terrain";
            case TERRAIN_2 -> "mapmode_terrain_2";
            case RESOURCES -> "mapmode_resources";
            case REGION -> "mapmode_region";
            case RELATIONS -> "mapmode_theatre";
            case POPULATION -> "mapmode_weather";
            case NAVAL -> "mapmode_naval";
        };
    }

    @Override
    public void updateHoverTooltip(String content) {
        this.gameFlowHandler.showTooltip(content);
    }

    @Override
    public void hideUiTooltip() {
        this.gameFlowHandler.hideTooltip();
    }

    @Override
    public void onChatHotkey() {
        if (this.gameFlowHandler.isPaused() || this.menuBar.isTextFieldFocused()) {
            return;
        }
        this.menuBar.toggleChat();
    }

    @Override
    public void onChatMessage(String message) {
        UiCatalog catalog = this.session.uiCatalog();
        int playerCountry = this.session.uiState().playerCountry();
        String countryName = catalog.countryName(playerCountry);
        String line = (countryName == null ? "" : countryName + " : ") + message;
        int row = this.chatlog.getRowCount();
        this.chatlog.setRowCount(row + 1);
        ChatEntry entry = this.chatlog.row(row);
        entry.setFlag(catalog.flag(playerCountry));
        entry.setText(line);
        this.chatlog.layout();
        this.chatlog.setScrollPercentY(1f);
    }

    @Override
    public void onMessageCategoriesChanged() {
        this.refreshMessages();
    }

    @Override
    public void onGotoSearch() {
        this.refreshGotoResults();
    }

    @Override
    public void onGotoSelected() {
        GotoWindow window = this.menuBar.gotoWindow();
        int row = window.selectedRow();
        if (row < 0 && window.provinces().getRowCount() > 0) {
            row = 0;
        }
        if (row < 0) {
            return;
        }
        int province = this.gotoProvinces.get(row);
        ProvinceTable provinces = this.session.uiCatalog().catalog().provinces();
        this.gameFlowHandler.moveCameraTo(provinces.positionX(province), provinces.positionY(province));
    }

    @Override
    public void onOpenLedger() {
        this.gameFlowHandler.toggleCountryRankingPanel();
    }

    @Override
    public void dispose() {
    }

    private void refreshGotoResults() {
        GotoWindow window = this.menuBar.gotoWindow();
        String search = window.searchText().trim().toLowerCase();
        UiCatalog catalog = this.session.uiCatalog();
        ProvinceTable provinces = catalog.catalog().provinces();
        this.gotoProvinces.clear();
        for (int i = 0; i < provinces.size() && this.gotoProvinces.size() < MAX_GOTO_RESULTS; i++) {
            String name = catalog.provinceName(i);
            if (name != null && !name.isEmpty() && name.toLowerCase().contains(search)) {
                this.gotoProvinces.add(i);
            }
        }
        UiList<ProvinceGotoEntry> list = window.provinces();
        int count = this.gotoProvinces.size();
        list.setRowCount(count);
        for (int row = 0; row < count; row++) {
            int province = this.gotoProvinces.get(row);
            ProvinceGotoEntry entry = list.row(row);
            String name = catalog.provinceName(province);
            entry.setProvinceName(name == null ? "" : name);
            int index = row;
            entry.setOnSelect(() -> window.select(index));
        }
        window.clearSelection();
        list.layout();
    }

    private void applyModifiers(CountryModifiers modifiers) {
        UiList<ModifierEntry> list = this.menuBar.modifierWindow().modifiers();
        int count = modifiers.found() ? modifiers.count() : 0;
        list.setRowCount(count);
        UiCatalog catalog = this.session.uiCatalog();
        Map<String, String> localisation = this.uiContext.getLocalisation();
        for (int row = 0; row < count; row++) {
            int modifierIndex = modifiers.modifierIndex(row);
            String nameId = catalog.catalog().modifiers().nameId(modifierIndex);
            String name = localisation.getOrDefault(nameId, nameId);
            CharArray effect = this.modifierEffect;
            effect.clear();
            float organisation = modifiers.organisation(row);
            float exhaustionMilitancy = modifiers.exhaustionMilitancy(row);
            boolean hasEffect = false;
            if (organisation != 0f) {
                effect.append(localisation.getOrDefault("MODIFIER_EFFECT_ORGANISATION", "MODIFIER_EFFECT_ORGANISATION")).append(" : ");
                this.textFormat.appendSignedPercent(effect, organisation, 1);
                hasEffect = true;
            }
            if (exhaustionMilitancy != 0f) {
                if (hasEffect) {
                    effect.append('\n');
                }
                effect.append(localisation.getOrDefault("MODIFIER_EFFECT_EXHAUSTION_MILITANCY", "MODIFIER_EFFECT_EXHAUSTION_MILITANCY")).append(" : ");
                this.textFormat.appendSignedPercent(effect, exhaustionMilitancy, 1);
            }
            CharArray status = this.modifierStatus;
            int endDay = modifiers.endDay(row);
            if (endDay == Integer.MAX_VALUE) {
                status.clear();
                status.append(localisation.getOrDefault("MODIFIER_PERMANENT", "MODIFIER_PERMANENT"));
            } else {
                this.dateText.format(status, endDay);
            }
            list.row(row).setText(name, effect, status);
        }
        list.layout();
    }

    private void applyRegions(RegionsBuildings regions) {
        if (!regions.found()) {
            this.pendingBuildingLevelUps.clear();
            return;
        }
        UiCatalog catalog = this.session.uiCatalog();
        String prefix = this.uiContext.getLocalisation().getOrDefault("LOG_BUILDING_LEVEL_UP", "LOG_BUILDING_LEVEL_UP") + " ";
        String levelKey = this.uiContext.getLocalisation().getOrDefault("LOG_LEVEL", "LOG_LEVEL") + " ";
        for (int p = this.pendingBuildingLevelUps.size() - 1; p >= 0; p--) {
            long buildingId = this.pendingBuildingLevelUps.get(p);
            int index = -1;
            for (int i = 0; i < regions.buildingCount(); i++) {
                if (regions.buildingId(i) == buildingId) {
                    index = i;
                    break;
                }
            }
            if (index < 0) {
                this.pendingBuildingLevelUps.removeAt(p);
                continue;
            }
            String building = catalog.buildingTypeName(regions.buildingType(index));
            String region = catalog.regionName(this.regionOfBuilding(regions, index));
            String text = prefix + (building == null ? "" : building)
                + " (" + (region == null ? "" : region) + ") — " + levelKey
                + regions.buildingSize(index);
            this.addMessage(new Message(MessageCategory.PROVINCES, text));
            this.pendingBuildingLevelUps.removeAt(p);
        }
        this.refreshMessages();
    }

    private int regionOfBuilding(RegionsBuildings regions, int buildingIndex) {
        for (int region = 0; region < regions.regionCount(); region++) {
            int start = regions.regionBuildingStart(region);
            if (buildingIndex >= start && buildingIndex < start + regions.regionBuildingCount(region)) {
                return regions.regionIndex(region);
            }
        }
        return -1;
    }

    private void addMessage(Message message) {
        this.messages.add(message);
        while (this.messages.size() > MAX_MESSAGES) {
            this.messages.removeAt(0);
        }
    }

    private void refreshMessages() {
        UiList<LogText> list = this.menuBar.messageLog().messages();
        int count = 0;
        for (int i = 0; i < this.messages.size(); i++) {
            if (this.menuBar.messageLog().shows(this.messages.get(i).category())) {
                count++;
            }
        }
        list.setRowCount(count);
        int row = 0;
        for (int i = 0; i < this.messages.size(); i++) {
            Message message = this.messages.get(i);
            if (!this.menuBar.messageLog().shows(message.category())) {
                continue;
            }
            list.row(row).setText(message.text());
            row++;
        }
        list.layout();
        list.setScrollPercentY(1f);
    }

    private static String[] diplomaticActionKeys() {
        DiplomaticAction[] actions = DiplomaticAction.values();
        String[] keys = new String[actions.length];
        for (int a = 0; a < actions.length; a++) {
            keys[a] = "DIPLOMATIC_ACTION_" + actions[a].name();
        }
        return keys;
    }
}
