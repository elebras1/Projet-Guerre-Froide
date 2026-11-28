package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record PendingEvent(long countryId, long eventId, long fromCountryId, int day, int deadlineDay, int defaultOption, boolean waiting, boolean resolved) {
}
