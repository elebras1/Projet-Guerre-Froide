package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleMutView;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import com.populaire.projetguerrefroide.component.FrontView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryMutView;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.ProvinceMutView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.BATTLE_SITE_BASE_WEIGHT;
import static com.populaire.projetguerrefroide.simulation.Constants.BATTLE_SITE_CAPITAL_WEIGHT;
import static com.populaire.projetguerrefroide.simulation.Constants.BATTLE_SITE_GOAL_WEIGHT;

public class FrontBattleSiteSystem {
    private static final int ENTRY_SIZE = 3;
    private final EcsConstants ecsConstants;
    private final LongList sites = new LongList();
    private final LongList chosen = new LongList();

    public FrontBattleSiteSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FrontBattleSiteSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(ProvinceMilitary.class)
            .with(ecsConstants.onFront(), Flecs.Wildcard)
            .write(Battle.class)
            .run(this::draw);
    }

    private void draw(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long seed = WarUtils.seed(world, this.ecsConstants);
        long onFront = this.ecsConstants.onFront();
        this.sites.clear();
        while (iter.next()) {
            Field<Province> provinceField = iter.field(Province.class, 0);
            Field<ProvinceMilitary> militaryField = iter.field(ProvinceMilitary.class, 1);
            for (int i = 0; i < iter.count(); i++) {
                long provinceId = iter.entity(i);
                for (int k = 0; ; k++) {
                    long frontId = world.obtainEntityView(provinceId).target(onFront, k);
                    if (frontId == 0) {
                        break;
                    }
                    FrontView front = world.obtainEntityView(frontId).getView(Front.class);
                    int battleSide = front.battleSide();
                    if (battleSide == WarUtils.NO_SIDE) {
                        continue;
                    }
                    long warId = front.warId();
                    ProvinceMutView province = provinceField.getMutView(i);
                    long controllerId = province.controllerId();
                    int defendingSide = WarUtils.opposite(battleSide);
                    if (controllerId == 0 || WarUtils.side(world, this.ecsConstants, controllerId, warId) != defendingSide || world.obtainEntityView(provinceId).has(Battle.class)) {
                        continue;
                    }
                    front = world.obtainEntityView(frontId).getView(Front.class);
                    int provinces = defendingSide == WarUtils.ATTACKER ? front.attackerProvinces() : front.defenderProvinces();
                    long population = defendingSide == WarUtils.ATTACKER ? front.attackerPopulation() : front.defenderPopulation();
                    ProvinceMilitaryMutView military = militaryField.getMutView(i);
                    float weight = this.weight(world, provinceId, province, military, warId, battleSide, population, provinces);
                    double key = -Math.log(WarUtils.draw(seed, military.randomKey(), today)) / weight;
                    this.sites.add(frontId);
                    this.sites.add(Double.doubleToRawLongBits(key));
                    this.sites.add(provinceId);
                }
            }
        }
        if (this.sites.isEmpty()) {
            return;
        }
        this.chosen.clear();
        for (int s = 0; s < this.sites.size(); s += ENTRY_SIZE) {
            long frontId = this.sites.get(s);
            FrontMutView front = world.obtainEntityView(frontId).getMutView(Front.class);
            int battleCount = front.battleCount();
            for (int b = 0; b < battleCount; b++) {
                int best = this.smallest(frontId);
                if (best < 0) {
                    break;
                }
                long provinceId = this.sites.get(best + 2);
                this.sites.set(best + 1, Double.doubleToRawLongBits(Double.POSITIVE_INFINITY));
                this.chosen.add(provinceId);
                this.open(world, frontId, provinceId, today, seed);
            }
            world.obtainEntityView(frontId).<FrontMutView>getMutView(Front.class).battleCount(0);
        }
    }

    private int smallest(long frontId) {
        int best = -1;
        double bestKey = Double.POSITIVE_INFINITY;
        for (int s = 0; s < this.sites.size(); s += ENTRY_SIZE) {
            if (this.sites.get(s) != frontId) {
                continue;
            }
            double key = Double.longBitsToDouble(this.sites.get(s + 1));
            if (key < bestKey && !this.chosen.contains(this.sites.get(s + 2))) {
                bestKey = key;
                best = s;
            }
        }
        return best;
    }

    private void open(World world, long frontId, long provinceId, int today, long seed) {
        FrontMutView front = world.obtainEntityView(frontId).getMutView(Front.class);
        long warId = front.warId();
        boolean warAttackerAttacks = front.battleSide() == WarUtils.ATTACKER;
        long nextBattleProvinceId = front.battleProvinceId();
        front.battleProvinceId(provinceId);
        EntityView province = world.obtainEntityView(provinceId);
        long defenderId = province.<ProvinceView>getView(Province.class).controllerId();
        long provinceKey = province.<ProvinceMilitaryView>getView(ProvinceMilitary.class).randomKey();
        BattleMutView battle = province.ensure(Battle.class);
        battle.warId(warId);
        battle.attackerId(0L);
        battle.defenderId(defenderId);
        battle.warAttackerAttacks(warAttackerAttacks);
        battle.startDay(today);
        battle.attackerDice(WarUtils.dice(seed, provinceKey, 0, today));
        battle.defenderDice(WarUtils.dice(seed, provinceKey, 1, today));
        battle.nextBattleProvinceId(nextBattleProvinceId);
        battle.guerrilla(false);
        battle.engagedAttackerUnits(0);
        battle.engagedDefenderUnits(0);
        if (WarUtils.player(world, this.ecsConstants, defenderId)) {
            WarLedgerMutView ledger = world.obtainEntityView(this.ecsConstants.warLedger()).getMutView(WarLedger.class);
            ledger.playerBattles(ledger.playerBattles() + 1);
            ledger.lastBattleProvinceId(provinceId);
        }
    }

    private float weight(World world, long provinceId, ProvinceMutView province, ProvinceMilitaryMutView military, long warId, int battleSide, long population, int provinces) {
        float weight = BATTLE_SITE_BASE_WEIGHT + military.infrastructure();
        EntityView controller = world.obtainEntityView(province.controllerId());
        if (controller.<CountryView>getView(Country.class).capitalId() == provinceId) {
            weight += BATTLE_SITE_CAPITAL_WEIGHT;
        }
        WarView war = world.obtainEntityView(warId).getView(War.class);
        if (WarUtils.goalProvince(war, battleSide, province)) {
            weight += BATTLE_SITE_GOAL_WEIGHT;
        }
        if (population > 0) {
            weight += (float) ((long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount()) * provinces / population;
        }
        return weight;
    }
}
