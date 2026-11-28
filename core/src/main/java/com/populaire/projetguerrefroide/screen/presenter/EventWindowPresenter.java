package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.ObjectList;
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
    private static final float CASCADE_STEP = 24f;
    private final UiContext uiContext;
    private final StringBuilder note = new StringBuilder();
    private final CharArray date = new CharArray();
    private final ObjectList<EventWindow> windows = new ObjectList<>();
    private final LongList shownPendingIds = new LongList();
    private final LongList answeredPendingIds = new LongList();
    private UiBuilder ui;
    private Stage stage;
    private DateText dateText;
    private Skin pictures;
    private RequestWatch<CountryEvents> eventsWatch;

    public EventWindowPresenter(GameSession session, UiContext uiContext) {
        super(session);
        this.uiContext = uiContext;
    }

    @Override
    public void initialize(Stage stage) {
        this.ui = new UiBuilder(this.uiContext);
        this.stage = stage;
        String language = this.uiContext.getSettings().getLanguage();
        this.dateText = new DateText(this.uiContext.getLocalisation().get("DATE_FORMAT"), LocaleUtils.getLocale(language));
        this.pictures = this.ui.skin(Skins.EVENTS);
        this.eventsWatch = this.watch(RequestKind.COUNTRY_EVENTS, new CountryEvents(), new CountryEvents(),
            () -> true, params -> {
            }, RequestWatch.Staleness.EVERY_REVISION, this::applyEvents);
    }

    private void applyEvents(CountryEvents events) {
        int count = events.found() ? events.pendingCount() : 0;
        for (int w = 0; w < this.windows.size(); w++) {
            long pendingId = this.shownPendingIds.get(w);
            if (pendingId != 0 && !this.listed(events, count, pendingId)) {
                this.close(w);
            }
        }
        for (int a = this.answeredPendingIds.size() - 1; a >= 0; a--) {
            if (!this.listed(events, count, this.answeredPendingIds.get(a))) {
                this.answeredPendingIds.removeAt(a);
            }
        }
        int next;
        do {
            next = -1;
            for (int p = 0; p < count; p++) {
                long pendingId = events.pendingId(p);
                if (!this.shownPendingIds.contains(pendingId) && !this.answeredPendingIds.contains(pendingId)
                    && (next < 0 || events.day(p) < events.day(next))) {
                    next = p;
                }
            }
            if (next >= 0) {
                this.open(events, next);
            }
        } while (next >= 0);
    }

    private boolean listed(CountryEvents events, int count, long pendingId) {
        for (int p = 0; p < count; p++) {
            if (events.pendingId(p) == pendingId) {
                return true;
            }
        }
        return false;
    }

    private void open(CountryEvents events, int position) {
        int slot = this.shownPendingIds.indexOf(0L);
        if (slot < 0) {
            slot = this.windows.size();
            EventWindow created = new EventWindow(this.ui, this);
            this.stage.addActor(created);
            this.windows.add(created);
            this.shownPendingIds.add(0L);
        }
        EventWindow window = this.windows.get(slot);
        UiCatalog catalog = this.session.uiCatalog();
        EventTable table = catalog.catalog().events();
        int event = events.eventIndex(position);
        String player = catalog.localized(catalog.catalog().countries().nameId(this.session.uiState().playerCountry()));
        int from = events.fromCountryIndex(position);
        String sender = from >= 0 ? catalog.localized(catalog.catalog().countries().nameId(from)) : player;
        String description = this.text(table.description(event)).replace(FROM_COUNTRY, sender).replace(COUNTRY, player);
        int optionCount = Math.min(table.optionCount(event), EventWindow.MAX_OPTIONS);
        int defaultOption = events.defaultOption(position);
        boolean resolved = events.resolved(position);
        String deadline;
        if (resolved) {
            deadline = this.text("EVENT_INFORMATION");
        } else {
            this.date.clear();
            deadline = this.text("EVENT_DEADLINE") + " " + this.dateText.format(this.date, events.deadline(position)) + " : "
                + this.text(table.optionName(event, defaultOption));
        }
        window.show(this.text(table.title(event)), this.pictures.getDrawable(table.picture(event)), description, deadline, optionCount);
        for (int o = 0; o < optionCount; o++) {
            this.note.setLength(0);
            if (o == defaultOption && !resolved) {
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
            window.setOption(o, this.text(table.optionName(event, o)), this.note.toString());
        }
        this.shownPendingIds.set(slot, events.pendingId(position));
        float offset = slot * CASCADE_STEP;
        window.setPosition((this.stage.getWidth() - window.getWidth()) / 2f + offset, (this.stage.getHeight() - window.getHeight()) / 2f - offset);
        window.setTouchable(Touchable.enabled);
        window.setVisible(true);
        window.toFront();
    }

    private String text(String key) {
        return this.uiContext.getLocalisation().getOrDefault(key, key);
    }

    private void close(int slot) {
        this.shownPendingIds.set(slot, 0L);
        EventWindow window = this.windows.get(slot);
        window.setTouchable(Touchable.disabled);
        window.setVisible(false);
    }

    @Override
    public void onEventOptionClicked(EventWindow window, int option) {
        int slot = this.windows.indexOf(window);
        long pendingId = this.shownPendingIds.get(slot);
        this.session.channel().send(new ChooseEventOptionCommand(pendingId, option));
        this.answeredPendingIds.add(pendingId);
        this.close(slot);
        this.uiContext.getAudioContext().playClick();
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
