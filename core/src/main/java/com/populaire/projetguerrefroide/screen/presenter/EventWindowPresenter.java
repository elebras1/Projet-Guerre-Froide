package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.catalog.EventTable;
import com.populaire.projetguerrefroide.protocol.command.ChooseEventOptionCommand;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.CountryEvents;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.LocaleUtils;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.event.EventWindow;
import com.populaire.projetguerrefroide.ui.view.event.EventWindowListener;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;

public class EventWindowPresenter extends RequestingPresenter implements EventWindowListener {
    private static final String FROM_COUNTRY = "$FROMCOUNTRY$";
    private static final String COUNTRY = "$COUNTRY$";
    private final UiContext uiContext;
    private final StringBuilder note = new StringBuilder();
    private final CharArray date = new CharArray();
    private DateText dateText;
    private Skin pictures;
    private EventWindow eventWindow;
    private RequestWatch<CountryEvents> eventsWatch;
    private long shownPendingId;

    public EventWindowPresenter(GameSession session, UiContext uiContext) {
        super(session);
        this.uiContext = uiContext;
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        String language = this.uiContext.getSettings().getLanguage();
        this.dateText = new DateText(this.uiContext.getLocalisation().get("DATE_FORMAT"), LocaleUtils.getLocale(language));
        this.pictures = ui.skin(Skins.EVENTS);
        this.eventWindow = new EventWindow(ui, this);
        this.eventWindow.setPosition((stage.getWidth() - this.eventWindow.getWidth()) / 2f, (stage.getHeight() - this.eventWindow.getHeight()) / 2f);
        this.eventWindow.setVisible(false);
        stage.addActor(this.eventWindow);
        this.eventsWatch = this.watch(RequestKind.COUNTRY_EVENTS, new CountryEvents(), new CountryEvents(),
            () -> true, params -> {
            }, RequestWatch.Staleness.EVERY_REVISION, this::applyEvents);
    }

    private void applyEvents(CountryEvents events) {
        if (!events.found() || events.pendingCount() == 0) {
            this.shownPendingId = 0;
            this.hide();
            return;
        }
        for (int p = 0; p < events.pendingCount(); p++) {
            if (events.pendingId(p) == this.shownPendingId) {
                return;
            }
        }
        this.shownPendingId = events.pendingId(0);
        UiCatalog catalog = this.session.uiCatalog();
        EventTable table = catalog.catalog().events();
        int event = events.eventIndex(0);
        String player = catalog.localized(catalog.catalog().countries().nameId(this.session.uiState().playerCountry()));
        int from = events.fromCountryIndex(0);
        String sender = from >= 0 ? catalog.localized(catalog.catalog().countries().nameId(from)) : player;
        String description = this.text(table.description(event)).replace(FROM_COUNTRY, sender).replace(COUNTRY, player);
        int optionCount = Math.min(table.optionCount(event), EventWindow.MAX_OPTIONS);
        int defaultOption = events.defaultOption(0);
        String deadline;
        if (events.resolved(0)) {
            deadline = this.text("EVENT_INFORMATION");
        } else {
            this.date.clear();
            deadline = this.text("EVENT_DEADLINE") + " " + this.dateText.format(this.date, events.deadline(0)) + " : "
                + this.text(table.optionName(event, defaultOption));
        }
        this.eventWindow.show(this.text(table.title(event)), this.pictures.getDrawable(table.picture(event)), description, deadline, optionCount);
        for (int o = 0; o < optionCount; o++) {
            this.note.setLength(0);
            if (o == defaultOption && !events.resolved(0)) {
                this.note.append(this.text("EVENT_DEFAULT_OPTION"));
            }
            if (table.optionHistorical(event, o)) {
                if (!this.note.isEmpty()) {
                    this.note.append(" · ");
                }
                this.note.append(this.text("EVENT_OPTION_HISTORICAL"));
            }
            int pending = table.optionPendingEffects(event, o);
            if (pending > 0) {
                if (!this.note.isEmpty()) {
                    this.note.append(" · ");
                }
                this.note.append(this.text("EVENT_NOT_SIMULATED")).append(' ').append(pending);
            }
            this.eventWindow.setOption(o, this.text(table.optionName(event, o)), this.note.toString());
        }
        this.eventWindow.setTouchable(Touchable.enabled);
        this.eventWindow.setVisible(true);
    }

    private String text(String key) {
        return this.uiContext.getLocalisation().getOrDefault(key, key);
    }

    private void hide() {
        this.eventWindow.setTouchable(Touchable.disabled);
        this.eventWindow.setVisible(false);
    }

    @Override
    public void onEventOptionClicked(int option) {
        this.session.channel().send(new ChooseEventOptionCommand(this.shownPendingId, option));
        this.shownPendingId = 0;
        this.uiContext.getAudioContext().playClick();
        this.hide();
        this.eventsWatch.invalidate();
    }

    @Override
    protected void afterRequests(float delta) {
        if (this.session.takeCountryEventsReceived()) {
            this.eventsWatch.invalidate();
        }
    }

    @Override
    public void dispose() {
    }
}
