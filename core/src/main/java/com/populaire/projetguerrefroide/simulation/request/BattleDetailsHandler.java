package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongObjectMap;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Unit;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.UnitView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.BattleDetails;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;

import static com.populaire.projetguerrefroide.simulation.Constants.SUBMARINE_SURPRISE_DAYS;

public final class BattleDetailsHandler extends RequestHandler<BattleDetails> {
    private final LongObjectMap<String> typeNames = new LongObjectMap<>();
    private final LongObjectMap<String> unitNames = new LongObjectMap<>();
    private final LongObjectMap<String> formationNames = new LongObjectMap<>();

    public BattleDetailsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
    }

    @Override
    protected boolean fill(RequestParams params, BattleDetails response) {
        int provinceIndex = params.index();
        response.clear(provinceIndex);
        if (provinceIndex < 0) {
            return false;
        }
        long provinceId = this.catalog.provinces().entityId(provinceIndex);
        EntityView province = this.ecsWorld.obtainEntityView(provinceId);
        if (!province.has(Battle.class)) {
            return false;
        }
        BattleView battle = province.getView(Battle.class);
        long countryId = this.state.playerCountryId();
        int side = WarUtils.side(this.ecsWorld, this.ecsConstants, countryId, battle.warId());
        int elapsed = PoliticsUtils.today(this.ecsWorld, this.ecsConstants) - battle.startDay();
        boolean surprise = battle.surprise() && elapsed < SUBMARINE_SURPRISE_DAYS;
        response.setBattle(elapsed + 1, side != WarUtils.NO_SIDE && (side == WarUtils.ATTACKER) == battle.warAttackerAttacks(), battle.guerrilla());
        response.setSide(BattleDetails.ATTACKER, this.countryIndex(battle.attackerId()), battle.attackerDice(), battle.attackerStrength(), battle.attackerLosses(),
            battle.attackerReserve());
        response.setSide(BattleDetails.DEFENDER, this.countryIndex(battle.defenderId()), battle.defenderDice(), battle.defenderStrength(), battle.defenderLosses(),
            battle.defenderReserve());
        for (int line = 0; line < 4; line++) {
            int count = this.lineCount(provinceId, line);
            for (int u = 0; u < count; u++) {
                long unitId = this.lineUnit(provinceId, line, u);
                if (this.ecsWorld.isAlive(unitId)) {
                    this.addUnit(response, unitId, line < 2 ? BattleDetails.ATTACKER : BattleDetails.DEFENDER, (line & 1) == 1);
                    if (surprise && line < 2 && this.submarine(unitId)) {
                        response.markSurprise();
                    }
                }
            }
        }
        return true;
    }

    private boolean submarine(long unitId) {
        long typeId = this.ecsWorld.obtainEntityView(unitId).<UnitInstanceView>getView(UnitInstance.class).typeId();
        return this.ecsWorld.obtainEntityView(typeId).<UnitView>getView(Unit.class).typeTagId() == this.ecsConstants.submarineShipTag();
    }

    private int lineCount(long provinceId, int line) {
        BattleView battle = this.ecsWorld.obtainEntityView(provinceId).getView(Battle.class);
        return switch (line) {
            case 0 -> battle.attackerFrontCount();
            case 1 -> battle.attackerBackCount();
            case 2 -> battle.defenderFrontCount();
            default -> battle.defenderBackCount();
        };
    }

    private long lineUnit(long provinceId, int line, int position) {
        BattleView battle = this.ecsWorld.obtainEntityView(provinceId).getView(Battle.class);
        return switch (line) {
            case 0 -> battle.attackerFront(position);
            case 1 -> battle.attackerBack(position);
            case 2 -> battle.defenderFront(position);
            default -> battle.defenderBack(position);
        };
    }

    private void addUnit(BattleDetails response, long unitId, int side, boolean back) {
        UnitInstanceView unit = this.ecsWorld.obtainEntityView(unitId).getView(UnitInstance.class);
        long typeId = unit.typeId();
        long formationId = unit.formationId();
        float strength = unit.strength();
        float organisation = unit.organisation();
        String name = this.unitNames.get(unitId);
        if (name == null) {
            name = unit.nameId();
            this.unitNames.put(unitId, name);
        }
        String typeName = this.typeNames.get(typeId);
        if (typeName == null) {
            typeName = this.ecsWorld.obtainEntityView(typeId).name();
            this.typeNames.put(typeId, typeName);
        }
        String formationName = this.formationNames.get(formationId);
        if (formationName == null) {
            formationName = this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).nameId();
            this.formationNames.put(formationId, formationName);
        }
        int maxOrganisation = this.ecsWorld.obtainEntityView(typeId).<UnitView>getView(Unit.class).defaultOrganisation();
        response.addUnit(side, typeName, name, formationName, strength, maxOrganisation == 0 ? 1f : organisation / maxOrganisation, back);
    }
}
