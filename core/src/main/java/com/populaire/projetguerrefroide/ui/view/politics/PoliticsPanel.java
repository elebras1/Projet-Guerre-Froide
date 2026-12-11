package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.catalog.EventTable;
import com.populaire.projetguerrefroide.protocol.catalog.LawTable;
import com.populaire.projetguerrefroide.protocol.response.CountryEvents;
import com.populaire.projetguerrefroide.protocol.response.PoliticsDetails;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.widget.PieChart;
import com.populaire.projetguerrefroide.ui.widget.SkinDrawables;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiLedgerSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNewgameSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiPoliticsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiScrollbarsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class PoliticsPanel extends UiWindow {
    public static final int REQUEST_NONE = 0;
    public static final int REQUEST_SENT = 1;
    public static final int REQUEST_REFUSED = 2;
    private static final float PIE_DIAMETER = 104f;
    private static final int MAX_GROUP_LAWS = 16;
    private static final int VOTE_ROWS = 5;
    private static final int DAYS_PER_MONTH = 30;
    private final UiCatalog uiCatalog;
    private final DateText dateText;
    private final TextFormat textFormat;
    private final Drawable defaultPortrait;
    private final Drawable[] portraits;
    private final PieChart popularityChart;
    private final String[] lawNames;
    private final String[] lawDescriptions;
    private final String[] lawEffects;
    private final String[] lawPositions;
    private final String[] groupNames;
    private final String[] groupEnactmentTimes;
    private final CharArray electionText = new CharArray(64);
    private final CharArray voteTitleText = new CharArray(96);
    private final CharArray statusText = new CharArray(256);
    private final CharArray unityText = new CharArray(64);
    private final CharArray electorateText = new CharArray(96);
    private final CharArray militancyText = new CharArray(48);
    private final CharArray consciousnessText = new CharArray(48);
    private final CharArray dateChars = new CharArray(32);
    private final CharArray[] legendShares;
    private final CharArray[] voteShares;
    private final CharArray[] lawSupportTexts = new CharArray[MAX_GROUP_LAWS];
    private final CharArray[] lawStateTexts = new CharArray[MAX_GROUP_LAWS];
    private final int[] lawIndexes = new int[MAX_GROUP_LAWS];
    private final int[] voteOrder;
    private final Runnable[] enactActions = new Runnable[MAX_GROUP_LAWS];
    private final PoliticsPanelListener listener;
    private int boundLawGroup = -1;
    private int boundDecisionCount = -1;
    private int requestLawIndex = -1;
    private int requestStatus = REQUEST_NONE;
    private final Image bgPoliticsShadow;
    private final Image bgCountryskin;
    private final Image bgPolitics;
    private final Image lawsPaperExtension;
    private final Image bgPoliticsMain;
    private final Image bgPoliticsPaperclip;
    private final Image electionsTrackCover;
    private final Button closeButton;
    private final Label headline;
    private final Label electionLabel;
    private final Label voteTitle;
    private final VoteEntry[] voteEntries;
    private final UiList<DecisionEntry> decisionsListbox;
    private final MinisterEntry headOfState;
    private final MinisterEntry headOfGovernment;
    private final UiList<UiWindow> policiesList1;
    private final UiList<UiWindow> policiesList2;
    private final Image tape1;
    private final Image tape2;
    private final Image factionSymbolIcon;
    private final FlagImage countryFlag;
    private final Label countryName;
    private final Label governmentType;
    private final Label governmentDesc;
    private final Image chartOverlay;
    private final StratWarfare stratWarfare;
    private final OrgChart orgChart;
    private final Label popularityLabel;
    private final UiList<PoliticalLegendItem> politicalLegend;
    private final Label lawsLabel;
    private final UiList<CurrentLawEntry> lawsListbox;
    private final Label ideasLabel;
    private final UiList<UiWindow> ideasListbox;
    private final Label situationLabel;
    private final Label decisionsLabel;
    private final Label unityLabel;
    private final Label electorateLabel;
    private final Label militancyLabel;
    private final Label consciousnessLabel;
    private final Button liberateCountry;
    private final Label liberateLabel;
    private final Button createPuppet;
    private final Label puppetLabel;
    private final MinisterSelectWin ministerSelectWin;
    private final PuppetSelect puppetSelect;
    private final LiberateSelect liberateSelect;
    private final LawSelectionWindow lawSelectionWindow;
    private final IdeaSelectionWindow ideaSelectionWindow;
    private final GovPolicySelectionWindow govPolicySelectionWindow;
    private final PolicySelectionWindow policySelectionWindow;

    public PoliticsPanel(UiBuilder ui, UiCatalog uiCatalog, DateText dateText, TextFormat textFormat, PoliticsPanelListener listener) {
        super(ui, 1120f, 798f);
        this.uiCatalog = uiCatalog;
        this.dateText = dateText;
        this.textFormat = textFormat;
        this.listener = listener;
        Skin ledgerSkin = ui.skin(Skins.UI_LEDGER);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        Skin uiSkin = ui.skin(Skins.UI);
        Skin newGameSkin = ui.skin(Skins.UI_NEWGAME);
        this.bgPoliticsShadow = ui.image(this, ledgerSkin, UiLedgerSkin.Drawables.BG_SHADOW, 14f, 22f, UiAnchor.UPPER_LEFT);
        this.bgCountryskin = ui.image(this, ledgerSkin, UiLedgerSkin.Drawables.COUNTRY_BG, 10030f, 35f, UiAnchor.UPPER_LEFT);
        this.bgPolitics = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.BG_POLITICS, -22f, -5f, UiAnchor.UPPER_LEFT);
        this.lawsPaperExtension = ui.regionImage(this, politicsSkin, UiPoliticsSkin.Drawables.BG_POLITICS, 755, 439, 330, 127, 733f, 562f, UiAnchor.UPPER_LEFT);
        this.electionsTrackCover = ui.regionImage(this, politicsSkin, UiPoliticsSkin.Drawables.BG_POLITICS, 330, 614, 14, 95, 370f, 609f, UiAnchor.UPPER_LEFT);
        this.bgPoliticsMain = ui.regionImage(this, politicsSkin, UiPoliticsSkin.Drawables.BG_POLITICS_MAIN, 0, 0, 740, 100, 6f, 55f, UiAnchor.UPPER_LEFT);
        this.bgPoliticsPaperclip = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.BG_POLITICS_PAPER_CLIP, 722f, 365f, UiAnchor.UPPER_LEFT);
        this.closeButton = ui.button(this, uiSkin, UiSkin.Styles.Button.CLOSE_BTN, 1035f, 29f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.closeButton, Input.Keys.ESCAPE);
        this.headline = ui.label(this, "headline_politics", FontsSkin.Styles.Label.JOCKEY_30_GLOW_GREEN, 45f, 30f, -1f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.electionLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16, 60f, 584f, 328f, 20f, Align.center, UiAnchor.UPPER_LEFT);
        this.voteTitle = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 68f, 617f, 296f, 16f, Align.left, UiAnchor.UPPER_LEFT);
        this.voteTitle.setEllipsis(true);
        int ideologyCount = uiCatalog.catalog().ideologies().size();
        this.voteEntries = new VoteEntry[ideologyCount];
        for (int i = 0; i < ideologyCount; i++) {
            this.voteEntries[i] = ui.add(this, new VoteEntry(ui), 70f + (i / VOTE_ROWS) * 152f, 630f + (i % VOTE_ROWS) * 14.5f, UiAnchor.UPPER_LEFT);
        }
        this.decisionsListbox = ui.list(this, 54f, 184f, 311f, 99f, UiAnchor.UPPER_LEFT, 2f, 10f, 10f, DecisionEntry::new);
        this.decisionsListbox.setScrollStep(33f);
        this.decisionsLabel = ui.label(this, "NATDECISION", FontsSkin.Styles.Label.JOCKEY_16, 54f, 158f, 311f, 20f, Align.center, UiAnchor.UPPER_LEFT);
        this.headOfState = ui.add(this, new MinisterEntry(ui), 63f, 72f, UiAnchor.UPPER_LEFT);
        this.headOfGovernment = ui.add(this, new MinisterEntry(ui), 401f, 72f, UiAnchor.UPPER_LEFT);
        this.policiesList1 = ui.list(this, 58f, 170f, 220f, 400f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, UiWindow::new);
        this.policiesList2 = ui.list(this, 398f, 170f, 220f, 400f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, UiWindow::new);
        this.tape1 = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.POLITICS_TAPE_LEFT, 34f, 138f, UiAnchor.UPPER_LEFT);
        this.tape2 = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.POLITICS_TAPE_RIGHT, 385f, 156f, UiAnchor.UPPER_LEFT);
        this.factionSymbolIcon = ui.image(this, newGameSkin, UiNewgameSkin.Drawables.ICON_FACTION_NONALIGNED, 770f, 80f, UiAnchor.UPPER_LEFT);
        this.countryFlag = ui.flag(this, uiSkin, UiSkin.Drawables.FLAG_ALPHA, UiSkin.Drawables.FLAG_OVERLAY, 719f, 65f, UiAnchor.UPPER_LEFT);
        this.countryName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_BLACK, 824f, 80f, 218f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.governmentType = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 830f, 97f, 218f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.governmentDesc = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 847f, 122f, 200f, 64f, Align.top, UiAnchor.UPPER_LEFT, 2f, 0f);
        this.popularityChart = ui.add(this, new PieChart(ui.context().getColorTexturePool().whiteRegion(), ideologyCount, PIE_DIAMETER), -367f, 205f, UiAnchor.UPPER_RIGHT);
        this.chartOverlay = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.CHART_OVERLAY, -377f, 196f, UiAnchor.UPPER_RIGHT);
        this.stratWarfare = ui.add(this, new StratWarfare(ui), 460f, 564f, UiAnchor.UPPER_LEFT);
        this.stratWarfare.setVisible(false);
        this.orgChart = ui.add(this, new OrgChart(ui), -9795f, 137f, UiAnchor.UPPER_LEFT);
        this.orgChart.setVisible(false);
        this.popularityLabel = ui.label(this, "POLITICAL_POPULARITY", FontsSkin.Styles.Label.JOCKEY_14_DARK, 670f, 160f, 218f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.politicalLegend = ui.list(this, 853f, 148f, 210f, 216f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, PoliticalLegendItem::new);
        this.lawsLabel = ui.label(this, "LAWS", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 745f, 413f, 280f, 32f, Align.top, UiAnchor.UPPER_LEFT);
        this.lawsListbox = ui.list(this, UiScrollbarsSkin.Styles.Scrollpane.SHORT, 741f, 434f, 293f, 256f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, CurrentLawEntry::new);
        this.lawsListbox.setScrollStep(16f);
        this.ideasLabel = ui.label(this, "NATIDEAS", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 751f, 622f, 280f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.ideasListbox = ui.list(this, 749f, 644f, 252f, 160f, UiAnchor.UPPER_LEFT, 1f, 10f, 10f, UiWindow::new);
        this.situationLabel = ui.label(this, "POLITICS_SITUATION", FontsSkin.Styles.Label.JOCKEY_16, 402f, 584f, 316f, 20f, Align.center, UiAnchor.UPPER_LEFT);
        this.unityLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 406f, 617f, 308f, 15f, Align.center, UiAnchor.UPPER_LEFT);
        this.electorateLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 406f, 637f, 308f, 15f, Align.center, UiAnchor.UPPER_LEFT);
        this.electorateLabel.setEllipsis(true);
        this.militancyLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 406f, 674f, 143f, 28f, Align.center, UiAnchor.UPPER_LEFT);
        this.consciousnessLabel = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 570f, 674f, 143f, 28f, Align.center, UiAnchor.UPPER_LEFT);
        this.liberateCountry = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POL_BIG_BTN, 404f, 672f, UiAnchor.UPPER_LEFT);
        this.liberateLabel = ui.label(this, "LIBERATE_COUNTRY", FontsSkin.Styles.Label.JOCKEY_16_DARK, 372f, 680f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.createPuppet = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POL_BIG_BTN, 568f, 672f, UiAnchor.UPPER_LEFT);
        this.puppetLabel = ui.label(this, "CREATE_PUPPET", FontsSkin.Styles.Label.JOCKEY_16_DARK, 536f, 680f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.ministerSelectWin = ui.add(this, new MinisterSelectWin(ui), -21f, -8f, UiAnchor.UPPER_LEFT);
        this.ministerSelectWin.setVisible(false);
        this.puppetSelect = ui.add(this, new PuppetSelect(ui), -15f, -8f, UiAnchor.UPPER_LEFT);
        this.puppetSelect.setVisible(false);
        this.liberateSelect = ui.add(this, new LiberateSelect(ui), -15f, -6f, UiAnchor.UPPER_LEFT);
        this.liberateSelect.setVisible(false);
        this.lawSelectionWindow = ui.add(this, new LawSelectionWindow(ui), 49f, 153f, UiAnchor.UPPER_LEFT);
        this.ideaSelectionWindow = ui.add(this, new IdeaSelectionWindow(ui), -15f, -8f, UiAnchor.UPPER_LEFT);
        this.ideaSelectionWindow.setVisible(false);
        this.govPolicySelectionWindow = ui.add(this, new GovPolicySelectionWindow(ui), -15f, -8f, UiAnchor.UPPER_LEFT);
        this.govPolicySelectionWindow.setVisible(false);
        this.policySelectionWindow = ui.add(this, new PolicySelectionWindow(ui), -15f, -6f, UiAnchor.UPPER_LEFT);
        this.policySelectionWindow.setVisible(false);

        this.bgCountryskin.setVisible(false);
        this.policiesList1.setVisible(false);
        this.policiesList2.setVisible(false);
        this.tape1.setVisible(false);
        this.tape2.setVisible(false);
        this.factionSymbolIcon.setVisible(false);
        this.ideasLabel.setVisible(false);
        this.ideasListbox.setVisible(false);
        this.liberateCountry.setVisible(false);
        this.liberateLabel.setVisible(false);
        this.createPuppet.setVisible(false);
        this.puppetLabel.setVisible(false);
        ui.onClick(this.closeButton, listener::onClosePoliticsPanelClicked);

        Catalog catalog = uiCatalog.catalog();
        Skin portraitsSkin = ui.skin(Skins.PORTRAITS);
        this.defaultPortrait = SkinDrawables.optional(portraitsSkin, "admin_type", politicsSkin.getDrawable(UiPoliticsSkin.Drawables.EMPTY_POSITION_MINISTER));
        this.portraits = new Drawable[catalog.ministers().size()];
        for (int i = 0; i < this.portraits.length; i++) {
            String image = catalog.ministerImage(i);
            this.portraits[i] = image != null ? SkinDrawables.optional(portraitsSkin, image, this.defaultPortrait) : this.defaultPortrait;
        }
        this.legendShares = new CharArray[ideologyCount];
        this.voteShares = new CharArray[ideologyCount];
        this.voteOrder = new int[ideologyCount];
        for (int i = 0; i < ideologyCount; i++) {
            this.legendShares[i] = new CharArray(16);
            this.voteShares[i] = new CharArray(16);
        }
        this.politicalLegend.setRowCount(ideologyCount);
        int lawGroupCount = catalog.lawGroups().size();
        this.groupNames = new String[lawGroupCount];
        this.groupEnactmentTimes = new String[lawGroupCount];
        LawTable lawTable = catalog.lawTable();
        for (int g = 0; g < lawGroupCount; g++) {
            this.groupNames[g] = uiCatalog.localized(catalog.lawGroups().nameId(g));
            int months = Math.max(1, Math.round(lawTable.groupEnactmentDays(g) / (float) DAYS_PER_MONTH));
            this.groupEnactmentTimes[g] = ui.localise("LAW_ENACTMENT_TIME") + months + ui.localise(months == 1 ? "LAW_MONTH" : "LAW_MONTHS");
        }
        this.lawsListbox.setRowCount(lawGroupCount);
        for (int g = 0; g < lawGroupCount; g++) {
            int lawGroupIndex = g;
            this.lawsListbox.row(g).setOnSelect(() -> listener.onLawGroupClicked(lawGroupIndex));
        }
        int lawCount = catalog.laws().size();
        this.lawNames = new String[lawCount];
        this.lawDescriptions = new String[lawCount];
        this.lawEffects = new String[lawCount];
        this.lawPositions = new String[lawCount];
        for (int l = 0; l < lawCount; l++) {
            String nameId = catalog.laws().nameId(l);
            this.lawNames[l] = uiCatalog.localized(nameId);
            this.lawDescriptions[l] = ui.localise(nameId + "_desc");
            this.lawEffects[l] = this.effectsText(ui, lawTable, l);
            this.lawPositions[l] = this.positionsText(ui, catalog, lawTable, l);
        }
        for (int i = 0; i < MAX_GROUP_LAWS; i++) {
            int position = i;
            this.lawSupportTexts[i] = new CharArray(128);
            this.lawStateTexts[i] = new CharArray(256);
            this.enactActions[i] = () -> listener.onEnactLawClicked(this.lawIndexes[position]);
        }
    }

    private String effectsText(UiBuilder ui, LawTable lawTable, int lawIndex) {
        CharArray text = new CharArray(128);
        text.append(ui.localise("LAW_EFFECTS"));
        int count = lawTable.modifierCount(lawIndex);
        if (count == 0) {
            text.append(ui.localise("LAW_NO_EFFECT"));
        }
        for (int m = 0; m < count; m++) {
            if (m > 0) {
                text.append(", ");
            }
            String modifier = lawTable.modifierNameId(lawIndex, m);
            float value = lawTable.modifierValue(lawIndex, m);
            text.append(ui.localise("modifier_" + modifier));
            switch (modifier) {
                case "state_construction" -> {
                }
                case "slavery_allowed" -> text.append(' ').append(ui.localise(value > 0f ? "LAW_ALLOWED" : "LAW_FORBIDDEN"));
                case "administered_wages" -> {
                    text.append(" = ");
                    this.textFormat.appendFixed(text, value, 1);
                }
                default -> {
                    if (lawTable.modifierOverride(lawIndex, m)) {
                        text.append(" = ");
                        this.textFormat.appendPercent(text, value, 0);
                    } else {
                        text.append(' ');
                        this.textFormat.appendSignedPercent(text, value);
                    }
                }
            }
        }
        return text.toString();
    }

    private String positionsText(UiBuilder ui, Catalog catalog, LawTable lawTable, int lawIndex) {
        CharArray text = new CharArray(128);
        text.append(ui.localise("LAW_SUPPORTERS"));
        this.appendIdeologies(ui, text, catalog, lawTable, lawIndex, 1f);
        text.append(" - ").append(ui.localise("LAW_OPPONENTS"));
        this.appendIdeologies(ui, text, catalog, lawTable, lawIndex, -1f);
        return text.toString();
    }

    private void appendIdeologies(UiBuilder ui, CharArray text, Catalog catalog, LawTable lawTable, int lawIndex, float side) {
        boolean any = false;
        for (int k = 0; k < catalog.ideologies().size(); k++) {
            if (lawTable.position(lawIndex, k) * side > 0f) {
                if (any) {
                    text.append(", ");
                }
                text.append(this.uiCatalog.localized(catalog.ideologies().nameId(k)));
                any = true;
            }
        }
        if (!any) {
            text.append(ui.localise("LAW_NOBODY"));
        }
    }

    public void setRequest(int lawIndex, int status) {
        this.requestLawIndex = lawIndex;
        this.requestStatus = status;
    }

    public void bind(PoliticsDetails details) {
        Catalog catalog = this.uiCatalog.catalog();
        int countryIndex = details.countryIndex();
        this.countryFlag.setFlag(this.uiCatalog.flag(countryIndex));
        this.countryName.setText(this.uiCatalog.countryName(countryIndex));
        int governmentIndex = details.governmentIndex();
        this.governmentType.setText(governmentIndex >= 0 ? this.uiCatalog.localized(catalog.governments().nameId(governmentIndex)) : null);
        int ruling = details.rulingIdeologyIndex();
        this.governmentDesc.setText(ruling >= 0 ? this.uiCatalog.localized(catalog.ideologies().nameId(ruling)) : null);
        this.bindMinister(this.headOfState, details.headOfStateIndex(), "HEAD_OF_STATE", details.headOfStateIdeologyIndex());
        this.bindMinister(this.headOfGovernment, details.headOfGovernmentIndex(), "HEAD_OF_GOVERNMENT", details.headOfGovernmentIdeologyIndex());
        this.bindPopularity(details);
        this.bindElections(details);
        this.bindSituation(details);
        int selectedGroup = details.selectedLawGroupIndex();
        for (int g = 0; g < details.lawGroupCount() && g < this.lawsListbox.getRowCount(); g++) {
            int lawIndex = details.activeLawIndex(g);
            this.lawsListbox.row(g).setLaw(this.groupNames[g], lawIndex >= 0 ? this.lawNames[lawIndex] : null, g == selectedGroup);
        }
        this.bindLawSelection(details);
        this.bindStatus(details);
    }

    private void bindMinister(MinisterEntry entry, int ministerIndex, String roleKey, int ideologyIndex) {
        Catalog catalog = this.uiCatalog.catalog();
        entry.setMinister(ministerIndex >= 0 ? this.portraits[ministerIndex] : this.defaultPortrait,
            ministerIndex >= 0 ? catalog.ministers().nameId(ministerIndex) : null,
            this.ui.localise(roleKey),
            ideologyIndex >= 0 ? this.uiCatalog.localized(catalog.ideologies().nameId(ideologyIndex)) : null,
            ideologyIndex >= 0 ? catalog.ideologies().color(ideologyIndex) : 0);
    }

    private void bindPopularity(PoliticsDetails details) {
        Catalog catalog = this.uiCatalog.catalog();
        int count = Math.min(details.ideologyCount(), this.legendShares.length);
        int popular = 0;
        for (int i = 1; i < count; i++) {
            if (details.popularity(i) > details.popularity(popular)) {
                popular = i;
            }
        }
        this.popularityChart.clearShares();
        for (int i = 0; i < count; i++) {
            float share = details.popularity(i);
            this.popularityChart.addShare(share, catalog.ideologies().color(i));
            CharArray text = this.legendShares[i];
            text.clear();
            this.textFormat.appendFixed(text, share * 100f, 0);
            this.politicalLegend.row(i).setIdeology(catalog.ideologies().color(i), this.uiCatalog.localized(catalog.ideologies().nameId(i)), text, i == details.rulingIdeologyIndex(), i == popular);
        }
    }

    private void bindElections(PoliticsDetails details) {
        Catalog catalog = this.uiCatalog.catalog();
        CharArray election = this.electionText;
        election.clear();
        if (details.nextElectionDay() != 0) {
            election.append(this.ui.localise("POLITICS_NEXT_ELECTION"));
            election.append(this.dateText.format(this.dateChars, details.nextElectionDay()));
        } else {
            election.append(this.ui.localise("POLITICS_NO_ELECTION"));
        }
        this.electionLabel.setText(election);
        CharArray title = this.voteTitleText;
        title.clear();
        title.append(this.ui.localise("POLITICS_VOTE_INTENTIONS"));
        if (details.lastElectionDay() != 0) {
            title.append(" (").append(this.ui.localise("POLITICS_LAST_ELECTION"));
            title.append(this.dateText.format(this.dateChars, details.lastElectionDay())).append(')');
        }
        this.voteTitle.setText(title);
        int count = Math.min(details.ideologyCount(), this.voteEntries.length);
        float measuredTotal = 0f;
        for (int i = 0; i < count; i++) {
            measuredTotal += details.voteIntention(i);
        }
        boolean measured = measuredTotal > 0f;
        for (int i = 0; i < count; i++) {
            int position = i;
            float share = this.voteShare(details, i, measured);
            while (position > 0 && this.voteShare(details, this.voteOrder[position - 1], measured) < share) {
                this.voteOrder[position] = this.voteOrder[position - 1];
                position--;
            }
            this.voteOrder[position] = i;
        }
        for (int row = 0; row < count; row++) {
            int ideology = this.voteOrder[row];
            CharArray text = this.voteShares[row];
            text.clear();
            this.textFormat.appendPercent(text, this.voteShare(details, ideology, measured), 0);
            this.voteEntries[row].setVote(catalog.ideologies().color(ideology), this.uiCatalog.localized(catalog.ideologies().nameId(ideology)), text);
        }
    }

    private float voteShare(PoliticsDetails details, int ideologyIndex, boolean measured) {
        return measured ? details.voteIntention(ideologyIndex) : details.popularity(ideologyIndex);
    }

    private void bindSituation(PoliticsDetails details) {
        CharArray unity = this.unityText;
        unity.clear();
        unity.append(this.ui.localise("POLITICS_NATIONAL_UNITY"));
        this.textFormat.appendFixed(unity, details.nationalUnity(), 0).append('%');
        this.unityLabel.setText(unity);
        CharArray electorate = this.electorateText;
        electorate.clear();
        electorate.append(this.ui.localise("POLITICS_ELECTORATE"));
        int powerLaw = details.politicalPowerLawIndex();
        if (powerLaw >= 0) {
            electorate.append(this.lawNames[powerLaw]);
        }
        if (details.electorateShare() >= 0f) {
            electorate.append(" (");
            this.textFormat.appendPercent(electorate, details.electorateShare(), 0);
            electorate.append(this.ui.localise("POLITICS_OF_POPULATION")).append(')');
        }
        this.electorateLabel.setText(electorate);
        CharArray militancy = this.militancyText;
        militancy.clear();
        militancy.append(this.ui.localise("POLITICS_MILITANCY")).append('\n');
        this.textFormat.appendFixed(militancy, details.militancy(), 2).append(" / 10");
        this.militancyLabel.setText(militancy);
        CharArray consciousness = this.consciousnessText;
        consciousness.clear();
        consciousness.append(this.ui.localise("POLITICS_CONSCIOUSNESS")).append('\n');
        this.textFormat.appendFixed(consciousness, details.consciousness(), 2).append(" / 10");
        this.consciousnessLabel.setText(consciousness);
    }

    private void bindLawSelection(PoliticsDetails details) {
        int lawGroupIndex = details.selectedLawGroupIndex();
        Catalog catalog = this.uiCatalog.catalog();
        this.lawSelectionWindow.setCategory(this.groupNames[lawGroupIndex], this.groupEnactmentTimes[lawGroupIndex]);
        UiList<PossibleLawEntry> list = this.lawSelectionWindow.lawList();
        int count = Math.min(details.groupLawCount(), MAX_GROUP_LAWS);
        list.setRowCount(count);
        for (int position = 0; position < count; position++) {
            PossibleLawEntry entry = list.row(position);
            int lawIndex = details.groupLawIndex(position);
            this.lawIndexes[position] = lawIndex;
            entry.setOnSelect(this.enactActions[position]);
            int state = details.groupLawState(position);
            float supportFor = details.groupLawSupportFor(position);
            float supportAgainst = details.groupLawSupportAgainst(position);
            CharArray support = this.lawSupportTexts[position];
            support.clear();
            support.append(this.uiCatalog.localized(state == PoliticsDetails.LAW_ACTIVE ? "LAW_SUPPORT_CURRENT" : "LAW_SUPPORT"));
            this.appendSupport(support, supportFor, supportAgainst, state != PoliticsDetails.LAW_ACTIVE);
            CharArray text = this.lawStateTexts[position];
            text.clear();
            boolean blocked = false;
            switch (state) {
                case PoliticsDetails.LAW_ACTIVE -> text.append(this.ui.localise("LAW_STATE_ACTIVE"));
                case PoliticsDetails.LAW_ENACTING -> {
                    text.append(this.ui.localise("POLITICS_ENACTING"));
                    text.append(this.dateText.format(this.dateChars, details.enactmentEndDay()));
                }
                case PoliticsDetails.LAW_ENACTABLE -> {
                    text.append(this.ui.localise("LAW_STATE_ENACTABLE"));
                    int governmentIndex = details.groupLawGovernmentIndex(position);
                    if (governmentIndex >= 0 && governmentIndex != details.governmentIndex()) {
                        text.append(". ").append(this.ui.localise("LAW_STATE_GOVERNMENT")).append(this.uiCatalog.localized(catalog.governments().nameId(governmentIndex)));
                    }
                }
                case PoliticsDetails.LAW_BUSY -> {
                    blocked = true;
                    text.append(this.ui.localise("LAW_STATE_BUSY"));
                    if (details.enactingLawIndex() >= 0) {
                        text.append(this.lawNames[details.enactingLawIndex()]);
                    }
                }
                case PoliticsDetails.LAW_MISSING_TECHNOLOGY -> {
                    blocked = true;
                    text.append(this.ui.localise("LAW_STATE_MISSING_TECHNOLOGY"));
                    LawTable lawTable = catalog.lawTable();
                    boolean first = true;
                    for (int r = 0; r < lawTable.requirementCount(lawIndex); r++) {
                        if (details.groupLawRequirementMissing(position, r)) {
                            if (!first) {
                                text.append(", ");
                            }
                            text.append(this.uiCatalog.localized(lawTable.requirementNameId(lawIndex, r)));
                            first = false;
                        }
                    }
                }
                default -> {
                    blocked = true;
                    text.append(this.ui.localise("LAW_STATE_INCOMPATIBLE"));
                    int governmentIndex = details.groupLawGovernmentIndex(position);
                    if (governmentIndex >= 0) {
                        text.append(". ").append(this.ui.localise("LAW_CANDIDATE_GOVERNMENT")).append(this.uiCatalog.localized(catalog.governments().nameId(governmentIndex)));
                        int conflicts = details.groupLawConflictCount(position);
                        if (conflicts > 0) {
                            text.append(", ").append(this.ui.localise("LAW_CHANGE_FIRST"));
                            for (int c = 0; c < conflicts; c++) {
                                int conflictLaw = details.groupLawConflictLawIndex(position, c);
                                if (c > 0) {
                                    text.append(", ");
                                }
                                if (conflictLaw >= 0) {
                                    text.append(this.lawNames[conflictLaw]).append(" (").append(this.groupNames[catalog.lawGroupIndex(conflictLaw)]).append(')');
                                }
                            }
                        }
                    }
                }
            }
            entry.setLaw(this.lawNames[lawIndex], this.lawDescriptions[lawIndex], this.lawEffects[lawIndex], support, text,
                state == PoliticsDetails.LAW_ACTIVE, state == PoliticsDetails.LAW_ENACTABLE, blocked);
        }
        if (lawGroupIndex != this.boundLawGroup) {
            this.boundLawGroup = lawGroupIndex;
            list.layout();
            list.setScrollY(0f);
            list.updateVisualScroll();
        }
    }

    public void bindDecisions(CountryEvents events) {
        if (!events.found()) {
            return;
        }
        EventTable eventTable = this.uiCatalog.catalog().events();
        int count = events.decisionCount();
        this.decisionsListbox.setRowCount(count);
        for (int d = 0; d < count; d++) {
            int decisionIndex = events.decisionIndex(d);
            DecisionEntry entry = this.decisionsListbox.row(d);
            entry.setOnSelect(() -> this.listener.onTakeDecisionClicked(decisionIndex));
            entry.setDecision(this.uiCatalog.localized(eventTable.decisionName(decisionIndex) + "_title"),
                events.decisionState(d) == CountryEvents.DECISION_POSSIBLE);
        }
        if (this.boundDecisionCount != count) {
            this.boundDecisionCount = count;
            this.decisionsListbox.layout();
            this.decisionsListbox.setScrollY(0f);
            this.decisionsListbox.updateVisualScroll();
        }
    }

    private void appendSupport(CharArray text, float supportFor, float supportAgainst, boolean outcome) {
        text.append(this.ui.localise("LAW_FOR"));
        this.textFormat.appendPercent(text, supportFor, 0);
        text.append(", ").append(this.ui.localise("LAW_AGAINST"));
        this.textFormat.appendPercent(text, supportAgainst, 0);
        if (outcome) {
            text.append(" - ").append(this.uiCatalog.localized(supportFor > supportAgainst ? "LAW_WOULD_PASS" : "LAW_WOULD_FAIL"));
        }
    }

    private void bindStatus(PoliticsDetails details) {
        CharArray text = this.statusText;
        text.clear();
        int tone = 0;
        if (this.requestStatus == REQUEST_REFUSED && this.requestLawIndex >= 0) {
            tone = -1;
            text.append(this.ui.localise("LAW_REQUEST_REFUSED")).append(this.lawNames[this.requestLawIndex]).append('.');
        } else if (this.requestStatus == REQUEST_SENT && this.requestLawIndex >= 0) {
            text.append(this.ui.localise("LAW_REQUEST_SENT")).append(this.lawNames[this.requestLawIndex]).append("...");
        } else if (details.enactingLawIndex() >= 0) {
            text.append(this.ui.localise("LAW_BANNER_ENACTING")).append(this.lawNames[details.enactingLawIndex()]);
            text.append(this.ui.localise("LAW_BANNER_VOTE")).append(this.dateText.format(this.dateChars, details.enactmentEndDay())).append(".\n");
            text.append(this.ui.localise("LAW_SUPPORT"));
            this.appendSupport(text, details.enactingSupportFor(), details.enactingSupportAgainst(), true);
            text.append('.');
        } else if (details.lastEnactedLawIndex() >= 0) {
            tone = details.lastEnactmentPassed() ? 1 : -1;
            text.append(this.uiCatalog.localized(details.lastEnactmentPassed() ? "LAW_LAST_PASSED" : "LAW_LAST_FAILED")).append(this.lawNames[details.lastEnactedLawIndex()]);
            if (details.lastEnactmentDay() != 0) {
                text.append(this.ui.localise("LAW_ON")).append(this.dateText.format(this.dateChars, details.lastEnactmentDay()));
            }
            text.append(" (").append(this.ui.localise("LAW_NET_SUPPORT")).append(' ');
            this.textFormat.appendSignedPercent(text, details.lastEnactmentSupport(), 0).append(").");
        } else {
            text.append(this.ui.localise("LAW_BANNER_IDLE"));
        }
        this.lawSelectionWindow.setStatus(text, tone);
    }
}
