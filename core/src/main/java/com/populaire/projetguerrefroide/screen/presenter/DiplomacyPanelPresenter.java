package com.populaire.projetguerrefroide.screen.presenter;

import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.command.OfferPeaceCommand;
import com.populaire.projetguerrefroide.protocol.command.DeclareWarCommand;
import com.populaire.projetguerrefroide.protocol.command.GameCommand;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticActionCommand;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.DiplomacyDetails;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.UiState;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.diplomacy.DiplomacyPanel;
import com.populaire.projetguerrefroide.ui.view.diplomacy.DiplomacyPanelListener;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DiplomacyPanelPresenter extends RequestingPresenter implements DiplomacyPanelListener {
    private final UiContext uiContext;
    private final TextFormat textFormat;
    private final CharArray resultText = new CharArray(160);
    private DiplomacyPanel diplomacyPanel;
    private RequestWatch<DiplomacyDetails> diplomacyWatch;
    private boolean opening;
    private DiplomaticAction requestedAction;
    private int requestedCountry = -1;
    private int requestedRejections;
    private int requestedResults;

    public DiplomacyPanelPresenter(GameSession session, UiContext uiContext, TextFormat textFormat) {
        super(session);
        this.uiContext = uiContext;
        this.textFormat = textFormat;
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        UiWindow layer = new UiWindow(ui);
        layer.setSize(stage.getWidth(), stage.getHeight());
        this.diplomacyPanel = ui.add(layer, new DiplomacyPanel(ui, this.session.uiCatalog(), this.textFormat, this), -555f, -340f, UiAnchor.CENTER);
        this.diplomacyPanel.setVisible(false);
        stage.addActor(layer);
        UiState uiState = this.session.uiState();
        this.diplomacyWatch = this.watch(RequestKind.DIPLOMACY_DETAILS, new DiplomacyDetails(), new DiplomacyDetails(),
            uiState::diplomacyPanelOpen, params -> params.index(uiState.diplomacyCountry()), RequestWatch.Staleness.EVERY_REVISION, this::applyDiplomacy);
    }

    public void open(int countryIndex) {
        UiState uiState = this.session.uiState();
        uiState.diplomacyCountry(countryIndex);
        uiState.diplomacyPanelOpen(true);
        this.opening = true;
        this.requestedAction = null;
        this.diplomacyPanel.reset();
        this.diplomacyWatch.invalidate();
    }

    public void close() {
        this.session.uiState().diplomacyPanelOpen(false);
        this.opening = false;
        this.diplomacyPanel.setTouchable(Touchable.disabled);
        this.diplomacyPanel.setVisible(false);
    }

    private void applyDiplomacy(DiplomacyDetails details) {
        if (!details.found()) {
            return;
        }
        this.diplomacyPanel.bind(details);
        if (this.opening) {
            this.opening = false;
            this.diplomacyPanel.setTouchable(Touchable.enabled);
            this.diplomacyPanel.setVisible(true);
        }
    }

    @Override
    protected void afterRequests(float delta) {
        if (this.requestedAction == null) {
            return;
        }
        if (this.session.diplomacyResultCount() != this.requestedResults) {
            GameSession.DiplomacyResult result = this.session.lastDiplomacyResult();
            this.showResult(result.action(), this.session.uiCatalog().catalog().countries().indexOf(result.countryId()),
                result.accepted() ? DiplomacyPanel.RESULT_ACCEPTED : DiplomacyPanel.RESULT_DECLINED);
            this.requestedAction = null;
            this.diplomacyWatch.invalidate();
        } else if (this.session.rejectedCommands() != this.requestedRejections) {
            this.showResult(this.requestedAction, this.requestedCountry, DiplomacyPanel.RESULT_REFUSED);
            this.requestedAction = null;
        }
    }

    private void showResult(DiplomaticAction action, int countryIndex, int result) {
        UiCatalog uiCatalog = this.session.uiCatalog();
        CharArray text = this.resultText;
        text.clear();
        String key = switch (result) {
            case DiplomacyPanel.RESULT_SENT -> "DIP_RESULT_SENT";
            case DiplomacyPanel.RESULT_ACCEPTED -> "DIP_RESULT_ACCEPTED";
            case DiplomacyPanel.RESULT_DECLINED -> "DIP_RESULT_DECLINED";
            default -> "DIP_RESULT_REFUSED";
        };
        text.append(this.uiContext.getLocalisation().getOrDefault(key, key)).append(' ').append(this.diplomacyPanel.actionLabel(action));
        if (countryIndex >= 0) {
            text.append(" - ").append(uiCatalog.countryName(countryIndex));
        }
        this.diplomacyPanel.setResult(text, result);
    }

    @Override
    public void onCloseDiplomacyPanelClicked() {
        this.close();
    }

    @Override
    public void onDiplomacyCountrySelected(int countryIndex) {
        this.session.uiState().diplomacyCountry(countryIndex);
    }

    @Override
    public void onDiplomaticActionClicked(DiplomaticAction action) {
        DiplomacyDetails details = this.diplomacyWatch.response();
        int countryIndex = details != null ? details.selectedIndex() : -1;
        if (countryIndex < 0) {
            return;
        }
        this.requestedAction = action;
        this.requestedCountry = countryIndex;
        this.requestedRejections = this.session.rejectedCommands();
        this.requestedResults = this.session.diplomacyResultCount();
        this.showResult(action, countryIndex, DiplomacyPanel.RESULT_SENT);
        this.session.channel().send(new DiplomaticActionCommand(action, this.session.uiCatalog().catalog().countries().entityId(countryIndex)));
        this.diplomacyWatch.invalidate();
    }

    @Override
    public void onWarActionClicked(int warAction) {
        DiplomacyDetails details = this.diplomacyWatch.response();
        int countryIndex = details != null ? details.selectedIndex() : -1;
        if (countryIndex < 0) {
            return;
        }
        long countryId = this.session.uiCatalog().catalog().countries().entityId(countryIndex);
        GameCommand command = switch (warAction) {
            case DiplomacyDetails.WAR_DECLARE_CEDE_CORES -> new DeclareWarCommand(countryId, WarGoal.CEDE_CORES, 0L);
            case DiplomacyDetails.WAR_DECLARE_PROTECTORATE -> new DeclareWarCommand(countryId, WarGoal.PROTECTORATE, 0L);
            case DiplomacyDetails.WAR_DECLARE_LIBERATE -> new DeclareWarCommand(countryId, WarGoal.LIBERATE, countryId);
            case DiplomacyDetails.WAR_WHITE_PEACE -> new OfferPeaceCommand(details.warId(), null, 0L);
            case DiplomacyDetails.WAR_ARMISTICE -> new OfferPeaceCommand(details.warId(), WarGoal.ARMISTICE, 0L);
            default -> new OfferPeaceCommand(details.warId(), WarGoal.values()[details.warGoal()], details.warSubjectId());
        };
        this.requestedAction = null;
        CharArray text = this.resultText;
        text.clear();
        text.append(this.uiContext.getLocalisation().getOrDefault("DIP_RESULT_SENT", "DIP_RESULT_SENT")).append(' ').append(this.diplomacyPanel.warActionLabel(warAction))
            .append(" - ").append(this.session.uiCatalog().countryName(countryIndex));
        this.diplomacyPanel.setResult(text, DiplomacyPanel.RESULT_SENT);
        this.session.channel().send(command);
        this.diplomacyWatch.invalidate();
    }

    @Override
    public void dispose() {
    }
}
