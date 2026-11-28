package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.system.event.EventRegistry;
import io.github.elebras1.flecs.World;

public class SimulationContext {
    private final World ecsWorld;
    private final EcsConstants ecsConstants;
    private final EventRegistry eventRegistry;

    public SimulationContext(World ecsWorld) {
        this.ecsWorld = ecsWorld;
        this.ecsConstants = new EcsConstants(ecsWorld);
        this.eventRegistry = new EventRegistry();
    }

    public World getEcsWorld() {
        return this.ecsWorld;
    }

    public EcsConstants getEcsConstants() {
        return this.ecsConstants;
    }

    public EventRegistry getEventRegistry() {
        return this.eventRegistry;
    }
}
