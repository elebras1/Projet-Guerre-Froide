package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.protocol.command.AnswerPeaceCommand;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.view.dialog.DefaultConfirm;
import com.populaire.projetguerrefroide.ui.view.dialog.PopupListener;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class PeaceOfferPresenter implements Presenter, PopupListener {
    private static final WarGoal[] GOALS = WarGoal.values();
    private final GameSession session;
    private final UiContext uiContext;
    private final CharArray text = new CharArray(160);
    private UiBuilder ui;
    private UiWindow layer;
    private DefaultConfirm confirm;
    private long offerId;

    public PeaceOfferPresenter(GameSession session, UiContext uiContext) {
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
        ObjectList<GameSession.WarNews> offers = this.session.pendingPeaceOffers();
        if (this.confirm != null || offers.isEmpty()) {
            return;
        }
        this.show(offers.removeAt(0));
    }

    private void show(GameSession.WarNews offer) {
        UiCatalog catalog = this.session.uiCatalog();
        int countryIndex = catalog.catalog().countries().indexOf(offer.countryId());
        int playerIndex = this.session.uiState().playerCountry();
        WarGoal goal = GOALS[(int) offer.value()];
        CharArray text = this.text;
        text.clear();
        text.append(catalog.countryName(countryIndex)).append(" : ");
        text.append(this.ui.localise(goal == WarGoal.STATUS_QUO ? "war_white_peace" : "war_goal_" + goal.name().toLowerCase()));
        this.offerId = offer.entityId();
        this.confirm = new DefaultConfirm(this.ui, "peace_offered", "", catalog.flag(countryIndex), catalog.flag(playerIndex), this);
        this.confirm.setDescription(text);
        this.confirm.setPosition((this.layer.getWidth() - this.confirm.getWidth()) / 2f, (this.layer.getHeight() - this.confirm.getHeight()) / 2f);
        this.layer.addActor(this.confirm);
        this.layer.setVisible(true);
        this.layer.toFront();
    }

    private void answer(boolean accept) {
        this.session.channel().send(new AnswerPeaceCommand(this.offerId, accept));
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
