package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongObjectMap;
import com.populaire.projetguerrefroide.component.CountryExhaustion;
import com.populaire.projetguerrefroide.component.CountryExhaustionView;
import com.populaire.projetguerrefroide.component.CountryWarSupport;
import com.populaire.projetguerrefroide.component.CountryWarSupportView;
import com.populaire.projetguerrefroide.component.PeaceOffer;
import com.populaire.projetguerrefroide.component.PeaceOfferMutView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.WarDetails;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_CAPITAL_LOSS;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_EXHAUSTION;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_LOSS_PERCENT;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_OCCUPIED_PERCENT;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_WEEKLY_LOSS;

public final class WarDetailsHandler extends RequestHandler<WarDetails> {
    private static final WarGoal[] TERMS = WarGoal.values();
    private static final int LEADER = 0;
    private static final int SOVEREIGN = 1;
    private static final int DEPENDENT = 2;
    private final FlecsSystem offersSystem;
    private final LongObjectMap<String> warNames = new LongObjectMap<>();
    private WarDetails response;
    private long warId;

    public WarDetailsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.offersSystem = this.ecsWorld.system("WarDetailsOffersRequest")
            .kind(0)
            .with(PeaceOffer.class)
            .iter(this::findOffer);
    }

    @Override
    protected boolean fill(RequestParams params, WarDetails response) {
        long playerId = this.state.playerCountryId();
        long warId = params.id();
        if (playerId == 0 || warId == 0 || !this.ecsWorld.isAlive(warId) || !this.ecsWorld.obtainEntityView(warId).has(War.class)) {
            return false;
        }
        int side = WarUtils.side(this.ecsWorld, this.ecsConstants, playerId, warId);
        if (side == WarUtils.NO_SIDE) {
            return false;
        }
        int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        WarView war = this.ecsWorld.obtainEntityView(warId).getView(War.class);
        String nameId = this.warNames.get(warId);
        if (nameId == null) {
            nameId = war.nameId();
            this.warNames.put(warId, nameId);
        }
        boolean attacker = side == WarUtils.ATTACKER;
        float sign = attacker ? 1f : -1f;
        response.setWar(warId, nameId, war.startDay(), war.battles(), war.goalType(), this.countryIndex(war.goalSubjectId()), attacker,
            WarUtils.leader(this.ecsWorld, warId, playerId), sign * war.score(), sign * WarUtils.battleScore(war), war.cost());
        response.setSupportRates(WAR_SUPPORT_WEEKLY_LOSS, WAR_SUPPORT_PER_OCCUPIED_PERCENT, WAR_SUPPORT_PER_LOSS_PERCENT, WAR_SUPPORT_PER_EXHAUSTION, WAR_SUPPORT_CAPITAL_LOSS);
        for (WarGoal term : TERMS) {
            response.setTermRefusal(term, WarUtils.peaceRefusal(this.ecsWorld, this.ecsConstants, warId, playerId, term, today));
        }
        for (int rank = LEADER; rank <= DEPENDENT; rank++) {
            this.addMembers(response, warId, side, rank, today);
        }
        this.response = response;
        this.warId = warId;
        this.offersSystem.run();
        this.response = null;
        return true;
    }

    private void addMembers(WarDetails response, long warId, int playerSide, int rank, int today) {
        int countryCount = this.catalog.countries().size();
        for (int c = 0; c < countryCount; c++) {
            long countryId = this.catalog.countries().entityId(c);
            int side = WarUtils.side(this.ecsWorld, this.ecsConstants, countryId, warId);
            if (side == WarUtils.NO_SIDE || this.rank(countryId, warId) != rank) {
                continue;
            }
            WarView war = this.ecsWorld.obtainEntityView(warId).getView(War.class);
            CountryWarSupportView support = this.ecsWorld.obtainEntityView(countryId).getView(CountryWarSupport.class);
            float exhaustion = this.ecsWorld.obtainEntityView(countryId).<CountryExhaustionView>getView(CountryExhaustion.class).value();
            response.addMember(c, side == playerSide, support.value(), exhaustion, support.occupiedPercent(), support.lossPercent(), support.capitalLost(),
                WarUtils.capitulates(war, countryId) ? WarUtils.capitulationDay(support, exhaustion, today) : WarDetails.NO_CAPITULATION);
        }
    }

    private int rank(long countryId, long warId) {
        if (WarUtils.leader(this.ecsWorld, warId, countryId)) {
            return LEADER;
        }
        return DiplomacyUtils.sovereign(this.ecsWorld, this.ecsConstants, countryId) ? SOVEREIGN : DEPENDENT;
    }

    private void findOffer(Iter iter) {
        Field<PeaceOffer> offerField = iter.field(PeaceOffer.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            PeaceOfferMutView offer = offerField.getMutView(i);
            if (offer.warId() == this.warId) {
                this.response.setOffer(iter.entity(i), offer.goalType());
            }
        }
    }
}
