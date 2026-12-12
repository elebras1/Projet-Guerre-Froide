package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.HeadlessGdxFiles;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.CountryBudget;
import com.populaire.projetguerrefroide.component.CountryBudgetView;
import com.populaire.projetguerrefroide.component.CountryMarket;
import com.populaire.projetguerrefroide.component.CountryMarketView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceMutView;
import com.populaire.projetguerrefroide.component.BattleMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryMutView;
import com.populaire.projetguerrefroide.component.ProvinceMutView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import com.populaire.projetguerrefroide.simulation.command.CommandService;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

public class CivilWarProbe {
    private World ecsWorld;
    private EcsConstants ecsConstants;

    public static void main(String[] args) throws IOException {
        CivilWarProbe probe = new CivilWarProbe();
        try {
            probe.run();
        } finally {
            probe.ecsWorld.close();
        }
    }

    private void run() throws IOException {
        HeadlessGdxFiles.install();
        this.ecsWorld = new World();
        ComponentRegistry.register(this.ecsWorld);
        SimulationContext simulationContext = new SimulationContext(this.ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        this.ecsConstants = simulationContext.getEcsConstants();
        new CommandService(simulationContext, economyPipelines, new SimulationState(), new EventRing(16));
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        economyPipelines.initialize();
        int days = Integer.getInteger("probe.days", 600);
        long chi = this.ecsWorld.lookup("CHI");
        long chc = this.ecsWorld.lookup("CHC");
        Path out = Path.of(System.getProperty("simulation.outputDir"), "civil_war_probe.txt");
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(out))) {
            long warId = 0;
            boolean started = false;
            long[] tracked = {chi, chc};
            Map<Long, float[]> before = new java.util.HashMap<>();
            double[][] ledger = new double[2][6];
            for (int day = 0; day < days; day++) {
                this.snapshot(tracked, before);
                economyPipelines.advanceDay();
                this.account(tracked, before, ledger);
                long current = WarUtils.warBetween(this.ecsWorld, this.ecsConstants, chi, chc);
                if (current == 0) {
                    if (started) {
                        writer.printf("%s END owners CHI %d CHC %d%n", this.date(), this.owned(chi), this.owned(chc));
                        this.formations(writer, 0);
                        this.control(writer, 0);
                        break;
                    }
                    continue;
                }
                if (!started) {
                    started = true;
                    warId = current;
                    WarView war = this.ecsWorld.obtainEntityView(warId).getView(War.class);
                    writer.printf("%s START attacker %s defender %s goal %d%n", this.date(), this.name(war.attackerId()), this.name(war.defenderId()), war.goalType());
                    this.countries(writer, warId);
                }
                if (day % 7 == 0) {
                    WarView war = this.ecsWorld.obtainEntityView(warId).getView(War.class);
                    writer.printf("%s score %.1f battleScore A %.1f D %.1f battles %d occupied A %.1f/%.1f D %.1f/%.1f%n", this.date(), war.score(), war.attackerBattleScore(), war.defenderBattleScore(), war.battles(), war.attackerOccupied(), war.attackerValue(), war.defenderOccupied(), war.defenderValue());
                    for (int c = 0; c < 2; c++) {
                        CountryBudgetView budget = this.ecsWorld.obtainEntityView(tracked[c]).getView(CountryBudget.class);
                        double gap = budget.reservedNeeds() - budget.statePostNeeds() - budget.revenueTrend();
                        float spending = budget.spendingRatio();
                        double treasury = this.ecsWorld.obtainEntityView(tracked[c]).<CountryMarketView>getView(CountryMarket.class).treasury();
                        writer.printf("  army %s units %.0f strength %.1f | since load: battle damage %.1f rout lost %.1f other lost %.1f (units %.0f) added or reinforced %.1f | budget spending %.2f gap %.0f treasury %.0f%n",
                            c == 0 ? "CHI" : "CHC", ledger[c][5], this.armyStrength(tracked[c]), ledger[c][0], ledger[c][1], ledger[c][2], ledger[c][4], ledger[c][3], spending, gap, treasury);
                    }
                    writer.printf("  warSupport CHI %.1f CHC %.1f exhaustion CHI %.1f CHC %.1f%n", this.support(chi), this.support(chc), this.exhaustion(chi), this.exhaustion(chc));
                    this.control(writer, warId);
                    this.formations(writer, warId);
                    this.fronts(writer, warId);
                    this.battles(writer, warId);
                    writer.flush();
                }
            }
        }
    }

    private void snapshot(long[] tracked, Map<Long, float[]> before) {
        before.clear();
        long routed = this.ecsConstants.formationRouted();
        Query query = this.ecsWorld.query().with(UnitInstance.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                UnitInstanceMutView unit = iter.field(UnitInstance.class, 0).getMutView(i);
                long formationId = unit.formationId();
                if (formationId == 0 || !this.ecsWorld.obtainEntityView(formationId).has(Formation.class)) {
                    continue;
                }
                long countryId = this.ecsWorld.obtainEntityView(formationId).<FormationView>getView(Formation.class).countryId();
                for (int c = 0; c < tracked.length; c++) {
                    if (countryId == tracked[c]) {
                        before.put(iter.entity(i), new float[]{c, unit.strength(), this.ecsWorld.obtainEntityView(formationId).has(routed) ? 1f : 0f});
                    }
                }
            }
        });
        query.destruct();
    }

    private void account(long[] tracked, Map<Long, float[]> before, double[][] ledger) {
        Map<Long, float[]> after = new java.util.HashMap<>();
        this.snapshot(tracked, after);
        for (Map.Entry<Long, float[]> entry : before.entrySet()) {
            float[] previous = entry.getValue();
            double[] row = ledger[(int) previous[0]];
            float[] current = after.get(entry.getKey());
            if (current != null) {
                row[0] += Math.max(0f, previous[1] - current[1]);
                row[3] += Math.max(0f, current[1] - previous[1]);
            } else if (previous[2] > 0f) {
                row[1] += previous[1];
                row[4]++;
            } else {
                row[2] += previous[1];
                row[4]++;
            }
        }
        for (Map.Entry<Long, float[]> entry : after.entrySet()) {
            if (!before.containsKey(entry.getKey())) {
                ledger[(int) entry.getValue()[0]][3] += entry.getValue()[1];
            }
        }
        ledger[0][5] = 0;
        ledger[1][5] = 0;
        for (float[] current : after.values()) {
            ledger[(int) current[0]][5]++;
        }
    }

    private double armyStrength(long countryId) {
        double[] total = new double[1];
        Query query = this.ecsWorld.query().with(Formation.class).with(FormationStrength.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                if (iter.field(Formation.class, 0).<FormationMutView>getMutView(i).countryId() == countryId) {
                    total[0] += iter.field(FormationStrength.class, 1).<FormationStrengthMutView>getMutView(i).strength();
                }
            }
        });
        query.destruct();
        return total[0];
    }

    private void countries(PrintWriter writer, long warId) {
        Map<String, double[]> byCountry = new TreeMap<>();
        Query query = this.ecsWorld.query().with(Formation.class).with(FormationStrength.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                FormationMutView formation = iter.field(Formation.class, 0).getMutView(i);
                FormationStrengthMutView strength = iter.field(FormationStrength.class, 1).getMutView(i);
                if (formation.forceTypeTagId() != this.ecsConstants.landForceTag()) {
                    continue;
                }
                int side = WarUtils.side(this.ecsWorld, this.ecsConstants, formation.countryId(), warId);
                if (side == WarUtils.NO_SIDE) {
                    continue;
                }
                double[] row = byCountry.computeIfAbsent((side == WarUtils.ATTACKER ? "A " : "D ") + this.name(formation.countryId()), k -> new double[6]);
                row[0]++;
                row[1] += strength.units();
                row[2] += strength.strength();
                row[3] += strength.organisation() * strength.units();
                row[4] += strength.attack() * strength.units();
                row[5] += strength.defence() * strength.units();
            }
        });
        query.destruct();
        for (Map.Entry<String, double[]> entry : byCountry.entrySet()) {
            double[] row = entry.getValue();
            writer.printf("  country %s formations %.0f units %.0f strength %.1f organisation %.2f attack %.2f defence %.2f%n", entry.getKey(), row[0], row[1], row[2], row[3] / row[1], row[4] / row[1], row[5] / row[1]);
        }
    }

    private void control(PrintWriter writer, long warId) {
        long[] counts = new long[6];
        Query query = this.ecsWorld.query().with(Province.class).with(ProvinceMilitary.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                ProvinceMutView province = iter.field(Province.class, 0).getMutView(i);
                long controllerId = province.controllerId();
                long population = (long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount();
                int side;
                if (warId == 0) {
                    side = controllerId == this.ecsWorld.lookup("CHI") ? WarUtils.ATTACKER : controllerId == this.ecsWorld.lookup("CHC") ? WarUtils.DEFENDER : WarUtils.NO_SIDE;
                } else {
                    side = controllerId == 0 || controllerId == this.ecsConstants.rebels() ? WarUtils.NO_SIDE : WarUtils.side(this.ecsWorld, this.ecsConstants, controllerId, warId);
                }
                boolean held = WarUtils.guerrillaHeld(iter.field(ProvinceMilitary.class, 1).<ProvinceMilitaryMutView>getMutView(i).guerrillaId(), controllerId);
                if (side == WarUtils.ATTACKER) {
                    counts[0]++;
                    counts[1] += population;
                    counts[4] += held ? 1 : 0;
                } else if (side == WarUtils.DEFENDER) {
                    counts[2]++;
                    counts[3] += population;
                    counts[5] += held ? 1 : 0;
                }
            }
        });
        query.destruct();
        writer.printf("  control A %d provinces %.1f M D %d provinces %.1f M | guerrilla held A %d D %d%n", counts[0], counts[1] / 1e6, counts[2], counts[3] / 1e6, counts[4], counts[5]);
    }

    private void formations(PrintWriter writer, long warId) {
        int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        double[][] rows = new double[2][11];
        Query query = this.ecsWorld.query().with(Formation.class).with(FormationStrength.class).with(FormationAssignment.class).optional().build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                FormationMutView formation = iter.field(Formation.class, 0).getMutView(i);
                FormationStrengthMutView strength = iter.field(FormationStrength.class, 1).getMutView(i);
                if (formation.forceTypeTagId() != this.ecsConstants.landForceTag()) {
                    continue;
                }
                int side;
                if (warId == 0) {
                    side = formation.countryId() == this.ecsWorld.lookup("CHI") ? WarUtils.ATTACKER : formation.countryId() == this.ecsWorld.lookup("CHC") ? WarUtils.DEFENDER : WarUtils.NO_SIDE;
                } else {
                    side = WarUtils.side(this.ecsWorld, this.ecsConstants, formation.countryId(), warId);
                }
                if (side == WarUtils.NO_SIDE) {
                    continue;
                }
                double[] row = rows[side == WarUtils.ATTACKER ? 0 : 1];
                row[0]++;
                row[1] += strength.units();
                row[2] += strength.strength();
                row[3] += strength.organisation() * strength.units();
                long formationId = iter.entity(i);
                if (this.ecsWorld.obtainEntityView(formationId).has(FormationBattle.class)) {
                    row[4] += strength.strength();
                } else if (!iter.isSet(2)) {
                    row[5] += strength.strength();
                } else {
                    FormationAssignmentMutView assignment = iter.field(FormationAssignment.class, 2).getMutView(i);
                    boolean front = this.ecsWorld.isAlive(assignment.targetId()) && this.ecsWorld.obtainEntityView(assignment.targetId()).has(Front.class);
                    if (assignment.order() == WarUtils.ORDER_GUERRILLA) {
                        row[9] += strength.strength();
                    } else if (!front && assignment.order() == WarUtils.ORDER_ADVANCE) {
                        row[10] += strength.strength();
                    } else if (!WarUtils.arrived(assignment, formation.provinceId(), today)) {
                        row[6] += strength.strength();
                    } else if (!front) {
                        row[5] += strength.strength();
                    } else if (assignment.order() == WarUtils.ORDER_ADVANCE) {
                        row[7] += strength.strength();
                    } else {
                        row[8] += strength.strength();
                    }
                }
            }
        });
        query.destruct();
        for (int s = 0; s < 2; s++) {
            double[] row = rows[s];
            writer.printf("  formations %s %.0f units %.0f strength %.1f organisation %.2f | engaged %.1f garrison %.1f enRoute %.1f advance %.1f hold %.1f guerrilla %.1f antiGuerrilla %.1f%n", s == 0 ? "A" : "D", row[0], row[1], row[2], row[1] > 0 ? row[3] / row[1] : 0, row[4], row[5], row[6], row[7], row[8], row[9], row[10]);
        }
    }

    private void fronts(PrintWriter writer, long warId) {
        for (int k = 0; ; k++) {
            long frontId = this.ecsWorld.obtainEntityView(warId).target(this.ecsConstants.warFront(), k);
            if (frontId == 0) {
                break;
            }
            FrontMutView front = this.ecsWorld.obtainEntityView(frontId).getMutView(Front.class);
            writer.printf("  front %d provinces A %d D %d strength A %.1f D %.1f advancing A %.1f (%d u) D %.1f (%d u) progress A %.2f D %.2f%n", k, front.attackerProvinces(), front.defenderProvinces(), front.attackerStrength(), front.defenderStrength(), front.attackerAdvancing(), front.attackerAdvancingUnits(), front.defenderAdvancing(), front.defenderAdvancingUnits(), front.attackerProgress(), front.defenderProgress());
        }
    }

    private void battles(PrintWriter writer, long warId) {
        int[] counts = new int[2];
        Query query = this.ecsWorld.query().with(Battle.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                BattleMutView battle = iter.field(Battle.class, 0).getMutView(i);
                if (battle.warId() == warId) {
                    counts[battle.warAttackerAttacks() ? 0 : 1]++;
                }
            }
        });
        query.destruct();
        writer.printf("  battles in progress: A attacks %d, D attacks %d%n", counts[0], counts[1]);
    }

    private int owned(long countryId) {
        int[] count = new int[1];
        Query query = this.ecsWorld.query().with(Province.class).with(Routes.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                if (iter.field(Province.class, 0).<ProvinceMutView>getMutView(i).ownerId() == countryId) {
                    count[0]++;
                }
            }
        });
        query.destruct();
        return count[0];
    }

    private float support(long countryId) {
        return this.ecsWorld.obtainEntityView(countryId).<com.populaire.projetguerrefroide.component.CountryWarSupportView>getView(com.populaire.projetguerrefroide.component.CountryWarSupport.class).value();
    }

    private float exhaustion(long countryId) {
        return this.ecsWorld.obtainEntityView(countryId).<com.populaire.projetguerrefroide.component.CountryExhaustionView>getView(com.populaire.projetguerrefroide.component.CountryExhaustion.class).value();
    }

    private String name(long countryId) {
        return countryId == 0 ? "-" : this.ecsWorld.obtainEntity(countryId).name();
    }

    private String date() {
        return LocalDate.ofEpochDay(PoliticsUtils.today(this.ecsWorld, this.ecsConstants)).toString();
    }
}
