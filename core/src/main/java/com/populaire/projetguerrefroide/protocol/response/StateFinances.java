package com.populaire.projetguerrefroide.protocol.response;

import com.populaire.projetguerrefroide.protocol.request.Response;

public final class StateFinances extends Response {
    private double taxes;
    private double tariffs;
    private double stateProfits;
    private double strategicStock;
    private double militarySupplies;
    private float militarySupplySatisfaction;
    private double militaryPay;
    private double maintenance;
    private float maintenanceSatisfaction;
    private double publicWages;
    private double socialProtection;
    private double stateConsumption;
    private double publicInvestment;
    private double enterpriseSupport;
    private float spendingRatio;
    private double treasury;
    private double publicDebt;
    private float inflation;
    private double stateFund;
    private double privateFund;
    private double workersFund;
    private int machineYear;
    private float equipmentShare;
    private float potentialShare;
    private IndustryLimit industryLimit = IndustryLimit.MACHINES;
    private boolean planned;
    private float planModernization;
    private float planModernizationPace;
    private float planOutputLoss;
    private float planOutputGain;
    private double planModernizationCost;
    private int[] siteTypes = new int[32];
    private int[] siteRegions = new int[32];
    private int[] siteLevels = new int[32];
    private int[] siteDaysLeft = new int[32];
    private int levelCount;
    private int siteCount;

    public void clear() {
        this.siteCount = 0;
        this.levelCount = 0;
    }

    public void setIncome(double taxes, double tariffs, double stateProfits) {
        this.taxes = taxes;
        this.tariffs = tariffs;
        this.stateProfits = stateProfits;
    }

    public void setFixedExpenses(double strategicStock, double militarySupplies, float militarySupplySatisfaction, double militaryPay, double maintenance, float maintenanceSatisfaction) {
        this.strategicStock = strategicStock;
        this.militarySupplies = militarySupplies;
        this.militarySupplySatisfaction = militarySupplySatisfaction;
        this.militaryPay = militaryPay;
        this.maintenance = maintenance;
        this.maintenanceSatisfaction = maintenanceSatisfaction;
    }

    public void setPublicServices(double publicWages, double socialProtection, double stateConsumption, double publicInvestment, double enterpriseSupport, float spendingRatio) {
        this.publicWages = publicWages;
        this.socialProtection = socialProtection;
        this.stateConsumption = stateConsumption;
        this.publicInvestment = publicInvestment;
        this.enterpriseSupport = enterpriseSupport;
        this.spendingRatio = spendingRatio;
    }

    public void setFinances(double treasury, double publicDebt, float inflation, double stateFund, double privateFund, double workersFund) {
        this.treasury = treasury;
        this.publicDebt = publicDebt;
        this.inflation = inflation;
        this.stateFund = stateFund;
        this.privateFund = privateFund;
        this.workersFund = workersFund;
    }

    public void setIndustry(int machineYear, float equipmentShare, float potentialShare, IndustryLimit industryLimit) {
        this.machineYear = machineYear;
        this.equipmentShare = equipmentShare;
        this.potentialShare = potentialShare;
        this.industryLimit = industryLimit;
    }

    public void setPlan(boolean planned, float modernization, float pace, float outputLoss, float outputGain, double cost) {
        this.planned = planned;
        this.planModernization = modernization;
        this.planModernizationPace = pace;
        this.planOutputLoss = outputLoss;
        this.planOutputGain = outputGain;
        this.planModernizationCost = cost;
    }

    public void addSite(int buildingTypeIndex, int regionIndex, int levels, int daysLeft) {
        int size = this.siteCount + 1;
        this.siteTypes = Columns.fit(this.siteTypes, size);
        this.siteRegions = Columns.fit(this.siteRegions, size);
        this.siteLevels = Columns.fit(this.siteLevels, size);
        this.siteDaysLeft = Columns.fit(this.siteDaysLeft, size);
        this.siteTypes[this.siteCount] = buildingTypeIndex;
        this.siteRegions[this.siteCount] = regionIndex;
        this.siteLevels[this.siteCount] = levels;
        this.siteDaysLeft[this.siteCount] = daysLeft;
        this.levelCount += levels;
        this.siteCount++;
    }

    public double taxes() {
        return this.taxes;
    }

    public double tariffs() {
        return this.tariffs;
    }

    public double stateProfits() {
        return this.stateProfits;
    }

    public double income() {
        return this.taxes + this.tariffs + this.stateProfits;
    }

    public double strategicStock() {
        return this.strategicStock;
    }

    public double militarySupplies() {
        return this.militarySupplies;
    }

    public float militarySupplySatisfaction() {
        return this.militarySupplySatisfaction;
    }

    public double militaryPay() {
        return this.militaryPay;
    }

    public double maintenance() {
        return this.maintenance;
    }

    public float maintenanceSatisfaction() {
        return this.maintenanceSatisfaction;
    }

    public double fixedExpenses() {
        return this.strategicStock + this.militarySupplies + this.militaryPay + this.maintenance;
    }

    public double publicWages() {
        return this.publicWages;
    }

    public double socialProtection() {
        return this.socialProtection;
    }

    public double stateConsumption() {
        return this.stateConsumption;
    }

    public double publicInvestment() {
        return this.publicInvestment;
    }

    public double enterpriseSupport() {
        return this.enterpriseSupport;
    }

    public double publicServices() {
        return this.publicWages + this.socialProtection + this.stateConsumption + this.publicInvestment + this.enterpriseSupport;
    }

    public float spendingRatio() {
        return this.spendingRatio;
    }

    public double balance() {
        return this.income() - this.fixedExpenses() - this.publicServices();
    }

    public double treasury() {
        return this.treasury;
    }

    public double publicDebt() {
        return this.publicDebt;
    }

    public float inflation() {
        return this.inflation;
    }

    public double stateFund() {
        return this.stateFund;
    }

    public double privateFund() {
        return this.privateFund;
    }

    public double workersFund() {
        return this.workersFund;
    }

    public int machineYear() {
        return this.machineYear;
    }

    public float equipmentShare() {
        return this.equipmentShare;
    }

    public float potentialShare() {
        return this.potentialShare;
    }

    public IndustryLimit industryLimit() {
        return this.industryLimit;
    }

    public boolean planned() {
        return this.planned;
    }

    public float planModernization() {
        return this.planModernization;
    }

    public float planOutputLoss() {
        return this.planOutputLoss;
    }

    public float planOutputGain() {
        return this.planOutputGain;
    }

    public float planModernizationPace() {
        return this.planModernizationPace;
    }

    public double planModernizationCost() {
        return this.planModernizationCost;
    }

    public int levelCount() {
        return this.levelCount;
    }

    public int siteLevels(int site) {
        return this.siteLevels[site];
    }

    public int siteDaysLeft(int site) {
        return this.siteDaysLeft[site];
    }

    public int siteCount() {
        return this.siteCount;
    }

    public int siteType(int site) {
        return this.siteTypes[site];
    }

    public int siteRegion(int site) {
        return this.siteRegions[site];
    }
}
