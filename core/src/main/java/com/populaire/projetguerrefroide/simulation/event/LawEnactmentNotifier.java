package com.populaire.projetguerrefroide.simulation.event;

import com.populaire.projetguerrefroide.component.CountryPolitics;
import com.populaire.projetguerrefroide.component.CountryPoliticsView;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import io.github.elebras1.flecs.World;

public final class LawEnactmentNotifier {
    private final EventRing events;
    private long countryId;
    private int notifiedDay;

    public LawEnactmentNotifier(EventRing events) {
        this.events = events;
    }

    public void check(World world, long playerCountryId) {
        if (playerCountryId == 0) {
            return;
        }
        CountryPoliticsView politics = world.obtainEntityView(playerCountryId).getView(CountryPolitics.class);
        if (playerCountryId != this.countryId) {
            this.countryId = playerCountryId;
            this.notifiedDay = politics.lastEnactmentDay();
            return;
        }
        if (politics.lastEnactmentDay() == this.notifiedDay) {
            return;
        }
        this.notifiedDay = politics.lastEnactmentDay();
        this.events.publish(politics.lastEnactmentPassed() ? EventKind.LAW_ENACTED : EventKind.LAW_REJECTED, politics.lastEnactedLawId(), playerCountryId, politics.lastEnactmentSupport());
    }
}
