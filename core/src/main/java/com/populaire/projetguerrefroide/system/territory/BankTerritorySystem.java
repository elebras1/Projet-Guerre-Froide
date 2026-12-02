package com.populaire.projetguerrefroide.system.territory;

import com.populaire.projetguerrefroide.component.CountryBank;
import com.populaire.projetguerrefroide.component.CountryBankMutView;
import com.populaire.projetguerrefroide.component.CountryInvestment;
import com.populaire.projetguerrefroide.component.CountryInvestmentMutView;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.ProvinceTransferView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.OWNER_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.STATE_OWNER;

public class BankTerritorySystem {

    public BankTerritorySystem(World ecsWorld, long phaseId) {
        ecsWorld.system("BankTerritorySystem")
            .kind(phaseId)
            .with(ProvinceTransfer.class)
            .iter(this::share);
    }

    private void share(Iter iter) {
        World world = iter.stage();
        Field<ProvinceTransfer> transferField = iter.field(ProvinceTransfer.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ProvinceTransferView transfer = transferField.getMutView(i);
            long previousOwnerId = transfer.previousOwnerId();
            long ownerId = transfer.ownerId();
            double moved = transfer.deposits();
            CountryBankMutView previous = world.obtainEntityView(previousOwnerId).getMutView(CountryBank.class);
            double deposits = previous.deposits();
            if (moved <= 0.0 || deposits <= 0.0) {
                continue;
            }
            double share = Math.min(1.0, moved / deposits);
            CountryBankMutView bank = world.obtainEntityView(ownerId).getMutView(CountryBank.class);
            CountryInvestmentMutView previousInvestment = world.obtainEntityView(previousOwnerId).getMutView(CountryInvestment.class);
            CountryInvestmentMutView investment = world.obtainEntityView(ownerId).getMutView(CountryInvestment.class);
            previous.deposits(deposits - deposits * share);
            bank.deposits(bank.deposits() + deposits * share);
            double reserves = previous.reserves() * share;
            previous.reserves(previous.reserves() - reserves);
            bank.reserves(bank.reserves() + reserves);
            double interestPool = previous.interestPool() * share;
            previous.interestPool(previous.interestPool() - interestPool);
            bank.interestPool(bank.interestPool() + interestPool);
            double advances = previous.centralBankAdvances() * share;
            previous.centralBankAdvances(previous.centralBankAdvances() - advances);
            bank.centralBankAdvances(bank.centralBankAdvances() + advances);
            for (int o = 0; o < OWNER_COUNT; o++) {
                if (o == STATE_OWNER) {
                    continue;
                }
                double loans = previous.loans(o) * share;
                previous.loans(o, previous.loans(o) - loans);
                bank.loans(o, bank.loans(o) + loans);
                double debtService = previous.debtServiceDue(o) * share;
                previous.debtServiceDue(o, previous.debtServiceDue(o) - debtService);
                bank.debtServiceDue(o, bank.debtServiceDue(o) + debtService);
                double incomeTrend = previous.ownerIncomeTrend(o) * share;
                previous.ownerIncomeTrend(o, previous.ownerIncomeTrend(o) - incomeTrend);
                bank.ownerIncomeTrend(o, bank.ownerIncomeTrend(o) + incomeTrend);
                double funds = previousInvestment.funds(o) * share;
                previousInvestment.funds(o, previousInvestment.funds(o) - funds);
                investment.funds(o, investment.funds(o) + funds);
            }
        }
    }
}
