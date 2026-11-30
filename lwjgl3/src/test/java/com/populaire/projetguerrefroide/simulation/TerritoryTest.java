package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import io.github.elebras1.flecs.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TerritoryTest {
    private World ecsWorld;
    private EcsConstants ecsConstants;
    private EconomyPipelines economyPipelines;

    private void load() {
        TestGdxFiles.install();
        this.ecsWorld = new World();
        ComponentRegistry.register(this.ecsWorld);
        SimulationContext simulationContext = new SimulationContext(this.ecsWorld);
        this.economyPipelines = new EconomyPipelines(simulationContext);
        this.ecsConstants = simulationContext.getEcsConstants();
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        this.economyPipelines.initialize();
        for (int day = 0; day < 5; day++) {
            this.economyPipelines.advanceDay();
        }
    }

    @AfterEach
    public void closeWorld() {
        this.ecsWorld.close();
    }

    @Test
    public void theOwnerRetakesAProvinceHeldByRebels() {
        this.load();
        long idc = this.ecsWorld.lookup("IDC");
        long saigonId = this.ecsWorld.lookup("12225");
        assertEquals(this.ecsConstants.rebels(), this.ecsWorld.obtainEntityView(saigonId).<ProvinceView>getView(Province.class).controllerId());
        for (int day = 0; day < 120 && this.ecsWorld.obtainEntityView(saigonId).<ProvinceView>getView(Province.class).controllerId() != idc; day++) {
            this.economyPipelines.advanceDay();
        }
        assertEquals(idc, this.ecsWorld.obtainEntityView(saigonId).<ProvinceView>getView(Province.class).controllerId());
    }
}
