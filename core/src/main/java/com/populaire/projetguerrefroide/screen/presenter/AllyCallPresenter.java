package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.protocol.command.AnswerAllyCallCommand;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.view.dialog.DefaultConfirm;
import com.populaire.projetguerrefroide.ui.view.dialog.PopupListener;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class AllyCallPresenter implements Presenter, PopupListener {
    private final GameSession session;
    private final UiContext uiContext;
    private final CharArray text = new CharArray(160);
    private UiBuilder ui;
    private UiWindow layer;
    private DefaultConfirm confirm;
    private long callId;

    public AllyCallPresenter(GameSession session, UiContext uiContext) {
        this.session = session;
        this.uiContext = uiContext;
    }

    @Override
    public void initialize(Stage stage) {
        this.ui = new UiBuilder(this.uiContext);
        this.layer = new UiWindow(this.ui);
        this.layer.setSize(stage.getWidth(), stage.getHeight());
        this.layer.setVisible(false);
        stage.addActor(this.layer);
    }

    @Override
    public void update(float delta) {
        ObjectList<GameSession.WarNews> calls = this.session.pendingAllyCalls();
        if (this.confirm != null || calls.isEmpty()) {
            return;
        }
        this.show(calls.removeAt(0));
    }

    private void show(GameSession.WarNews call) {
        UiCatalog catalog = this.session.uiCatalog();
        int countryIndex = catalog.catalog().countries().indexOf(call.countryId());
        int playerIndex = this.session.uiState().playerCountry();
        int attackerIndex = catalog.catalog().countries().indexOf((long) call.value());
        CharArray text = this.text;
        text.clear();
        text.append(catalog.countryName(countryIndex)).append(' ').append(this.ui.localise("ally_called_against")).append(' ').append(catalog.countryName(attackerIndex));
        this.callId = call.entityId();
        this.confirm = new DefaultConfirm(this.ui, "ally_called", "", catalog.flag(countryIndex), catalog.flag(playerIndex), this);
        this.confirm.setDescription(text);
        this.confirm.setPosition((this.layer.getWidth() - this.confirm.getWidth()) / 2f, (this.layer.getHeight() - this.confirm.getHeight()) / 2f);
        this.layer.addActor(this.confirm);
        this.layer.setVisible(true);
        this.layer.toFront();
    }

    private void answer(boolean accept) {
        this.session.channel().send(new AnswerAllyCallCommand(this.callId, accept));
        this.confirm.remove();
        this.confirm = null;
        this.layer.setVisible(false);
    }

    @Override
    public void onOkClicked() {
        this.answer(true);
    }

    @Override
    public void onCancelClicked() {
        this.answer(false);
    }

    @Override
    public void dispose() {
    }
}
