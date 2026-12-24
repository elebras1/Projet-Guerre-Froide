package com.populaire.projetguerrefroide.simulation.request;

import com.github.tommyettinger.ds.LongIntMap;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.Columns;
import com.populaire.projetguerrefroide.protocol.response.StateFinances;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.modernization.ModernizationUtils;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import com.populaire.projetguerrefroide.system.state.StateBudgetUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

import static com.populaire.projetguerrefroide.simulation.Constants.CAPITALIST_OWNER;
import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_YEAR;
import static com.populaire.projetguerrefroide.simulation.Constants.PLAN_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.POP_TYPE_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.STATE_OWNER;
import static com.populaire.projetguerrefroide.simulation.Constants.WORKERS_OWNER;
import static com.populaire.projetguerrefroide.system.state.IncomeTypeUtils.MILITARY_INCOME_TYPE;

public final class StateFinancesHandler extends RequestHandler<StateFinances> {
    private final FlecsSystem sitesSystem;
    private final FlecsSystem industrySystem;
    private final IndustryGauge gauge = new IndustryGauge();
    private float technicalLevel;
    private float planModernization;
    private double retoolingCost;
    private long countryId;
    private int siteCount;
    private int[] siteTypes = new int[64];
    private int[] siteRegions = new int[64];
    private int[] siteDaysLeft = new int[64];
    private int[] siteOrder = new int[64];
    private int[] groupSites = new int[64];
    private int[] groupLevels = new int[64];
    private final LongIntMap groups = new LongIntMap();

