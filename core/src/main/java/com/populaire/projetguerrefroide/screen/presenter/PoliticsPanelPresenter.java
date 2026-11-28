package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.populaire.projetguerrefroide.protocol.command.EnactLawCommand;
import com.populaire.projetguerrefroide.protocol.command.TakeDecisionCommand;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.CountryEvents;
import com.populaire.projetguerrefroide.protocol.response.PoliticsDetails;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.UiState;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.LocaleUtils;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.politics.PoliticsPanel;
import com.populaire.projetguerrefroide.ui.view.politics.PoliticsPanelListener;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class PoliticsPanelPresenter extends RequestingPresenter implements PoliticsPanelListener {
    private final UiContext uiContext;
    private final TextFormat textFormat;
    private PoliticsPanel politicsPanel;
    private RequestWatch<PoliticsDetails> politicsWatch;
    private RequestWatch<CountryEvents> decisionsWatch;
    private boolean opening;
    private int requestedLawIndex = -1;
    private int requestedRejections;

    public PoliticsPanelPresenter(GameSession session, UiContext uiContext, TextFormat textFormat) {
        super(session);
        this.uiContext = uiContext;
        this.textFormat = textFormat;
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        UiWindow layer = new UiWindow(ui);
        layer.setSize(stage.getWidth(), stage.getHeight());
        String language = this.uiContext.getSettings().getLanguage();
        DateText dateText = new DateText(this.uiContext.getLocalisation().get("DATE_FORMAT"), LocaleUtils.getLocale(language));
        this.politicsPanel = ui.add(layer, new PoliticsPanel(ui, this.session.uiCatalog(), dateText, this.textFormat, this), -560f, -399f, UiAnchor.CENTER);
        this.politicsPanel.setVisible(false);
        stage.addActor(layer);
        UiState uiState = this.session.uiState();
        this.politicsWatch = this.watch(RequestKind.POLITICS_DETAILS, new PoliticsDetails(), new PoliticsDetails(),
            uiState::politicsPanelOpen, params -> params.index(uiState.lawGroup()), RequestWatch.Staleness.EVERY_REVISION, this::applyPolitics);
        this.decisionsWatch = this.watch(RequestKind.COUNTRY_EVENTS, new CountryEvents(), new CountryEvents(),
            uiState::politicsPanelOpen, params -> { }, RequestWatch.Staleness.EVERY_REVISION, this::applyDecisions);
    }

    public void open() {
        UiState uiState = this.session.uiState();
        uiState.lawGroup(-1);
        uiState.politicsPanelOpen(true);
        this.opening = true;
        this.requestedLawIndex = -1;
        this.politicsPanel.setRequest(-1, PoliticsPanel.REQUEST_NONE);
        this.politicsWatch.invalidate();
        this.decisionsWatch.invalidate();
    }

    public void close() {
        UiState uiState = this.session.uiState();
        uiState.politicsPanelOpen(false);
        uiState.lawGroup(-1);
        this.opening = false;
        this.politicsPanel.setTouchable(Touchable.disabled);
        this.politicsPanel.setVisible(false);
    }

    private void applyPolitics(PoliticsDetails details) {
        if (!details.found()) {
            return;
        }
        if (this.requestedLawIndex >= 0) {
            if (details.enactingLawIndex() == this.requestedLawIndex) {
                this.requestedLawIndex = -1;
                this.politicsPanel.setRequest(-1, PoliticsPanel.REQUEST_NONE);
            } else if (this.session.rejectedCommands() != this.requestedRejections) {
                this.politicsPanel.setRequest(this.requestedLawIndex, PoliticsPanel.REQUEST_REFUSED);
                this.requestedLawIndex = -1;
            }
        }
        this.politicsPanel.bind(details);
        if (this.opening) {
            this.opening = false;
            this.politicsPanel.setTouchable(Touchable.enabled);
            this.politicsPanel.setVisible(true);
        }
    }

    @Override
    public void onClosePoliticsPanelClicked() {
        this.close();
    }

    @Override
    public void onLawGroupClicked(int lawGroupIndex) {
        this.session.uiState().lawGroup(lawGroupIndex);
    }

    private void applyDecisions(CountryEvents events) {
        this.politicsPanel.bindDecisions(events);
    }

    @Override
    public void onEnactLawClicked(int lawIndex) {
        this.requestedLawIndex = lawIndex;
        this.requestedRejections = this.session.rejectedCommands();
        this.politicsPanel.setRequest(lawIndex, PoliticsPanel.REQUEST_SENT);
        this.session.channel().send(new EnactLawCommand(this.session.uiCatalog().catalog().laws().entityId(lawIndex)));
        this.politicsWatch.invalidate();
    }

    @Override
    public void onTakeDecisionClicked(int decisionIndex) {
        this.session.channel().send(new TakeDecisionCommand(this.session.uiCatalog().catalog().events().decisionId(decisionIndex)));
        this.decisionsWatch.invalidate();
    }

    @Override
    public void dispose() {
    }
}
