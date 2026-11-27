package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;

public class ElectionSystem {
    private final EcsConstants ecsConstants;
    private final MinisterSearch ministerSearch;

    public ElectionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.ministerSearch = new MinisterSearch(ecsWorld);
        ecsWorld.system("ElectionSystem")
            .kind(phaseId)
            .with(Country.class)
            .with(CountryPolitics.class)
            .iter(this::elect);
    }

    private void elect(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        Field<Country> countryField = iter.field(Country.class, 0);
        Field<CountryPolitics> politicsField = iter.field(CountryPolitics.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            CountryPoliticsMutView politics = politicsField.getMutView(i);
            if (politics.nextElectionDay() == 0 || today < politics.nextElectionDay() || politics.politicalWeightSum() <= 0d) {
                continue;
            }
            CountryMutView country = countryField.getMutView(i);
            EntityView government = world.obtainEntityView(country.governmentId());
            ElectoralMechanismView mechanism = government.getView(ElectoralMechanism.class);
            int winner = 0;
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                politics.lastVotes(k, politics.voteIntentions(k));
                if (politics.voteIntentions(k) > politics.voteIntentions(winner)) {
                    winner = k;
                }
            }
            politics.lastElectionDay(today);
            politics.nextElectionDay(PoliticsUtils.addMonths(today, politics.electionTerm()));
            long winnerId = this.ecsConstants.ideologyIds()[winner];
            if (winnerId == country.ideologyId()) {
                continue;
            }
            country.ideologyId(winnerId);
            long excludedId = mechanism.headOfState() ? (mechanism.headOfGovernment() ? 0 : country.headOfGovernmentId()) : country.headOfStateId();
            long leaderId = this.ministerSearch.availableMinister(iter.entity(i), winnerId, today, excludedId);
            if (mechanism.headOfGovernment()) {
                country.headOfGovernmentId(leaderId);
            }
            if (mechanism.headOfState()) {
                country.headOfStateId(leaderId);
            }
        }
    }
}
