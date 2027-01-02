package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.FloatList;
import com.populaire.projetguerrefroide.component.SeaTheatre;
import com.populaire.projetguerrefroide.component.SeaTheatreView;
import com.populaire.projetguerrefroide.component.SeaZone;
import com.populaire.projetguerrefroide.component.SeaZoneView;
import com.populaire.projetguerrefroide.protocol.catalog.NamedTable;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.World;

final class SeaControl {
    private final EcsConstants ecsConstants;
    private final FloatList ownForces = new FloatList();
    private final FloatList enemyForces = new FloatList();
    private final FloatList ownCoverages = new FloatList();
    private final FloatList enemyCoverages = new FloatList();

    SeaControl(EcsConstants ecsConstants) {
        this.ecsConstants = ecsConstants;
    }

    void collect(World world, NamedTable seaZones, long countryId) {
        this.ownForces.clear();
        this.enemyForces.clear();
        this.ownCoverages.clear();
        this.enemyCoverages.clear();
        for (int zone = 0; zone < seaZones.size(); zone++) {
            this.ownForces.add(0f);
            this.enemyForces.add(0f);
            this.ownCoverages.add(0f);
            this.enemyCoverages.add(0f);
        }
        if (countryId == 0) {
            return;
        }
        for (int w = 0; ; w++) {
            long warId = WarUtils.war(world, this.ecsConstants, countryId, w);
            if (warId == 0) {
                return;
            }
            boolean attacker = WarUtils.side(world, this.ecsConstants, countryId, warId) == WarUtils.ATTACKER;
            for (int t = 0; ; t++) {
                long theatreId = world.obtainEntityView(warId).target(this.ecsConstants.warTheatre(), t);
                if (theatreId == 0) {
                    break;
                }
                SeaTheatreView theatre = world.obtainEntityView(theatreId).getView(SeaTheatre.class);
                int zone = seaZones.indexOf(theatre.zoneId());
                float area = world.obtainEntityView(theatre.zoneId()).<SeaZoneView>getView(SeaZone.class).area();
                float ownForce = attacker ? theatre.attackerForce() : theatre.defenderForce();
                float enemyForce = attacker ? theatre.defenderForce() : theatre.attackerForce();
                float ownCoverage = WarUtils.coverage(attacker ? theatre.attackerSweep() : theatre.defenderSweep(), area);
                float enemyCoverage = WarUtils.coverage(attacker ? theatre.defenderSweep() : theatre.attackerSweep(), area);
                this.ownForces.set(zone, Math.max(this.ownForces.get(zone), ownForce));
                this.enemyForces.set(zone, this.enemyForces.get(zone) + enemyForce);
                this.ownCoverages.set(zone, Math.max(this.ownCoverages.get(zone), ownCoverage));
                this.enemyCoverages.set(zone, Math.max(this.enemyCoverages.get(zone), enemyCoverage));
            }
        }
    }

    float ownForce(int zone) {
        return this.ownForces.get(zone);
    }

    float enemyForce(int zone) {
        return this.enemyForces.get(zone);
    }

    float ownCoverage(int zone) {
        return this.ownCoverages.get(zone);
    }

    float enemyCoverage(int zone) {
        return this.enemyCoverages.get(zone);
    }
}
