package com.populaire.projetguerrefroide.system.territory;

import com.populaire.projetguerrefroide.component.RegionArtisans;
import com.populaire.projetguerrefroide.component.RegionArtisansMutView;
import com.populaire.projetguerrefroide.component.RegionTransfer;
import com.populaire.projetguerrefroide.component.RegionTransferView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class RegionTerritorySystem {

    public RegionTerritorySystem(World ecsWorld, long phaseId) {
        ecsWorld.system("RegionTerritorySystem")
            .kind(phaseId)
            .with(RegionTransfer.class)
            .with(RegionArtisans.class)
            .iter(this::merge);
    }

    private void merge(Iter iter) {
        World world = iter.stage();
        Field<RegionTransfer> transferField = iter.field(RegionTransfer.class, 0);
        Field<RegionArtisans> artisansField = iter.field(RegionArtisans.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            RegionTransferView transfer = transferField.getMutView(i);
            RegionArtisansMutView artisans = artisansField.getMutView(i);
            RegionArtisansMutView target = world.obtainEntityView(transfer.regionInstanceId()).getMutView(RegionArtisans.class);
            target.treasury(target.treasury() + artisans.treasury());
            for (int c = 0; c < target.productionLength(); c++) {
                target.production(c, target.production(c) + artisans.production(c));
            }
            float shares = 0f;
            for (int c = 0; c < target.sharesLength(); c++) {
                shares += target.shares(c);
            }
            if (shares <= 0f) {
                for (int c = 0; c < target.sharesLength(); c++) {
                    target.shares(c, artisans.shares(c));
                    target.levels(c, artisans.levels(c));
                }
            }
            world.obtainEntityView(iter.entity(i)).destruct();
        }
    }
}
