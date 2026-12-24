package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.EconomyBuildingTypeView;
import com.populaire.projetguerrefroide.component.EconomyBuildingView;
import com.populaire.projetguerrefroide.protocol.response.IndustryLimit;
import com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils;
import com.populaire.projetguerrefroide.system.modernization.ModernizationUtils;

import java.util.Arrays;

final class IndustryGauge {
    private final double[] losses = new double[IndustryLimit.values().length];
    private double potential;
    private double output;
    private double capital;
    private double equipment;
    private double constructionDays;
    private double machineYears;
    private double retooling;

    void clear() {
        Arrays.fill(this.losses, 0.0);
        this.potential = 0.0;
        this.output = 0.0;
        this.capital = 0.0;
        this.equipment = 0.0;
        this.constructionDays = 0.0;
        this.machineYears = 0.0;
        this.retooling = 0.0;
    }

    void add(EconomyBuildingView building, EconomyBuildingTypeView type, int level, float technicalLevel, boolean suspended, double weight) {
        double best = Math.max(technicalLevel, building.equipment());
        double installed = building.equipment();
        double maintained = installed * building.maintenanceState();
        double used = suspended ? 0.0 : building.utilization();
        double stopped = Math.min(1.0 - used, ModernizationUtils.stoppedShare(building.retoolingRate(), type.time()));
        double staffed = Math.min(used, building.primaryWorkerAmount() / Math.max(1.0, EconomyBuildingUtils.maxWorkers(type, level, type.primaryWorkerPopTypeRatio())));
        double active = building.fullOutput() > 0f ? Math.min(staffed, building.production() / building.fullOutput()) : staffed;
        this.capital += weight;
        this.equipment += weight * installed;
        this.constructionDays += weight * type.time();
        this.machineYears += weight * building.machineYear();
        this.retooling += weight * building.retoolingRate();
        this.potential += weight * best;
        this.output += weight * maintained * active;
        this.lose(IndustryLimit.MACHINES, weight * (best - installed));
        this.lose(IndustryLimit.UPKEEP, weight * (installed - maintained));
        this.lose(IndustryLimit.WORKS, weight * maintained * stopped);
        this.lose(IndustryLimit.BUYERS, weight * maintained * (1.0 - used - stopped));
        this.lose(IndustryLimit.WORKERS, weight * maintained * (used - staffed));
        this.lose(IndustryLimit.MATERIALS, weight * maintained * (staffed - active));
    }

    private void lose(IndustryLimit limit, double amount) {
        this.losses[limit.ordinal()] += amount;
    }

    float share() {
        return this.potential > 0.0 ? (float) (this.output / this.potential) : 0f;
    }

    float equipmentShare(float technicalLevel) {
        double average = this.capital > 0.0 ? this.equipment / this.capital : 0.0;
        return average > 0.0 ? (float) (average / Math.max(average, technicalLevel)) : 0f;
    }

    int machineYear() {
        return this.capital > 0.0 ? (int) Math.round(this.machineYears / this.capital) : 0;
    }

    float retoolingRate() {
        return this.capital > 0.0 ? (float) (this.retooling / this.capital) : 0f;
    }

    int constructionDays() {
        return this.capital > 0.0 ? (int) Math.round(this.constructionDays / this.capital) : 0;
    }

    IndustryLimit limit() {
        IndustryLimit[] limits = IndustryLimit.values();
        IndustryLimit worst = limits[0];
        for (IndustryLimit limit : limits) {
            if (this.losses[limit.ordinal()] > this.losses[worst.ordinal()]) {
                worst = limit;
            }
        }
        return worst;
    }
}
