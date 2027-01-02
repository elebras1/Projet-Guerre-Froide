package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.FleetPatrol;
import com.populaire.projetguerrefroide.component.FleetPatrolMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.SeaTheatre;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class SeaTheatreBuildSystem {
    private static final int ENTRY_SIZE = 2;
    private final EcsConstants ecsConstants;
    private final LongList opened = new LongList();

    public SeaTheatreBuildSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("SeaTheatreBuildSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FleetPatrol.class)
            .with(ecsConstants.warTheatre(), Flecs.Wildcard).inoutStage(Flecs.Out)
            .write(SeaTheatre.class)
            .run(this::build);
    }

    private void build(Iter iter) {
        World world = iter.stage();
        this.opened.clear();
        while (iter.next()) {
            Field<Formation> formationField = iter.field(Formation.class, 0);
            Field<FleetPatrol> patrolField = iter.field(FleetPatrol.class, 1);
            for (int i = 0; i < iter.count(); i++) {
                long countryId = formationField.<FormationMutView>getMutView(i).countryId();
                long zoneId = patrolField.<FleetPatrolMutView>getMutView(i).zoneId();
                for (int w = 0; ; w++) {
                    long warId = WarUtils.war(world, this.ecsConstants, countryId, w);
                    if (warId == 0) {
                        break;
                    }
                    if (WarUtils.theatre(world, this.ecsConstants, warId, zoneId) == 0 && !this.opened(warId, zoneId)) {
                        this.open(world, warId, zoneId);
                    }
                }
            }
        }
    }

    private boolean opened(long warId, long zoneId) {
        for (int t = 0; t < this.opened.size(); t += ENTRY_SIZE) {
            if (this.opened.get(t) == warId && this.opened.get(t + 1) == zoneId) {
                return true;
            }
        }
        return false;
    }

    private void open(World world, long warId, long zoneId) {
        long theatreId = world.entity();
        world.obtainEntityView(theatreId).set(new SeaTheatre(warId, zoneId, 0, 0, 0f, 0f, 0f, 0f));
        world.obtainEntity(warId).add(this.ecsConstants.warTheatre(), theatreId);
        this.opened.add(warId);
        this.opened.add(zoneId);
    }
}
