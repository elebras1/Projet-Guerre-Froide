package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.Truce;
import com.populaire.projetguerrefroide.component.TruceMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.TRUCE_MONTHS;

public class WarExitSystem {
    private static final int ENTRY_SIZE = 4;

    private final EcsConstants ecsConstants;
    private final LongList participations = new LongList();
    private final LongList endedWars = new LongList();

    public WarExitSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("WarExitSystem")
            .kind(phaseId)
            .with(Country.class)
            .run(this::exit);
    }

    private void exit(Iter iter) {
        World world = iter.stage();
        boolean active = world.count(PeaceTreaty.class) > 0 || world.count(this.ecsConstants.warWithdrawal(), Flecs.Wildcard) > 0;
        this.participations.clear();
        this.endedWars.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            for (int i = 0; i < iter.count(); i++) {
                long countryId = iter.entity(i);
                for (int w = 0; ; w++) {
                    long warId = WarUtils.war(world, this.ecsConstants, countryId, w);
                    if (warId == 0) {
                        break;
                    }
                    boolean ended = world.obtainEntityView(warId).has(PeaceTreaty.class);
                    if (ended && !this.endedWars.contains(warId)) {
                        this.endedWars.add(warId);
                    }
                    int side = WarUtils.side(world, this.ecsConstants, countryId, warId);
                    this.participations.add(countryId);
                    this.participations.add(warId);
                    this.participations.add(side);
                    this.participations.add(ended || this.withdrawing(world, countryId, warId, side) ? 1L : 0L);
                }
            }
        }
        if (!active) {
            return;
        }
        int truceEnd = PoliticsUtils.addMonths(PoliticsUtils.today(world, this.ecsConstants), TRUCE_MONTHS);
        for (int p = 0; p < this.participations.size(); p += ENTRY_SIZE) {
            if (this.participations.get(p + 3) == 0L) {
                continue;
            }
            long countryId = this.participations.get(p);
            long warId = this.participations.get(p + 1);
            int side = (int) this.participations.get(p + 2);
            for (int q = 0; q < this.participations.size(); q += ENTRY_SIZE) {
                if (this.participations.get(q + 1) == warId && this.participations.get(q + 2) == WarUtils.opposite(side)) {
                    truce(world, countryId, this.participations.get(q), truceEnd);
                }
            }
            world.obtainEntity(countryId).remove(WarUtils.relation(this.ecsConstants, side), warId).remove(this.ecsConstants.warWithdrawal(), warId);
        }
        for (int w = 0; w < this.endedWars.size(); w++) {
            world.obtainEntityView(this.endedWars.get(w)).destruct();
        }
    }

    private boolean withdrawing(World world, long countryId, long warId, int side) {
        if (world.obtainEntityView(countryId).has(this.ecsConstants.warWithdrawal(), warId)) {
            return true;
        }
        long overlordId = DiplomacyUtils.overlord(world, this.ecsConstants, countryId);
        return overlordId != 0 && WarUtils.side(world, this.ecsConstants, overlordId, warId) == side && this.withdrawing(world, overlordId, warId, side);
    }

    private static void truce(World world, long countryId, long otherId, int endDay) {
        world.obtainEntityView(countryId).<TruceMutView>ensure(Truce.class, otherId).endDay(endDay);
        world.obtainEntityView(otherId).<TruceMutView>ensure(Truce.class, countryId).endDay(endDay);
    }
}
