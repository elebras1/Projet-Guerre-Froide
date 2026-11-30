package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.CountryRebellion;
import com.populaire.projetguerrefroide.component.CountryRebellionMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class CountryRebellionSystem {
    private final EcsConstants ecsConstants;

    public CountryRebellionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CountryRebellionSystem")
            .kind(phaseId)
            .with(Province.class)
            .iter(this::count);
    }

    private void count(Iter iter) {
        World world = iter.stage();
        if (PoliticsUtils.today(world, this.ecsConstants) % MILITARY_AI_DAYS != 0) {
            return;
        }
        long rebels = this.ecsConstants.rebels();
        Field<Province> provinceField = iter.field(Province.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ProvinceMutView province = provinceField.getMutView(i);
            if (province.controllerId() != rebels) {
                continue;
            }
            for (long countryId = province.ownerId(); countryId != 0; countryId = DiplomacyUtils.overlord(world, this.ecsConstants, countryId)) {
                CountryRebellionMutView rebellion = world.obtainEntityView(countryId).getMutView(CountryRebellion.class);
                rebellion.provinces(rebellion.provinces() + 1);
                rebellion.regionId(province.regionId());
            }
        }
    }
}
