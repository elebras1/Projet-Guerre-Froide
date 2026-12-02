package com.populaire.projetguerrefroide.system.territory;

import com.populaire.projetguerrefroide.component.CountryBank;
import com.populaire.projetguerrefroide.component.CountryBankMutView;
import com.populaire.projetguerrefroide.component.CountryDissolution;
import com.populaire.projetguerrefroide.component.CountryDissolutionMutView;
import com.populaire.projetguerrefroide.component.CountryInvestment;
import com.populaire.projetguerrefroide.component.CountryInvestmentMutView;
import com.populaire.projetguerrefroide.component.CountryMarket;
import com.populaire.projetguerrefroide.component.CountryMarketMutView;
import com.populaire.projetguerrefroide.component.CountryStrategicStock;
import com.populaire.projetguerrefroide.component.CountryStrategicStockMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.OWNER_COUNT;

public class CountryDissolutionSystem {
    private final EcsConstants ecsConstants;

    public CountryDissolutionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CountryDissolutionSystem")
            .kind(phaseId)
            .with(CountryDissolution.class)
            .iter(this::dissolve);
    }

    private void dissolve(Iter iter) {
        World world = iter.stage();
        Field<CountryDissolution> dissolutionField = iter.field(CountryDissolution.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            long countryId = iter.entity(i);
            long heirId = dissolutionField.<CountryDissolutionMutView>getMutView(i).heirId();
            inheritMarket(world, countryId, heirId);
            inheritBank(world, countryId, heirId);
            for (int w = 0; ; w++) {
                long warId = WarUtils.war(world, this.ecsConstants, countryId, w);
                if (warId == 0) {
                    break;
                }
                WarUtils.withdraw(world, this.ecsConstants, warId, countryId);
            }
            this.freeDependents(world, countryId, this.ecsConstants.colonizes());
            this.freeDependents(world, countryId, this.ecsConstants.mandates());
            this.freeDependents(world, countryId, this.ecsConstants.isPuppetMasterOf());
            DiplomacyUtils.free(world, this.ecsConstants, countryId);
            world.obtainEntity(countryId).remove(CountryDissolution.class);
        }
    }

    private void freeDependents(World world, long countryId, long relationId) {
        for (int d = 0; ; d++) {
            long dependentId = world.obtainEntityView(countryId).target(relationId, d);
            if (dependentId == 0) {
                return;
            }
            DiplomacyUtils.free(world, this.ecsConstants, dependentId);
        }
    }

    private static void inheritMarket(World world, long countryId, long heirId) {
        CountryMarketMutView market = world.obtainEntityView(countryId).getMutView(CountryMarket.class);
        CountryMarketMutView heirMarket = world.obtainEntityView(heirId).getMutView(CountryMarket.class);
        CountryStrategicStockMutView stock = world.obtainEntityView(countryId).getMutView(CountryStrategicStock.class);
        CountryStrategicStockMutView heirStock = world.obtainEntityView(heirId).getMutView(CountryStrategicStock.class);
        heirMarket.treasury(heirMarket.treasury() + market.treasury());
        market.treasury(0d);
        for (int g = 0; g < GOOD_COUNT; g++) {
            heirMarket.goodStocks(g, heirMarket.goodStocks(g) + market.goodStocks(g));
            market.goodStocks(g, 0f);
            heirMarket.goodRevenues(g, heirMarket.goodRevenues(g) + market.goodRevenues(g));
            market.goodRevenues(g, 0d);
            heirStock.stocks(g, heirStock.stocks(g) + stock.stocks(g));
            stock.stocks(g, 0f);
        }
    }

    private static void inheritBank(World world, long countryId, long heirId) {
        CountryBankMutView bank = world.obtainEntityView(countryId).getMutView(CountryBank.class);
        CountryBankMutView heirBank = world.obtainEntityView(heirId).getMutView(CountryBank.class);
        CountryInvestmentMutView investment = world.obtainEntityView(countryId).getMutView(CountryInvestment.class);
        CountryInvestmentMutView heirInvestment = world.obtainEntityView(heirId).getMutView(CountryInvestment.class);
        heirBank.deposits(heirBank.deposits() + bank.deposits());
        bank.deposits(0d);
        heirBank.reserves(heirBank.reserves() + bank.reserves());
        bank.reserves(0d);
        heirBank.interestPool(heirBank.interestPool() + bank.interestPool());
        bank.interestPool(0d);
        heirBank.centralBankAdvances(heirBank.centralBankAdvances() + bank.centralBankAdvances());
        bank.centralBankAdvances(0d);
        heirBank.stateDeposit(heirBank.stateDeposit() + bank.stateDeposit());
        bank.stateDeposit(0d);
        for (int o = 0; o < OWNER_COUNT; o++) {
            heirBank.loans(o, heirBank.loans(o) + bank.loans(o));
            bank.loans(o, 0d);
            bank.debtServiceDue(o, 0d);
            bank.ownerIncomeTrend(o, 0d);
            heirInvestment.funds(o, heirInvestment.funds(o) + investment.funds(o));
            investment.funds(o, 0d);
            investment.committed(o, 0d);
        }
    }
}