    public StateFinancesHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.sitesSystem = this.ecsWorld.system("StateFinancesSitesRequest")
            .kind(0)
            .with(ConstructionSite.class)
            .iter(this::collectSites);
        this.industrySystem = this.ecsWorld.system("StateFinancesIndustryRequest")
            .kind(0)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .with(EconomyBuildingType.class)
            .with(this.ecsConstants.suspended()).optional()
            .iter(this::gaugeIndustry);
    }

    @Override
    protected boolean fill(RequestParams params, StateFinances response) {
        response.clear();
        this.countryId = this.state.playerCountryId();
        if (this.countryId == 0) {
            return false;
        }
        EntityView country = this.ecsWorld.obtainEntityView(this.countryId);
        CountryMarketView market = country.getView(CountryMarket.class);
        CountryStrategicStockView strategicStock = country.getView(CountryStrategicStock.class);
        CountryMilitaryView military = country.getView(CountryMilitary.class);
        CountryMaintenanceView maintenance = country.getView(CountryMaintenance.class);
        CountryStateConsumptionView stateConsumption = country.getView(CountryStateConsumption.class);
        CountryInvestmentView investment = country.getView(CountryInvestment.class);
        CountryBudgetView budget = country.getView(CountryBudget.class);
        CountryDemographicsView demographics = country.getView(CountryDemographics.class);
        CountryBankView bank = country.getView(CountryBank.class);
        CountryCentralBankView centralBank = country.getView(CountryCentralBank.class);

        int[] incomeTypes = this.ecsConstants.incomeTypes();
        int statePostIndex = this.ecsConstants.statePostIndex();
        double militaryPay = 0.0;
        double publicWages = 0.0;
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            double wages = StateBudgetUtils.scaledWageBase(demographics, p, statePostIndex, incomeTypes[p]) * budget.wageRatesByPopType(p);
            if (incomeTypes[p] == MILITARY_INCOME_TYPE) {
                militaryPay += wages;
            } else {
                publicWages += wages;
            }
        }

        response.setIncome(market.taxRevenue(), market.tariffRevenue(), market.profitRevenue());
        response.setFixedExpenses(strategicStock.spentToday() - strategicStock.earnedToday(), military.spentToday(), military.supplySatisfaction(),
            militaryPay, maintenance.spentToday(), maintenance.satisfaction());
        response.setPublicServices(publicWages, (double) budget.socialBudget() + budget.pensionBudget(), stateConsumption.spentToday(),
            investment.spentToday(STATE_OWNER), market.enterpriseSupport(), budget.spendingRatio());
        response.setFinances(market.treasury(), bank.loans(STATE_OWNER), centralBank.inflation(), budget.investableSurplus(),
            investment.funds(CAPITALIST_OWNER) - investment.committed(CAPITALIST_OWNER), investment.funds(WORKERS_OWNER) - investment.committed(WORKERS_OWNER));

        CountryPlanView plan = country.getView(CountryPlan.class);
        this.technicalLevel = country.<CountryModernizationView>getView(CountryModernization.class).technicalLevel();
        this.planModernization = plan.modernization();
        this.retoolingCost = 0.0;
        this.gauge.clear();
        this.industrySystem.run();
        country = this.ecsWorld.obtainEntityView(this.countryId);
        float equipmentShare = this.gauge.equipmentShare(this.technicalLevel);
        response.setIndustry(this.gauge.machineYear(), equipmentShare, this.gauge.share(), this.gauge.limit());
        int day = this.ecsWorld.obtainEntityView(this.ecsConstants.economyCalendar()).<EconomyCalendarView>getView(EconomyCalendar.class).day();
        float yearsLeft = Math.max(0, PLAN_DAYS - (day - plan.startDay())) / DAYS_PER_YEAR;
        response.setPlan(PlanUtils.planned(country.getView(CountryProductionPolicy.class)), plan.modernization(), this.gauge.retoolingRate(),
            ModernizationUtils.stoppedShare(plan.modernization(), this.gauge.constructionDays()), ModernizationUtils.expectedGain(equipmentShare, plan.modernization(), yearsLeft), this.retoolingCost);

        this.siteCount = 0;
        this.sitesSystem.run();
        this.sortSites();
        this.groupSites();
        for (int group = 0; group < this.groups.size(); group++) {
            int site = this.groupSites[group];
            response.addSite(this.siteTypes[site], this.siteRegions[site], this.groupLevels[group], this.siteDaysLeft[site]);
        }
        return true;
    }

    private void gaugeIndustry(Iter iter) {
        Field<Building> buildingField = iter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 1);
        EconomyBuildingTypeView type = iter.field(EconomyBuildingType.class, 2).getView(0);
        boolean suspended = iter.isSet(3);
        double machineValue = 0.0;
        float[] costs = this.ecsConstants.goodCosts();
        for (int k = 0; k < type.goodCostIndexesLength() && type.goodCostIndexes(k) >= 0; k++) {
            machineValue += (double) type.goodCostAmounts(k) * costs[type.goodCostIndexes(k)];
        }
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            if (building.countryId() == this.countryId) {
                EconomyBuildingView economyBuilding = economyBuildingField.getMutView(i);
                this.retoolingCost += ModernizationUtils.retoolingScale(building.size(), economyBuilding.equipment(), Math.max(this.technicalLevel, economyBuilding.equipment()), this.planModernization)
                    * ModernizationUtils.machinePrice(type, this.ecsWorld.obtainEntityView(this.countryId).getView(CountryMarket.class));
                this.gauge.add(economyBuilding, type, building.size(), this.technicalLevel, suspended || economyBuilding.suspended(), building.size() * machineValue);
            }
        }
    }

    private void collectSites(Iter iter) {
        Field<ConstructionSite> siteField = iter.field(ConstructionSite.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ConstructionSiteView site = siteField.getMutView(i);
            if (site.countryId() != this.countryId) {
                continue;
            }
            int position = this.siteCount++;
            this.fitSites(this.siteCount);
            long regionId = this.ecsWorld.obtainEntityView(site.regionInstanceId()).<RegionInstanceView>getView(RegionInstance.class).regionId();
            this.siteTypes[position] = this.catalog.buildingTypes().indexOf(site.buildingTypeId());
            this.siteRegions[position] = this.catalog.regions().indexOf(regionId);
            this.siteDaysLeft[position] = site.daysLeft();
            this.siteOrder[position] = position;
        }
    }

    private void sortSites() {
        for (int i = 1; i < this.siteCount; i++) {
            int site = this.siteOrder[i];
            int daysLeft = this.siteDaysLeft[site];
            int j = i - 1;
            while (j >= 0 && this.siteDaysLeft[this.siteOrder[j]] > daysLeft) {
                this.siteOrder[j + 1] = this.siteOrder[j];
                j--;
            }
            this.siteOrder[j + 1] = site;
        }
    }

    private void groupSites() {
        this.groups.clear();
        for (int position = 0; position < this.siteCount; position++) {
            int site = this.siteOrder[position];
            long key = (long) this.siteTypes[site] << Integer.SIZE | this.siteRegions[site] & 0xffffffffL;
            int group = this.groups.getOrDefault(key, -1);
            if (group < 0) {
                group = this.groups.size();
                this.groups.put(key, group);
                this.groupSites[group] = site;
                this.groupLevels[group] = 0;
            }
            this.groupLevels[group]++;
        }
    }

    private void fitSites(int size) {
        this.siteTypes = Columns.fit(this.siteTypes, size);
        this.siteRegions = Columns.fit(this.siteRegions, size);
        this.siteDaysLeft = Columns.fit(this.siteDaysLeft, size);
        this.siteOrder = Columns.fit(this.siteOrder, size);
        this.groupSites = Columns.fit(this.groupSites, size);
        this.groupLevels = Columns.fit(this.groupLevels, size);
    }
}
