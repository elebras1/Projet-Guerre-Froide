package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class LeaderSuccessionSystem {
    private final EcsConstants ecsConstants;
    private final MinisterSearch ministerSearch;

    public LeaderSuccessionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.ministerSearch = new MinisterSearch(ecsWorld);
        ecsWorld.system("LeaderSuccessionSystem")
            .kind(phaseId)
            .with(Country.class)
            .iter(this::succeed);
    }

    private void succeed(Iter iter) {
        World world = iter.stage();
        if (!PoliticsUtils.isPoliticsDay(world, this.ecsConstants)) {
            return;
        }
        int today = PoliticsUtils.today(world, this.ecsConstants);
        Field<Country> countryField = iter.field(Country.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            CountryMutView country = countryField.getMutView(i);
            long headOfStateId = country.headOfStateId();
            long headOfGovernmentId = country.headOfGovernmentId();
            long newHeadOfGovernmentId = this.successor(world, iter.entity(i), headOfGovernmentId, today, headOfStateId == headOfGovernmentId ? 0 : headOfStateId);
            if (newHeadOfGovernmentId != headOfGovernmentId) {
                country.headOfGovernmentId(newHeadOfGovernmentId);
            }
            if (headOfStateId == headOfGovernmentId) {
                country.headOfStateId(newHeadOfGovernmentId);
            } else {
                long newHeadOfStateId = this.successor(world, iter.entity(i), headOfStateId, today, newHeadOfGovernmentId);
                if (newHeadOfStateId != headOfStateId) {
                    country.headOfStateId(newHeadOfStateId);
                }
            }
        }
    }

    private long successor(World world, long countryId, long leaderId, int today, long excludedId) {
        if (leaderId == 0) {
            return 0;
        }
        MinisterView minister = world.obtainEntityView(leaderId).getView(Minister.class);
        if (minister.deathDate() > today) {
            return leaderId;
        }
        return this.ministerSearch.availableMinister(countryId, minister.ideologyId(), today, excludedId);
    }
}
