package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.protocol.command.AnswerPeaceCommand;
import com.populaire.projetguerrefroide.protocol.command.OfferPeaceCommand;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.WarDetails;
import com.populaire.projetguerrefroide.screen.GameFlowHandler;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.LocaleUtils;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.dialog.DefaultConfirm;
import com.populaire.projetguerrefroide.ui.view.dialog.PopupListener;
import com.populaire.projetguerrefroide.ui.view.war.WarPanel;
import com.populaire.projetguerrefroide.ui.view.war.WarPanelListener;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class WarPresenter extends RequestingPresenter implements WarPanelListener, PopupListener {
    private static final long NO_WAR = 0L;
    private final UiContext uiContext;
    private final GameFlowHandler gameFlowHandler;
    private final TextFormat textFormat;
    private final DateText dateText;
    private final CharArray text = new CharArray(256);
    private final CharArray date = new CharArray(32);
    private UiBuilder ui;
    private UiWindow layer;
    private WarPanel warPanel;
    private DefaultConfirm capitulationAlert;
    private RequestWatch<WarDetails> warWatch;
    private long openWar;
    private long threatenedWar;

    public WarPresenter(GameSession session, UiContext uiContext, GameFlowHandler gameFlowHandler, TextFormat textFormat) {
        super(session);
        this.uiContext = uiContext;
        this.gameFlowHandler = gameFlowHandler;
        this.textFormat = textFormat;
        this.dateText = new DateText(uiContext.getLocalisation().get("DATE_FORMAT"), LocaleUtils.getLocale(uiContext.getSettings().getLanguage()));
    }

    @Override
    public void initialize(Stage stage) {
        this.ui = new UiBuilder(this.uiContext);
        this.layer = new UiWindow(this.ui);
        this.layer.setSize(stage.getWidth(), stage.getHeight());
        this.warPanel = this.ui.add(this.layer, new WarPanel(this.ui, this.session.uiCatalog(), this.textFormat, this.dateText, this), -218f, -282f, UiAnchor.CENTER);
        this.warPanel.setVisible(false);
        stage.addActor(this.layer);
        this.warWatch = this.watch(RequestKind.WAR_DETAILS, new WarDetails(), new WarDetails(),
            () -> this.openWar != NO_WAR, params -> params.id(this.openWar), RequestWatch.Staleness.EVERY_REVISION, this::applyWar);
    }

    public void open(long warId) {
        this.openWar = warId;
        this.warWatch.invalidate();
    }

    @Override
    protected void afterRequests(float delta) {
        ObjectList<GameSession.WarNews> alerts = this.session.pendingWarAlerts();
        if (alerts.isEmpty() || this.capitulationAlert != null) {
            return;
        }
        GameSession.WarNews alert = alerts.get(0);
        if (alert.kind() == EventKind.CAPITULATION_NEAR) {
            this.showCapitulation(alert);
        } else if (this.openWar == NO_WAR || this.openWar == alert.entityId()) {
            this.open(alert.entityId());
        } else {
            return;
        }
        alerts.removeAt(0);
    }

    private void applyWar(WarDetails war) {
        if (!war.found()) {
            this.onCloseWarClicked();
            return;
        }
        this.warPanel.setData(war);
        if (!this.warPanel.isVisible()) {
            this.warPanel.setVisible(true);
            this.layer.toFront();
        }
    }

    private void showCapitulation(GameSession.WarNews alert) {
        UiCatalog catalog = this.session.uiCatalog();
        int playerIndex = this.session.uiState().playerCountry();
        this.threatenedWar = alert.entityId();
        CharArray text = this.text;
        text.clear();
        text.append(this.ui.localise("capitulation_near_desc")).append(' ').append(this.dateText.format(this.date, (long) alert.value()));
        this.capitulationAlert = new DefaultConfirm(this.ui, "capitulation_near", "", catalog.flag(playerIndex), catalog.flag(playerIndex), this);
        this.capitulationAlert.setDescription(text);
        this.capitulationAlert.setPosition((this.layer.getWidth() - this.capitulationAlert.getWidth()) / 2f, (this.layer.getHeight() - this.capitulationAlert.getHeight()) / 2f);
        this.layer.addActor(this.capitulationAlert);
        this.layer.toFront();
        this.gameFlowHandler.stopTime();
    }

    private void closeCapitulation() {
        this.capitulationAlert.remove();
        this.capitulationAlert = null;
    }

    @Override
    public void onOkClicked() {
        this.closeCapitulation();
        this.open(this.threatenedWar);
    }

    @Override
    public void onCancelClicked() {
        this.closeCapitulation();
    }

    @Override
    public void onOfferPeaceClicked(long warId, WarGoal term) {
        this.session.channel().send(new OfferPeaceCommand(warId, term));
        this.warWatch.invalidate();
    }

    @Override
    public void onAnswerPeaceClicked(long offerId, boolean accept) {
        this.session.channel().send(new AnswerPeaceCommand(offerId, accept));
        this.warWatch.invalidate();
    }

    @Override
    public void onCloseWarClicked() {
        this.openWar = NO_WAR;
        this.warPanel.setVisible(false);
        this.gameFlowHandler.hideTooltip();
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
