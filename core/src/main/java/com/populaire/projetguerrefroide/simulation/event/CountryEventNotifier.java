package com.populaire.projetguerrefroide.simulation.event;

import com.populaire.projetguerrefroide.component.EventSettings;
import com.populaire.projetguerrefroide.component.EventSettingsView;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import io.github.elebras1.flecs.World;

public final class CountryEventNotifier {
    private final EventRing events;
    private int notifiedEvents;
    private int notifiedNews;

    public CountryEventNotifier(EventRing events) {
        this.events = events;
    }

    public void check(World world, long eventSettingsId, long playerCountryId) {
        EventSettingsView settings = world.obtainEntityView(eventSettingsId).getView(EventSettings.class);
        if (settings.newsCount() != this.notifiedNews) {
            this.notifiedNews = settings.newsCount();
            this.events.publish(EventKind.WORLD_NEWS, settings.lastNewsEventId(), settings.lastNewsCountryId(), 0.0);
        }
        if (settings.playerEventCount() != this.notifiedEvents) {
            this.notifiedEvents = settings.playerEventCount();
            this.events.publish(EventKind.COUNTRY_EVENT, settings.lastPlayerEventId(), playerCountryId, 0.0);
        }
    }
}
