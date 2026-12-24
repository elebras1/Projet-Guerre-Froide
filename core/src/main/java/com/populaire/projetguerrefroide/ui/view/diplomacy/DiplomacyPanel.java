package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.response.DiplomacyDetails;
import com.populaire.projetguerrefroide.protocol.response.DiplomaticRefusal;
import com.populaire.projetguerrefroide.protocol.response.WarRefusal;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiDiplomacySkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiLedgerSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiScrollbarsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DiplomacyPanel extends UiWindow {
    public static final int RESULT_NONE = 0;
    public static final int RESULT_SENT = 1;
    public static final int RESULT_ACCEPTED = 2;
    public static final int RESULT_DECLINED = 3;
    public static final int RESULT_REFUSED = 4;
    private static final int SORT_NAME = 0;
    private static final int SORT_RELATION = 1;
    private static final int SORT_AGREEMENTS = 2;
    private static final int SORT_ALLIES = 3;
    private static final int SORT_NEUTRALITY = 4;
    private static final int LINK_MASK = DiplomacyDetails.LINK_ALLIED | DiplomacyDetails.LINK_WE_GUARANTEE | DiplomacyDetails.LINK_GUARANTEES_US
        | DiplomacyDetails.LINK_OUR_ACCESS | DiplomacyDetails.LINK_THEIR_ACCESS | DiplomacyDetails.LINK_OUR_SUBJECT | DiplomacyDetails.LINK_OUR_OVERLORD;
    private static final int AGREEMENT_MASK = DiplomacyDetails.LINK_ALLIED | DiplomacyDetails.LINK_OUR_ACCESS | DiplomacyDetails.LINK_THEIR_ACCESS;
    private static final int UNRECOGNISED_MASK = DiplomacyDetails.LINK_WE_DO_NOT_RECOGNISE | DiplomacyDetails.LINK_THEY_DO_NOT_RECOGNISE;
    private static final int[] STATUS_LINKS = {DiplomacyDetails.LINK_ALLIED, DiplomacyDetails.LINK_WE_GUARANTEE, DiplomacyDetails.LINK_GUARANTEES_US,
        DiplomacyDetails.LINK_OUR_ACCESS, DiplomacyDetails.LINK_THEIR_ACCESS, DiplomacyDetails.LINK_OUR_SUBJECT, DiplomacyDetails.LINK_OUR_OVERLORD,
        DiplomacyDetails.LINK_WE_DO_NOT_RECOGNISE, DiplomacyDetails.LINK_THEY_DO_NOT_RECOGNISE};
    private static final String[] STATUS_KEYS = {"DIP_LINE_ALLIED", "DIP_LINE_WE_GUARANTEE", "DIP_LINE_GUARANTEES_US", "DIP_LINE_OUR_ACCESS",
        "DIP_LINE_THEIR_ACCESS", "DIP_LINE_OUR_SUBJECT", "DIP_LINE_OUR_OVERLORD", "DIP_LINE_WE_DO_NOT_RECOGNISE", "DIP_LINE_THEY_DO_NOT_RECOGNISE"};
    private static final String[] DEPENDENCY_KEYS = {"DIP_STATUS_SOVEREIGN", "DIP_STATUS_COLONY", "DIP_STATUS_MANDATE", "DIP_STATUS_PROTECTORATE"};
    private static final String[] DEPENDENCY_LINE_KEYS = {"", "DIP_LINE_COLONY_OF", "DIP_LINE_MANDATE_OF", "DIP_LINE_PROTECTORATE_OF"};
    private static final DiplomaticAction[] ACTIONS = DiplomaticAction.values();
    private final Image bgMainshadow;
    private final Image bgCountryskin;
    private final Image gFXDiplomacyBg;
    private final Button closeButton;
    private final Label headline;
    private final Button automateCheckbox;
    private final FlagImage ownCountryFlag;
    private final TextureRegion ownCountryFlagRegion = new TextureRegion();
    private final Alignment alignment;
    private final UiList<DiplomaticCountryEntry> countryListbox;
    private final Image bgSortDiplo;
    private final Button sortbyNameButton;
    private final Button sortbyRelationsButton;
    private final Button sortbyBiasButton;
    private final Button sortbyBiasesButton;
    private final Button sortbyVotingButton;
    private final Button sortbyAgreementsButton;
    private final Button sortbyOrganisationsButton;
    private final Button sortbyAlliancesButton;
    private final Button sortbyNeutralityButton;
    private final Label diploActionText;
    private final UiList<DiploActionEntry> diploactionList;
    private final Image bgDecision;
    private final UiList<UiWindow> decisionsListbox;
    private final VotingWindow votingWindow;
    private final Label actionTitle;
    private final CountryInfo countryInfo;
    private final Label actionDetails;
    private final Label resultLabel;
    private final UiBuilder ui;
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final DiplomacyPanelListener listener;
    private final CharArray text = new CharArray(512);
    private final CharArray secondText = new CharArray(64);
    private final CharArray alliesText = new CharArray(16);
    private final CharArray neutralityText = new CharArray(16);
    private final CharArray ourNeutralityText = new CharArray(16);
    private final String[] actionLabels = new String[ACTIONS.length];
    private final String[] actionDescriptions = new String[ACTIONS.length];
    private final String[] refusalTexts;
    private static final String[] WAR_ACTION_NAMES = {"declare_cede_cores", "declare_protectorate", "declare_liberate", "white_peace", "demand_goal", "armistice"};
    private final String[] warActionLabels = new String[DiplomacyDetails.WAR_ACTION_COUNT];
    private final String[] warActionDescriptions = new String[DiplomacyDetails.WAR_ACTION_COUNT];
    private final String[] warRefusalTexts;
    private int hoveredWarAction = -1;
    private final Label.LabelStyle resultStyle;
    private final Label.LabelStyle acceptedStyle;
    private final Label.LabelStyle declinedStyle;
    private int[] order;
    private int[] visibleCountries;
    private int[] relationOrder;
    private Runnable[] rowSelectors = new Runnable[0];
    private DiplomacyDetails details;
    private int view = Alignment.VIEW_ALL;
    private int filter = Alignment.FILTER_ALL;
    private int sortColumn = SORT_RELATION;
    private boolean sortDescending = true;
    private boolean relationsByNation;
    private DiplomaticAction hoveredAction;

    public DiplomacyPanel(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, DiplomacyPanelListener listener) {
        super(ui, 1120f, 798f);
        Skin diplomacySkin = ui.skin(Skins.UI_DIPLOMACY);
        Skin ledgerSkin = ui.skin(Skins.UI_LEDGER);
        Skin uiSkin = ui.skin(Skins.UI);
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        Catalog catalog = uiCatalog.catalog();
        String[] continentKeys = new String[catalog.continents().size()];
        for (int c = 0; c < continentKeys.length; c++) {
            continentKeys[c] = catalog.continents().nameId(c);
        }
        this.bgMainshadow = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLOMACY_SHADOW, -22f, -5f, UiAnchor.UPPER_LEFT);
        this.bgCountryskin = ui.image(this, ledgerSkin, UiLedgerSkin.Drawables.COUNTRY_BG, 44000f, 54f, UiAnchor.UPPER_LEFT);
        this.gFXDiplomacyBg = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLOMACY_BG, -22f, -5f, UiAnchor.UPPER_LEFT);
        this.closeButton = ui.button(this, uiSkin, UiSkin.Styles.Button.CLOSE_BTN, 1035f, 29f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.closeButton, Input.Keys.ESCAPE);
        this.headline = ui.label(this, "headline_diplo", FontsSkin.Styles.Label.JOCKEY_30_GLOW_GREEN, 45f, 30f, -1f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.automateCheckbox = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AI_TGL, 63f, 174f, UiAnchor.UPPER_LEFT);
        this.alignment = ui.add(this, new Alignment(ui, continentKeys, this::selectView, this::selectFilter), 16f, 40f, UiAnchor.UPPER_LEFT);
        this.countryListbox = ui.list(this, 54f, 261f, 620f, 450f, UiAnchor.UPPER_LEFT, 0f, 32f, 0f, DiplomaticCountryEntry::new);
        this.bgSortDiplo = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLOMACY_BG_SORT_DIPLO, 63f, 219f, UiAnchor.UPPER_LEFT);
        this.sortbyNameButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_SORT_NAME_BTN, 58f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyNameButton, "DIP_NAME_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyRelationsButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_SORT_RELATIONS_THREAT_BTN, 190f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyRelationsButton, "DIP_RELATIONS_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyBiasButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_SORT_RELATIONS_THREAT_BTN, 502f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyBiasButton, "DIP_BIAS_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyBiasesButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_SORT_RELATIONS_THREAT_BTN, 560f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyBiasesButton, "DIP_BIASES_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyVotingButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_SORT_RELATIONS_THREAT_BTN, 618f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyVotingButton, "DIP_VOTING_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyAgreementsButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLO_SORTING_BTN_FACTION_AGREEMENT_BTN, 248f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyAgreementsButton, "DIP_AGREEMENTS_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyOrganisationsButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_SORT_ORGANISATION_BTN, 383f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyOrganisationsButton, "DIP_ORGANISATIONS_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyAlliancesButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLO_SORTING_BTN_FACTION_AGREEMENT_BTN, 481f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyAlliancesButton, "DIP_ALLIANCES_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyNeutralityButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_SORT_RELATIONS_THREAT_BTN, 616f, 225f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyNeutralityButton, "DIP_NEUTRALITY_TITLE", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.diploActionText = ui.label(this, "DIP_ACTIONS", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 876f, 160f, 160f, 32f, Align.top, UiAnchor.UPPER_LEFT);
        this.diploactionList = ui.list(this, UiScrollbarsSkin.Styles.Scrollpane.SHORT, 863f, 181f, 170f, 240f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, DiploActionEntry::new);
        this.bgDecision = ui.image(this, diplomacySkin, UiDiplomacySkin.Drawables.DIPLOMACY_BG_DECISION, 712f, 435f, UiAnchor.UPPER_LEFT);
        this.decisionsListbox = ui.list(this, 712f, 469f, 338f, 258f, UiAnchor.UPPER_LEFT, 1f, 10f, 10f, UiWindow::new);
        this.votingWindow = ui.add(this, new VotingWindow(ui), 712f, 424f, UiAnchor.UPPER_LEFT);
        this.votingWindow.setVisible(false);
        this.actionTitle = ui.label(this, "DIP_ACTIONS", FontsSkin.Styles.Label.JOCKEY_24, 735f, 449f, 280f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.countryInfo = ui.add(this, new CountryInfo(ui), 680f, 60f, UiAnchor.UPPER_LEFT);
        this.actionDetails = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_12_GLOW, 730f, 482f, 306f, 170f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.resultLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_12_GLOW, 730f, 660f, 306f, 52f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.ownCountryFlag = ui.flag(this, uiSkin, UiSkin.Drawables.DIPLOMACY_FLAG_MASK, UiSkin.Drawables.DIPLOMACY_FLAG_OVERLAY, 65f, 176f, UiAnchor.UPPER_LEFT);

        this.ui = ui;
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        this.listener = listener;
        this.automateCheckbox.setVisible(false);
        this.sortbyBiasButton.setVisible(false);
        this.sortbyBiasesButton.setVisible(false);
        this.sortbyVotingButton.setVisible(false);
        this.sortbyOrganisationsButton.setVisible(false);
        this.decisionsListbox.setVisible(false);
        this.actionDetails.setWrap(true);
        this.resultLabel.setWrap(true);
        this.resultStyle = this.resultLabel.getStyle();
        this.acceptedStyle = ui.font(FontsSkin.Styles.Label.ARIAL_12_GLOW_GREEN);
        this.declinedStyle = ui.font(FontsSkin.Styles.Label.ARIAL_12_GLOW_RED);
        int countryCount = catalog.countries().size();
        this.order = new int[countryCount];
        this.visibleCountries = new int[countryCount];
        this.relationOrder = new int[countryCount];
        DiplomaticRefusal[] refusals = DiplomaticRefusal.values();
        this.refusalTexts = new String[refusals.length];
        for (int r = 0; r < refusals.length; r++) {
            this.refusalTexts[r] = ui.localise("DIP_REFUSAL_" + refusals[r].name());
        }
        WarRefusal[] warRefusals = WarRefusal.values();
        this.warRefusalTexts = new String[warRefusals.length];
        for (int r = 0; r < warRefusals.length; r++) {
            this.warRefusalTexts[r] = ui.localise("war_refusal_" + warRefusals[r].name().toLowerCase());
        }
        this.diploactionList.setRowCount(ACTIONS.length + DiplomacyDetails.WAR_ACTION_COUNT);
        for (int a = 0; a < ACTIONS.length; a++) {
            DiplomaticAction action = ACTIONS[a];
            this.actionLabels[a] = ui.localise("DIP_ACTION_" + action.name());
            this.actionDescriptions[a] = ui.localise("DIP_ACTION_" + action.name() + "_DESC");
            this.diploactionList.row(a).setCallbacks(() -> this.listener.onDiplomaticActionClicked(action), () -> {
                this.hoveredAction = action;
                this.hoveredWarAction = -1;
                this.refreshActionDetails();
            });
        }
        for (int w = 0; w < DiplomacyDetails.WAR_ACTION_COUNT; w++) {
            int warAction = w;
            this.warActionLabels[w] = ui.localise("war_action_" + WAR_ACTION_NAMES[w]);
            this.warActionDescriptions[w] = ui.localise("war_action_" + WAR_ACTION_NAMES[w] + "_desc");
            this.diploactionList.row(ACTIONS.length + w).setCallbacks(() -> this.listener.onWarActionClicked(warAction), () -> {
                this.hoveredAction = null;
        this.hoveredWarAction = -1;
                this.hoveredWarAction = warAction;
                this.refreshActionDetails();
            });
        }
        ui.onClick(this.closeButton, listener::onCloseDiplomacyPanelClicked);
        ui.onClick(this.ownCountryFlag, () -> this.listener.onDiplomacyCountrySelected(this.details.playerIndex()));
        ui.onClick(this.sortbyNameButton, () -> this.sortBy(SORT_NAME));
        ui.onClick(this.sortbyRelationsButton, () -> this.sortBy(SORT_RELATION));
        ui.onClick(this.sortbyAgreementsButton, () -> this.sortBy(SORT_AGREEMENTS));
        ui.onClick(this.sortbyAlliancesButton, () -> this.sortBy(SORT_ALLIES));
        ui.onClick(this.sortbyNeutralityButton, () -> this.sortBy(SORT_NEUTRALITY));
        this.countryInfo.relationListWindow().setSortCallbacks(() -> this.sortRelations(true), () -> this.sortRelations(false), ui);
        this.alignment.setView(this.view);
        this.alignment.setFilter(this.filter);
    }

    public void reset() {
        this.hoveredAction = null;
        this.setResult(null, RESULT_NONE);
    }

    public void bind(DiplomacyDetails details) {
        this.details = details;
        TextureRegion flag = this.uiCatalog.flag(details.playerIndex());
        int cropWidth = Math.round(flag.getRegionHeight() * this.ownCountryFlag.getWidth() / this.ownCountryFlag.getHeight());
        this.ownCountryFlagRegion.setRegion(flag, (flag.getRegionWidth() - cropWidth) / 2, 0, cropWidth, flag.getRegionHeight());
        this.ownCountryFlag.setFlag(this.ownCountryFlagRegion);
        this.refreshRows();
        this.refreshCountry();
        this.refreshActions();
        this.refreshActionDetails();
    }

    public void setResult(CharSequence text, int result) {
        Label.LabelStyle style = result == RESULT_ACCEPTED ? this.acceptedStyle : result == RESULT_DECLINED || result == RESULT_REFUSED ? this.declinedStyle : this.resultStyle;
        if (this.resultLabel.getStyle() != style) {
            this.resultLabel.setStyle(style);
        }
        this.resultLabel.setText(text);
    }

    public String actionLabel(DiplomaticAction action) {
        return this.actionLabels[action.ordinal()];
    }

    private void selectView(int view) {
        this.view = view;
        this.alignment.setView(view);
        this.refreshRows();
    }

    private void selectFilter(int filter) {
        this.filter = filter;
        this.alignment.setFilter(filter);
        this.refreshRows();
    }

    private void sortBy(int column) {
        if (this.sortColumn == column) {
            this.sortDescending = !this.sortDescending;
        } else {
            this.sortColumn = column;
            this.sortDescending = column != SORT_NAME;
        }
        this.refreshRows();
    }

    private void sortRelations(boolean byNation) {
        this.relationsByNation = byNation;
        this.refreshRelations();
    }

    private boolean shown(int row) {
        DiplomacyDetails details = this.details;
        if (this.view == Alignment.VIEW_LINKS && (details.rowLinks(row) & LINK_MASK) == 0) {
            return false;
        }
        return switch (this.filter) {
            case Alignment.FILTER_ALL -> true;
            case Alignment.FILTER_NEIGHBOURS -> details.rowNeighbour(row);
            case Alignment.FILTER_NEUTRAL -> details.rowNeutrality(row) >= details.neutralityLimit();
            case Alignment.FILTER_UNRECOGNISED -> (details.rowLinks(row) & UNRECOGNISED_MASK) != 0;
            case Alignment.FILTER_SOVEREIGN -> details.rowSovereign(row);
            default -> details.rowContinent(row) == this.filter - Alignment.FILTER_CONTINENT;
        };
    }

    private int compareRows(int first, int second) {
        DiplomacyDetails details = this.details;
        int result = switch (this.sortColumn) {
            case SORT_RELATION -> Integer.compare(details.rowRelation(first), details.rowRelation(second));
            case SORT_AGREEMENTS -> Integer.compare(Integer.bitCount(details.rowLinks(first) & AGREEMENT_MASK), Integer.bitCount(details.rowLinks(second) & AGREEMENT_MASK));
            case SORT_ALLIES -> Integer.compare(details.rowAllyCount(first), details.rowAllyCount(second));
            case SORT_NEUTRALITY -> Float.compare(details.rowNeutrality(first), details.rowNeutrality(second));
            default -> this.uiCatalog.countryName(details.rowCountry(first)).compareTo(this.uiCatalog.countryName(details.rowCountry(second)));
        };
        if (this.sortDescending) {
            result = -result;
        }
        if (result == 0) {
            result = this.uiCatalog.countryName(details.rowCountry(first)).compareTo(this.uiCatalog.countryName(details.rowCountry(second)));
        }
        return result;
    }

    private void refreshRows() {
        DiplomacyDetails details = this.details;
        if (details == null) {
            return;
        }
        int count = 0;
        for (int row = 0; row < details.rowCount(); row++) {
            if (this.shown(row)) {
                this.order[count++] = row;
            }
        }
        for (int i = 1; i < count; i++) {
            int row = this.order[i];
            int j = i - 1;
            while (j >= 0 && this.compareRows(this.order[j], row) > 0) {
                this.order[j + 1] = this.order[j];
                j--;
            }
            this.order[j + 1] = row;
        }
        if (this.rowSelectors.length < count) {
            Runnable[] selectors = new Runnable[count];
            System.arraycopy(this.rowSelectors, 0, selectors, 0, this.rowSelectors.length);
            for (int p = this.rowSelectors.length; p < count; p++) {
                int position = p;
                selectors[p] = () -> this.listener.onDiplomacyCountrySelected(this.visibleCountries[position]);
            }
            this.rowSelectors = selectors;
        }
        this.countryListbox.setRowCount(count);
        for (int p = 0; p < count; p++) {
            int row = this.order[p];
            int country = details.rowCountry(row);
            int links = details.rowLinks(row);
            this.visibleCountries[p] = country;
            DiplomaticCountryEntry entry = this.countryListbox.row(p);
            entry.setOnSelect(this.rowSelectors[p]);
            this.text.clear();
            appendSigned(this.text, details.rowRelation(row));
            this.secondText.clear();
            this.secondText.append(Math.round(details.rowNeutrality(row)));
            entry.setCountry(this.uiCatalog.flag(country), this.uiCatalog.countryName(country), this.text, details.rowRelation(row) < 0, this.secondText,
                country == details.selectedIndex());
            entry.setAgreements((links & DiplomacyDetails.LINK_ALLIED) != 0, (links & DiplomacyDetails.LINK_OUR_ACCESS) != 0, (links & DiplomacyDetails.LINK_THEIR_ACCESS) != 0);
            entry.clearAllies();
            int allies = Math.min(details.rowAllyCount(row), DiplomaticCountryEntry.MAX_ALLY_FLAGS);
            for (int a = 0; a < allies; a++) {
                int ally = details.rowAlly(row, a);
                if (ally >= 0) {
                    entry.addAlly(a, this.uiCatalog.flag(ally));
                }
            }
        }
    }

    private void refreshCountry() {
        DiplomacyDetails details = this.details;
        int selected = details.selectedIndex();
        this.countryInfo.setVisible(selected >= 0);
        if (selected < 0) {
            return;
        }
        Catalog catalog = this.uiCatalog.catalog();
        int minister = details.selectedHeadOfStateIndex();
        int ideology = details.selectedIdeologyIndex();
        this.countryInfo.setCountry(this.uiCatalog.flag(selected), this.uiCatalog.countryName(selected), minister >= 0 ? catalog.ministers().nameId(minister) : "",
            ideology >= 0 ? catalog.ideologies().color(ideology) : 0);
        int relation = details.selectedRelation();
        this.text.clear();
        if (selected == details.playerIndex()) {
            this.text.append('-');
            this.countryInfo.setRelation(0, 0f, this.text);
        } else {
            appendSigned(this.text, relation);
            this.countryInfo.setRelation(relation, (relation + 200f) / 400f, this.text);
        }

        CharArray influence = this.text;
        influence.clear();
        this.textFormat.appendFixed(influence, details.influence(), 1).append(" / ");
        this.textFormat.appendFixed(influence, details.maxInfluence(), 0);
        this.alliesText.clear();
        this.alliesText.append(details.selectedAllyCount());
        this.neutralityText.clear();
        this.neutralityText.append(Math.round(details.selectedNeutrality()));
        this.ourNeutralityText.clear();
        this.ourNeutralityText.append(Math.round(details.neutrality()));
        int overlord = details.selectedOverlordIndex();
        String status = this.ui.localise(DEPENDENCY_KEYS[details.selectedDependency()]);
        this.countryInfo.setValues(influence, this.alliesText, this.neutralityText, this.ourNeutralityText, status, overlord >= 0 ? this.uiCatalog.flag(overlord) : null);

        UiList<DiploStatusEntry> statusList = this.countryInfo.statusList();
        int lines = 0;
        int links = details.selectedLinks();
        for (int s = 0; s < STATUS_LINKS.length; s++) {
            if ((links & STATUS_LINKS[s]) != 0) {
                lines++;
            }
        }
        boolean thirdPartyDependency = overlord >= 0 && (links & DiplomacyDetails.LINK_OUR_SUBJECT) == 0;
        if (thirdPartyDependency) {
            lines++;
        }
        if (details.selectedSubjectCount() > 0) {
            lines++;
        }
        statusList.setRowCount(Math.max(lines, 1));
        int line = 0;
        for (int s = 0; s < STATUS_LINKS.length; s++) {
            if ((links & STATUS_LINKS[s]) != 0) {
                statusList.row(line++).setText(this.ui.localise(STATUS_KEYS[s]));
            }
        }
        if (thirdPartyDependency) {
            this.text.clear();
            this.text.append(this.ui.localise(DEPENDENCY_LINE_KEYS[details.selectedDependency()])).append(this.uiCatalog.countryName(overlord));
            statusList.row(line++).setText(this.text);
        }
        if (details.selectedSubjectCount() > 0) {
            this.text.clear();
            this.text.append(this.ui.localise("DIP_LINE_SUBJECTS")).append(details.selectedSubjectCount());
            statusList.row(line++).setText(this.text);
        }
        if (line == 0) {
            statusList.row(0).setText(this.ui.localise("DIP_LINE_NONE"));
        }
        this.refreshRelations();
    }

    private void refreshRelations() {
        DiplomacyDetails details = this.details;
        if (details == null) {
            return;
        }
        int count = details.relationCount();
        for (int p = 0; p < count; p++) {
            this.relationOrder[p] = p;
        }
        if (this.relationsByNation) {
            for (int i = 1; i < count; i++) {
                int position = this.relationOrder[i];
                String name = this.uiCatalog.countryName(details.relationCountry(position));
                int j = i - 1;
                while (j >= 0 && this.uiCatalog.countryName(details.relationCountry(this.relationOrder[j])).compareTo(name) > 0) {
                    this.relationOrder[j + 1] = this.relationOrder[j];
                    j--;
                }
                this.relationOrder[j + 1] = position;
            }
        }
        UiList<RelationEntry> list = this.countryInfo.relationListWindow().list();
        list.setRowCount(count);
        for (int p = 0; p < count; p++) {
            int position = this.relationOrder[p];
            int country = details.relationCountry(position);
            int value = details.relationValue(position);
            this.text.clear();
            appendSigned(this.text, value);
            list.row(p).setRelation(this.uiCatalog.flag(country), this.uiCatalog.countryName(country), this.text, this.countryInfo.valueStyle(value < 0));
        }
    }

    private void refreshActions() {
        DiplomacyDetails details = this.details;
        for (int a = 0; a < ACTIONS.length; a++) {
            DiplomaticAction action = ACTIONS[a];
            this.diploactionList.row(a).setAction(this.actionLabels[a], details.selectedIndex() >= 0 && details.actionRefusal(action) == DiplomaticRefusal.NONE.ordinal());
        }
        for (int w = 0; w < DiplomacyDetails.WAR_ACTION_COUNT; w++) {
            this.diploactionList.row(ACTIONS.length + w).setAction(this.warActionLabels[w], details.selectedIndex() >= 0 && details.warRefusal(w) == WarRefusal.NONE.ordinal());
        }
    }

    private void refreshActionDetails() {
        DiplomacyDetails details = this.details;
        if (details == null) {
            return;
        }
        CharArray text = this.text;
        text.clear();
        if (this.hoveredWarAction >= 0 && details.selectedIndex() >= 0) {
            this.refreshWarActionDetails(details, text);
            return;
        }
        DiplomaticAction action = this.hoveredAction;
        if (action == null || details.selectedIndex() < 0) {
            this.actionTitle.setText(this.ui.localise("DIP_ACTIONS"));
            text.append(this.ui.localise("DIP_DETAILS_CHOOSE")).append('\n').append(this.ui.localise("DIP_DETAILS_INFLUENCE"));
            this.textFormat.appendFixed(text, details.influence(), 1).append(" / ");
            this.textFormat.appendFixed(text, details.maxInfluence(), 0);
            this.actionDetails.setText(text);
            return;
        }
        this.actionTitle.setText(this.actionLabels[action.ordinal()]);
        text.append(this.actionDescriptions[action.ordinal()]).append('\n');
        text.append(this.ui.localise("DIP_DETAILS_COST"));
        this.textFormat.appendFixed(text, details.actionCost(action), 1).append(' ').append(this.ui.localise("DIP_DETAILS_AVAILABLE"));
        this.textFormat.appendFixed(text, details.influence(), 1).append(")\n");
        int refusal = details.actionRefusal(action);
        if (refusal != DiplomaticRefusal.NONE.ordinal()) {
            text.append(this.ui.localise("DIP_DETAILS_BLOCKED")).append(this.refusalTexts[refusal]);
            this.actionDetails.setText(text);
            return;
        }
        boolean proposal = action == DiplomaticAction.PROPOSE_ALLIANCE || action == DiplomaticAction.ASK_MILITARY_ACCESS;
        if (proposal) {
            boolean accepts = details.actionAccepts(action);
            text.append(this.ui.localise(accepts ? "DIP_DETAILS_WILL_ACCEPT" : "DIP_DETAILS_WILL_DECLINE"));
            if (!accepts) {
                if (action == DiplomaticAction.PROPOSE_ALLIANCE && details.selectedNeutrality() >= details.neutralityLimit()) {
                    text.append(this.ui.localise("DIP_DETAILS_THEIR_NEUTRALITY")).append(Math.round(details.selectedNeutrality())).append(" ≥ ");
                    this.textFormat.appendFixed(text, details.neutralityLimit(), 0);
                } else {
                    text.append(this.ui.localise("DIP_DETAILS_RELATION_NEEDED"));
                    appendSigned(text, details.selectedRelation());
                    text.append(" < ");
                    appendSigned(text, details.acceptanceRelation());
                }
                text.append(')');
            }
            text.append('\n');
        }
        int accepted = details.actionAcceptedChange(action);
        int declined = details.actionDeclinedChange(action);
        if (accepted != 0 || declined != 0) {
            text.append(this.ui.localise("DIP_DETAILS_RELATION"));
            appendSigned(text, accepted);
            if (proposal) {
                text.append(' ').append(this.ui.localise("DIP_DETAILS_IF_ACCEPTED")).append(", ");
                appendSigned(text, declined);
                text.append(' ').append(this.ui.localise("DIP_DETAILS_IF_DECLINED"));
            }
        }
        this.actionDetails.setText(text);
    }

    private void refreshWarActionDetails(DiplomacyDetails details, CharArray text) {
        int warAction = this.hoveredWarAction;
        this.actionTitle.setText(this.warActionLabels[warAction]);
        text.append(this.warActionDescriptions[warAction]).append('\n');
        if (details.warId() != 0) {
            text.append(this.ui.localise("war_score")).append(" : ");
            this.textFormat.appendFixed(text, details.warScore(), 1).append('\n');
            text.append(this.ui.localise("war_peace_cost")).append(" : ");
            this.textFormat.appendFixed(text, details.warCost(), 1).append('\n');
            text.append(this.ui.localise("war_battles")).append(" : ").append(details.warBattles()).append('\n');
        }
        int refusal = details.warRefusal(warAction);
        if (refusal != WarRefusal.NONE.ordinal()) {
            text.append(this.ui.localise("DIP_DETAILS_BLOCKED")).append(this.warRefusalTexts[refusal]);
        }
        this.actionDetails.setText(text);
    }

    public String warActionLabel(int warAction) {
        return this.warActionLabels[warAction];
    }

    private static void appendSigned(CharArray text, int value) {
        if (value > 0) {
            text.append('+');
        }
        text.append(value);
    }
}
