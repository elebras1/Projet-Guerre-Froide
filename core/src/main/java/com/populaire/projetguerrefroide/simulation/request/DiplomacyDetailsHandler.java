package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryDiplomacy;
import com.populaire.projetguerrefroide.component.CountryDiplomacyView;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.DiplomacyDetails;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.event.EventEngine;
import com.populaire.projetguerrefroide.system.event.EventRegistry;
import io.github.elebras1.flecs.EntityView;

import static com.populaire.projetguerrefroide.simulation.Constants.ACCEPTANCE_RELATION;
import static com.populaire.projetguerrefroide.simulation.Constants.ENGAGEMENT_NEUTRALITY_LIMIT;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_INFLUENCE;

public final class DiplomacyDetailsHandler extends RequestHandler<DiplomacyDetails> {
    private static final DiplomaticAction[] ACTIONS = DiplomaticAction.values();
    private final EventRegistry registry;

    public DiplomacyDetailsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header, EventEngine eventEngine) {
        super(simulationContext, state, header);
        this.registry = eventEngine.registry();
    }

    @Override
    protected boolean fill(RequestParams params, DiplomacyDetails response) {
        long playerId = this.state.playerCountryId();
        if (playerId == 0) {
            return false;
        }
        CountryDiplomacyView playerDiplomacy = this.ecsWorld.obtainEntityView(playerId).getView(CountryDiplomacy.class);
        response.setPlayer(this.countryIndex(playerId), playerDiplomacy.influence(), playerDiplomacy.neutrality(), MAX_INFLUENCE, ENGAGEMENT_NEUTRALITY_LIMIT, ACCEPTANCE_RELATION);
        int playerRegistryIndex = this.registry.countryIndex(playerId);
        int bestIndex = -1;
        int bestRelation = Integer.MIN_VALUE;
        int countryCount = this.catalog.countries().size();
        for (int c = 0; c < countryCount; c++) {
            long countryId = this.catalog.countries().entityId(c);
            if (countryId == playerId || !this.registry.exists(countryId)) {
                continue;
            }
            int relation = DiplomacyUtils.relation(this.ecsWorld, playerId, countryId);
            boolean sovereign = DiplomacyUtils.sovereign(this.ecsWorld, this.ecsConstants, countryId);
            int registryIndex = this.registry.countryIndex(countryId);
            boolean neighbour = playerRegistryIndex >= 0 && registryIndex >= 0 && this.registry.neighbours(playerRegistryIndex, registryIndex);
            response.addRow(c, relation, this.links(playerId, countryId), this.continentIndex(countryId), this.neutrality(countryId), neighbour, sovereign);
            int position = 0;
            long allyId = this.ecsWorld.obtainEntityView(countryId).target(this.ecsConstants.alliedWith(), position);
            while (allyId != 0) {
                response.addRowAlly(this.countryIndex(allyId));
                position++;
                allyId = this.ecsWorld.obtainEntityView(countryId).target(this.ecsConstants.alliedWith(), position);
            }
            if (sovereign && relation > bestRelation) {
                bestRelation = relation;
                bestIndex = c;
            }
        }

        int selected = params.index();
        if (selected < 0 || selected >= countryCount || !this.registry.exists(this.catalog.countries().entityId(selected))) {
            selected = bestIndex;
        }
        if (selected < 0) {
            response.setSelected(-1, -1, -1, 0, 0f, 0, -1, DiplomacyDetails.DEPENDENCY_NONE, 0, 0);
            return true;
        }
        long selectedId = this.catalog.countries().entityId(selected);
        CountryView country = this.ecsWorld.obtainEntityView(selectedId).getView(Country.class);
        long headOfStateId = country.headOfStateId();
        int ideologyIndex = this.catalog.ideologies().indexOf(country.ideologyId());
        long overlordId = DiplomacyUtils.overlord(this.ecsWorld, this.ecsConstants, selectedId);
        response.setSelected(selected, headOfStateId == 0 ? -1 : this.catalog.ministers().indexOf(headOfStateId), ideologyIndex,
            DiplomacyUtils.relation(this.ecsWorld, playerId, selectedId), this.neutrality(selectedId), this.links(playerId, selectedId),
            this.countryIndex(overlordId), this.dependency(selectedId, overlordId), this.subjectCount(selectedId), this.count(selectedId, this.ecsConstants.alliedWith()));
        for (DiplomaticAction action : ACTIONS) {
            response.setAction(action, DiplomacyUtils.refusal(this.ecsWorld, this.ecsConstants, playerId, selectedId, action).ordinal(),
                DiplomacyUtils.accepts(this.ecsWorld, selectedId, playerId, action), DiplomacyUtils.cost(action),
                DiplomacyUtils.relationChange(action, true), DiplomacyUtils.relationChange(action, false));
        }
        for (int c = 0; c < countryCount; c++) {
            long countryId = this.catalog.countries().entityId(c);
            if (countryId == selectedId || !this.registry.exists(countryId)) {
                continue;
            }
            int value = DiplomacyUtils.relation(this.ecsWorld, selectedId, countryId);
            if (value != 0) {
                response.addRelation(c, value);
            }
        }
        response.sortRelations();
        return true;
    }

    private int links(long playerId, long countryId) {
        int links = 0;
        if (DiplomacyUtils.allied(this.ecsWorld, this.ecsConstants, playerId, countryId)) {
            links |= DiplomacyDetails.LINK_ALLIED;
        }
        if (DiplomacyUtils.guarantees(this.ecsWorld, this.ecsConstants, playerId, countryId)) {
            links |= DiplomacyDetails.LINK_WE_GUARANTEE;
        }
        if (DiplomacyUtils.guarantees(this.ecsWorld, this.ecsConstants, countryId, playerId)) {
            links |= DiplomacyDetails.LINK_GUARANTEES_US;
        }
        if (DiplomacyUtils.hasMilitaryAccess(this.ecsWorld, this.ecsConstants, playerId, countryId)) {
            links |= DiplomacyDetails.LINK_OUR_ACCESS;
        }
        if (DiplomacyUtils.hasMilitaryAccess(this.ecsWorld, this.ecsConstants, countryId, playerId)) {
            links |= DiplomacyDetails.LINK_THEIR_ACCESS;
        }
        if (DiplomacyUtils.overlord(this.ecsWorld, this.ecsConstants, countryId) == playerId) {
            links |= DiplomacyDetails.LINK_OUR_SUBJECT;
        }
        if (DiplomacyUtils.overlord(this.ecsWorld, this.ecsConstants, playerId) == countryId) {
            links |= DiplomacyDetails.LINK_OUR_OVERLORD;
        }
        if (!DiplomacyUtils.recognises(this.ecsWorld, this.ecsConstants, playerId, countryId)) {
            links |= DiplomacyDetails.LINK_WE_DO_NOT_RECOGNISE;
        }
        if (!DiplomacyUtils.recognises(this.ecsWorld, this.ecsConstants, countryId, playerId)) {
            links |= DiplomacyDetails.LINK_THEY_DO_NOT_RECOGNISE;
        }
        return links;
    }

    private float neutrality(long countryId) {
        EntityView country = this.ecsWorld.obtainEntityView(countryId);
        return country.has(CountryDiplomacy.class) ? country.<CountryDiplomacyView>getView(CountryDiplomacy.class).neutrality() : 0f;
    }

    private int continentIndex(long countryId) {
        long capitalId = this.ecsWorld.obtainEntityView(countryId).<CountryView>getView(Country.class).capitalId();
        if (capitalId == 0 || !this.ecsWorld.obtainEntityView(capitalId).has(Province.class)) {
            return -1;
        }
        long continentId = this.ecsWorld.obtainEntityView(capitalId).<ProvinceView>getView(Province.class).continentId();
        return continentId == 0 ? -1 : this.catalog.continents().indexOf(continentId);
    }

    private int dependency(long countryId, long overlordId) {
        if (overlordId == 0) {
            return DiplomacyDetails.DEPENDENCY_NONE;
        }
        EntityView country = this.ecsWorld.obtainEntityView(countryId);
        if (country.has(this.ecsConstants.isColonyOf(), overlordId)) {
            return DiplomacyDetails.DEPENDENCY_COLONY;
        }
        return country.has(this.ecsConstants.isMandateOf(), overlordId) ? DiplomacyDetails.DEPENDENCY_MANDATE : DiplomacyDetails.DEPENDENCY_PROTECTORATE;
    }

    private int subjectCount(long countryId) {
        return this.count(countryId, this.ecsConstants.colonizes()) + this.count(countryId, this.ecsConstants.mandates())
            + this.count(countryId, this.ecsConstants.isPuppetMasterOf());
    }

    private int count(long countryId, long relation) {
        int count = 0;
        while (this.ecsWorld.obtainEntityView(countryId).target(relation, count) != 0) {
            count++;
        }
        return count;
    }
}
