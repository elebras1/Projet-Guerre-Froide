package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.catalog.LawTable;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.PoliticsDetails;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.LAW_GROUP_COUNT;

public final class PoliticsDetailsHandler extends RequestHandler<PoliticsDetails> {
    private final long[] lawIds = new long[LAW_GROUP_COUNT];
    private final long[] lawGroupIds = new long[LAW_GROUP_COUNT];
    private final float[] weights = new float[IDEOLOGY_COUNT];

    public PoliticsDetailsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
    }

    @Override
    protected boolean fill(RequestParams params, PoliticsDetails response) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0) {
            return false;
        }
        EntityView country = this.ecsWorld.obtainEntityView(countryId);
        CountryView countryData = country.getView(Country.class);
        CountryPoliticsView politics = country.getView(CountryPolitics.class);
        long headOfStateId = countryData.headOfStateId();
        long headOfGovernmentId = countryData.headOfGovernmentId();
        response.set(this.countryIndex(countryId), this.catalog.governments().indexOf(countryData.governmentId()), this.catalog.ideologies().indexOf(countryData.ideologyId()),
            this.ministerIndex(headOfStateId), this.ministerIdeologyIndex(headOfStateId), this.ministerIndex(headOfGovernmentId), this.ministerIdeologyIndex(headOfGovernmentId));
        country = this.ecsWorld.obtainEntityView(countryId);
        countryData = country.getView(Country.class);
        politics = country.getView(CountryPolitics.class);
        int ideologyCount = this.catalog.ideologies().size();
        response.setIdeologyCount(ideologyCount);
        boolean measured = politics.politicalWeightSum() > 0d;
        for (int i = 0; i < ideologyCount; i++) {
            response.setIdeology(i, politics.popularity(i), politics.voteIntentions(i), politics.lastVotes(i));
            this.weights[i] = measured ? politics.voteIntentions(i) : politics.popularity(i);
        }
        float electorateShare = measured && politics.populationSum() > 0d ? (float) (politics.politicalWeightSum() / politics.populationSum()) : -1f;
        long politicalPowerLawId = politics.politicalPowerLawId();
        response.setSituation(politics.nationalUnity(), politics.militancy(), politics.consciousness(), politicalPowerLawId == 0 ? -1 : this.catalog.laws().indexOf(politicalPowerLawId), electorateShare);
        response.setElections(politics.lastElectionDay(), politics.nextElectionDay(), politics.electionTerm());
        long enactingLawId = politics.enactingLawId();
        int enactingLawIndex = enactingLawId == 0 ? -1 : this.catalog.laws().indexOf(enactingLawId);
        response.setEnactment(enactingLawIndex, politics.enactmentEndDay(), this.support(enactingLawIndex, 1f), this.support(enactingLawIndex, -1f));
        long lastEnactedLawId = politics.lastEnactedLawId();
        response.setLastEnactment(lastEnactedLawId == 0 ? -1 : this.catalog.laws().indexOf(lastEnactedLawId), politics.lastEnactmentPassed(), politics.lastEnactmentDay(), politics.lastEnactmentSupport());
        response.setLawGroupCount(LAW_GROUP_COUNT);
        for (int l = 0; l < LAW_GROUP_COUNT; l++) {
            long lawId = countryData.activeLawIds(l);
            response.setActiveLaw(l, lawId == 0 ? -1 : this.catalog.laws().indexOf(lawId));
        }

        int selectedGroup = params.index();
        if (selectedGroup < 0 || selectedGroup >= LAW_GROUP_COUNT) {
            selectedGroup = enactingLawIndex >= 0 ? this.catalog.lawGroupIndex(enactingLawIndex) : 0;
        }
        response.clearGroupLaws(selectedGroup);
        for (int g = 0; g < LAW_GROUP_COUNT; g++) {
            this.lawGroupIds[g] = this.catalog.lawGroups().entityId(g);
        }
        LawTable lawTable = this.catalog.lawTable();
        for (int lawIndex = 0; lawIndex < this.catalog.laws().size(); lawIndex++) {
            if (lawTable.groupIndex(lawIndex) != selectedGroup) {
                continue;
            }
            long lawId = this.catalog.laws().entityId(lawIndex);
            country = this.ecsWorld.obtainEntityView(countryId);
            countryData = country.getView(Country.class);
            LawView law = this.ecsWorld.obtainEntityView(lawId).getView(Law.class);
            int missingRequirements = 0;
            for (int r = 0; r < law.requiredTechnologyIndexesLength(); r++) {
                int technologyIndex = law.requiredTechnologyIndexes(r);
                if (technologyIndex >= 0 && !country.<CountryTechnologyView>getView(CountryTechnology.class).acquired(technologyIndex)) {
                    missingRequirements |= 1 << r;
                }
            }
            for (int l = 0; l < LAW_GROUP_COUNT; l++) {
                this.lawIds[l] = countryData.activeLawIds(l);
            }
            this.lawIds[selectedGroup] = lawId;
            int governmentIndex = -1;
            int lawState;
            boolean incompatible = false;
            if (countryData.activeLawIds(selectedGroup) == lawId) {
                lawState = PoliticsDetails.LAW_ACTIVE;
            } else if (enactingLawId == lawId) {
                lawState = PoliticsDetails.LAW_ENACTING;
            } else if (missingRequirements != 0) {
                lawState = PoliticsDetails.LAW_MISSING_TECHNOLOGY;
            } else {
                long governmentId = PoliticsUtils.compatibleGovernment(this.ecsWorld, this.ecsConstants, countryData.governmentId(), countryData.ideologyId(), this.lawIds);
                if (governmentId == 0) {
                    lawState = PoliticsDetails.LAW_INCOMPATIBLE;
                    incompatible = true;
                } else {
                    lawState = enactingLawId != 0 ? PoliticsDetails.LAW_BUSY : PoliticsDetails.LAW_ENACTABLE;
                    governmentIndex = this.catalog.governments().indexOf(governmentId);
                }
            }
            int position = response.addGroupLaw(lawIndex, lawState, governmentIndex, this.support(lawIndex, 1f), this.support(lawIndex, -1f), missingRequirements);
            if (incompatible) {
                this.explainIncompatibility(response, position, selectedGroup, lawId);
            }
        }
        return true;
    }

    private float support(int lawIndex, float side) {
        if (lawIndex < 0) {
            return 0f;
        }
        LawTable lawTable = this.catalog.lawTable();
        float total = 0f;
        for (int k = 0; k < this.catalog.ideologies().size(); k++) {
            if (lawTable.position(lawIndex, k) * side > 0f) {
                total += this.weights[k];
            }
        }
        return total;
    }

    private void explainIncompatibility(PoliticsDetails response, int position, int selectedGroup, long lawId) {
        int bestGovernment = -1;
        int bestConflicts = Integer.MAX_VALUE;
        for (int g = 0; g < this.ecsConstants.governmentCount(); g++) {
            GovernmentPolicyView government = this.ecsWorld.obtainEntityView(this.ecsConstants.governmentIds()[g]).getView(GovernmentPolicy.class);
            if (!PoliticsUtils.allows(government, this.lawGroupIds[selectedGroup], lawId)) {
                continue;
            }
            int conflicts = 0;
            for (int l = 0; l < LAW_GROUP_COUNT; l++) {
                if (l != selectedGroup && !PoliticsUtils.allows(government, this.lawGroupIds[l], this.lawIds[l])) {
                    conflicts++;
                }
            }
            if (conflicts < bestConflicts) {
                bestConflicts = conflicts;
                bestGovernment = g;
            }
        }
        if (bestGovernment < 0) {
            return;
        }
        long governmentId = this.ecsConstants.governmentIds()[bestGovernment];
        response.setGroupLawGovernment(position, this.catalog.governments().indexOf(governmentId));
        GovernmentPolicyView government = this.ecsWorld.obtainEntityView(governmentId).getView(GovernmentPolicy.class);
        for (int l = 0; l < LAW_GROUP_COUNT; l++) {
            if (l != selectedGroup && !PoliticsUtils.allows(government, this.lawGroupIds[l], this.lawIds[l])) {
                response.addConflict(position, this.catalog.laws().indexOf(this.lawIds[l]));
            }
        }
    }

    private int ministerIndex(long ministerId) {
        return ministerId == 0 ? -1 : this.catalog.ministers().indexOf(ministerId);
    }

    private int ministerIdeologyIndex(long ministerId) {
        if (ministerId == 0) {
            return -1;
        }
        return this.catalog.ideologies().indexOf(this.ecsWorld.obtainEntityView(ministerId).<MinisterView>getView(Minister.class).ideologyId());
    }
}
