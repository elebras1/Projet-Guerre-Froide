package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.component.CountryDiplomacy;
import com.populaire.projetguerrefroide.component.CountryDiplomacyView;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.DiplomacyDetails;
import com.populaire.projetguerrefroide.protocol.response.WarRefusal;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.event.EventEngine;
import com.populaire.projetguerrefroide.system.event.EventRegistry;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

import static com.populaire.projetguerrefroide.simulation.Constants.ACCEPTANCE_RELATION;
import static com.populaire.projetguerrefroide.simulation.Constants.ENGAGEMENT_NEUTRALITY_LIMIT;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_INFLUENCE;

public final class DiplomacyDetailsHandler extends RequestHandler<DiplomacyDetails> {
    private static final DiplomaticAction[] ACTIONS = DiplomaticAction.values();
    private final EventRegistry registry;
    private final FlecsSystem claimSystem;
    private long claimantId;
    private long claimedOwnerId;
    private boolean claimFound;

    public DiplomacyDetailsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header, EventEngine eventEngine) {
        super(simulationContext, state, header);
        this.registry = eventEngine.registry();
        this.claimSystem = this.ecsWorld.system("DiplomacyClaimRequest")
            .kind(0)
            .with(Province.class)
            .iter(this::findClaims);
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
        this.fillWar(response, playerId, selectedId);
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

    private void fillWar(DiplomacyDetails response, long playerId, long selectedId) {
        long enemyId = selectedId;
        long overlordId;
        while ((overlordId = DiplomacyUtils.overlord(this.ecsWorld, this.ecsConstants, enemyId)) != 0) {
            enemyId = overlordId;
        }
        int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        response.setWarAction(DiplomacyDetails.WAR_DECLARE_CEDE_CORES,
            WarUtils.refusal(this.ecsWorld, this.ecsConstants, playerId, enemyId, WarGoal.CEDE_CORES, 0L, this.claims(playerId, enemyId), today).ordinal());
        response.setWarAction(DiplomacyDetails.WAR_DECLARE_PROTECTORATE,
            WarUtils.refusal(this.ecsWorld, this.ecsConstants, playerId, enemyId, WarGoal.PROTECTORATE, 0L, false, today).ordinal());
        response.setWarAction(DiplomacyDetails.WAR_DECLARE_LIBERATE,
            WarUtils.refusal(this.ecsWorld, this.ecsConstants, playerId, enemyId, WarGoal.LIBERATE, selectedId, false, today).ordinal());
        long warId = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, playerId, selectedId);
        if (warId == 0) {
            response.setWar(0L, 0f, 0f, WarGoal.STATUS_QUO.ordinal(), 0L, 0);
            response.setWarAction(DiplomacyDetails.WAR_WHITE_PEACE, WarRefusal.NOT_AT_WAR.ordinal());
            response.setWarAction(DiplomacyDetails.WAR_DEMAND_GOAL, WarRefusal.NOT_AT_WAR.ordinal());
            response.setWarAction(DiplomacyDetails.WAR_ARMISTICE, WarRefusal.NOT_AT_WAR.ordinal());
            return;
        }
        WarView war = this.ecsWorld.obtainEntityView(warId).getView(War.class);
        int side = WarUtils.side(this.ecsWorld, this.ecsConstants, playerId, warId);
        float score = side == WarUtils.ATTACKER ? war.score() : -war.score();
        boolean leader = WarUtils.leader(this.ecsWorld, warId, playerId);
        boolean pending = this.ecsWorld.obtainEntityView(warId).has(PeaceTreaty.class);
        response.setWar(warId, score, war.cost(), war.goalType(), war.goalSubjectId(), war.battles());
        WarRefusal white = pending ? WarRefusal.PEACE_PENDING : leader && !WarUtils.whitePeaceAccepted(war, WarUtils.opposite(side), today) ? WarRefusal.INSUFFICIENT_SCORE : WarRefusal.NONE;
        WarRefusal demand = pending ? WarRefusal.PEACE_PENDING : !leader ? WarRefusal.NOT_LEADER
            : side != WarUtils.ATTACKER || war.goalType() == WarGoal.STATUS_QUO.ordinal() ? WarRefusal.INVALID_GOAL
            : !WarUtils.goalCovered(war, today) ? WarRefusal.INSUFFICIENT_SCORE : WarRefusal.NONE;
        response.setWarAction(DiplomacyDetails.WAR_WHITE_PEACE, white.ordinal());
        response.setWarAction(DiplomacyDetails.WAR_DEMAND_GOAL, demand.ordinal());
        WarRefusal armistice = pending ? WarRefusal.PEACE_PENDING : !leader ? WarRefusal.NOT_LEADER
            : !WarUtils.armisticeAccepted(this.ecsWorld, WarUtils.enemyLeader(this.ecsWorld, this.ecsConstants, warId, playerId)) ? WarRefusal.ENEMY_DETERMINED : WarRefusal.NONE;
        response.setWarAction(DiplomacyDetails.WAR_ARMISTICE, armistice.ordinal());
    }

    private boolean claims(long claimantId, long ownerId) {
        this.claimantId = claimantId;
        this.claimedOwnerId = ownerId;
        this.claimFound = false;
        this.claimSystem.run();
        return this.claimFound;
    }

    private void findClaims(Iter iter) {
        Field<Province> provinceField = iter.field(Province.class, 0);
        for (int i = 0; i < iter.count() && !this.claimFound; i++) {
            ProvinceView province = provinceField.getMutView(i);
            this.claimFound = province.ownerId() == this.claimedOwnerId && WarUtils.hasCore(province, this.claimantId);
        }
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
