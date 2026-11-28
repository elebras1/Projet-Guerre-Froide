package com.populaire.projetguerrefroide.system.event;

import com.populaire.projetguerrefroide.component.EventSettings;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class EventSystem {
    private final EventEngine engine;

    public EventSystem(World ecsWorld, EventEngine engine, long phaseId) {
        this.engine = engine;
        ecsWorld.system("EventSystem")
            .kind(phaseId)
            .immediate()
            .with(EventSettings.class)
            .iter(this::run);
    }

    private void run(Iter iter) {
        this.engine.runDay();
    }
}
