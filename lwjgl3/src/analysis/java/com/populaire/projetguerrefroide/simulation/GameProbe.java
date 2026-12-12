package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.HeadlessGdxFiles;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.EventSettings;
import com.populaire.projetguerrefroide.component.EventSettingsMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerView;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GameProbe {
    private World ecsWorld;
    private EcsConstants ecsConstants;

    public static void main(String[] args) throws IOException {
        GameProbe probe = new GameProbe();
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
        long seed = Long.getLong("probe.seed", 0L);
        if (seed != 0) {
            this.ecsWorld.obtainEntityView(this.ecsConstants.eventSettings()).<EventSettingsMutView>getMutView(EventSettings.class).seed(seed);
        }
        int days = Integer.getInteger("probe.days", 1461);
        Path out = Path.of(System.getProperty("simulation.outputDir"), "game_probe_" + seed + ".txt");
        Map<Long, String> alive = new HashMap<>();
        Map<Long, int[]> battles = new HashMap<>();
        Map<Long, long[]> previousAssignments = new HashMap<>();
        Map<String, Integer> retargets = new java.util.TreeMap<>();
        Set<Long> frontTargets = new HashSet<>();
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(out))) {
            long totalNanos = 0;
            long maxNanos = 0;
            int battleDays = 0;
            int routs = 0;
            for (int day = 0; day < days; day++) {
                long start = System.nanoTime();
                economyPipelines.advanceDay();
                long nanos = System.nanoTime() - start;
                if (day > 0) {
                    totalNanos += nanos;
                    maxNanos = Math.max(maxNanos, nanos);
                }
                Set<Long> now = new HashSet<>();
                Query query = this.ecsWorld.query().with(War.class).build();
                query.iter(iter -> {
                    for (int i = 0; i < iter.count(); i++) {
                        long warId = iter.entity(i);
                        WarView war = iter.field(War.class, 0).getMutView(i);
                        now.add(warId);
                        String label = this.name(war.attackerId()) + " vs " + this.name(war.defenderId()) + " goal " + war.goalType();
                        if (!alive.containsKey(warId)) {
                            alive.put(warId, label);
                            writer.printf("%s START %s%n", this.date(), label);
                        }
                        battles.put(warId, new int[]{war.battles(), Math.round(war.score())});
                    }
                });
                query.destruct();
                for (Long warId : new HashSet<>(alive.keySet())) {
                    if (!now.contains(warId)) {
                        int[] last = battles.get(warId);
                        writer.printf("%s END %s battles %d score %d%n", this.date(), alive.remove(warId), last[0], last[1]);
                    }
                }
                this.countRetargets(previousAssignments, retargets, frontTargets);
                int activeBattles = this.ecsWorld.count(Battle.class);
                routs += this.ecsWorld.count(this.ecsConstants.formationRouted());
                if (activeBattles > 0) {
                    battleDays++;
                }
                if (day % 30 == 0) {
                    WarLedgerView ledger = this.ecsWorld.obtainEntityView(this.ecsConstants.warLedger()).getView(WarLedger.class);
                    int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
                    int[] formations = new int[4];
                    Query formationQuery = this.ecsWorld.query().with(Formation.class).with(FormationAssignment.class).optional().build();
                    formationQuery.iter(iter -> {
                        for (int i = 0; i < iter.count(); i++) {
                            if (!iter.isSet(1)) {
                                formations[0]++;
                                continue;
                            }
                            FormationAssignmentView assignment = iter.field(FormationAssignment.class, 1).getMutView(i);
                            if (assignment.arrivalDay() == WarUtils.UNREACHABLE) {
                                formations[3]++;
                            } else if (assignment.arrivalDay() > today) {
                                formations[1]++;
                            } else {
                                formations[2]++;
                            }
                        }
                    });
                    formationQuery.destruct();
                    writer.printf("%s wars %d fronts %d battles %d controlChanges %d ownershipChanges %d free %d enRoute %d arrived %d unreachable %d routs %d day %.1f ms%n", this.date(), now.size(), this.ecsWorld.count(Front.class), activeBattles, ledger.controlChanges(), ledger.ownershipChanges(), formations[0], formations[1], formations[2], formations[3], routs, nanos / 1e6);
                    writer.printf("  retargets %s%n", retargets);
                    writer.printf("  placement %s%n", this.placement());
                    retargets.clear();
                    writer.flush();
                }
            }
            for (Map.Entry<Long, String> entry : alive.entrySet()) {
                int[] last = battles.get(entry.getKey());
                writer.printf("STILL %s battles %d score %d%n", entry.getValue(), last[0], last[1]);
            }
            Query unreachableQuery = this.ecsWorld.query().with(Formation.class).with(FormationAssignment.class).build();
            unreachableQuery.iter(iter -> {
                for (int i = 0; i < iter.count(); i++) {
                    FormationAssignmentView assignment = iter.field(FormationAssignment.class, 1).getMutView(i);
                    if (assignment.arrivalDay() != WarUtils.UNREACHABLE) {
                        continue;
                    }
                    long countryId = iter.field(Formation.class, 0).<com.populaire.projetguerrefroide.component.FormationMutView>getMutView(i).countryId();
                    long provinceId = iter.field(Formation.class, 0).<com.populaire.projetguerrefroide.component.FormationMutView>getMutView(i).provinceId();
                    long targetId = assignment.targetId();
                    boolean front = this.ecsWorld.obtainEntityView(targetId).has(Front.class);
                    writer.printf("UNREACHABLE %s formation in %s (%s) -> %s %s order %d%n", this.name(countryId), this.ecsWorld.obtainEntity(provinceId).name(), this.name(this.ecsWorld.obtainEntityView(provinceId).<com.populaire.projetguerrefroide.component.ProvinceView>getView(com.populaire.projetguerrefroide.component.Province.class).ownerId()), front ? "front" : "region", this.ecsWorld.obtainEntity(targetId).name(), assignment.order());
                }
            });
            unreachableQuery.destruct();
            writer.printf("summary: %d days, days with battles %d, day avg %.1f ms max %.1f ms%n", days, battleDays, totalNanos / 1e6 / (days - 1), maxNanos / 1e6);
        }
    }

    private void countRetargets(Map<Long, long[]> previous, Map<String, Integer> retargets, Set<Long> frontTargets) {
        int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        Map<Long, long[]> current = new HashMap<>();
        Query query = this.ecsWorld.query().with(Formation.class).with(FormationAssignment.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                FormationAssignmentView assignment = iter.field(FormationAssignment.class, 1).getMutView(i);
                current.put(iter.entity(i), new long[]{assignment.targetId(), assignment.arrivalDay(), assignment.order()});
                if (this.ecsWorld.isAlive(assignment.targetId()) && this.ecsWorld.obtainEntityView(assignment.targetId()).has(Front.class)) {
                    frontTargets.add(assignment.targetId());
                }
            }
        });
        query.destruct();
        for (Map.Entry<Long, long[]> entry : current.entrySet()) {
            long[] before = previous.get(entry.getKey());
            long[] now = entry.getValue();
            if (now[1] > today && (before == null || before[1] != now[1])) {
                int trip = (int) (now[1] - today);
                retargets.merge(trip <= 7 ? "trip<=7" : trip <= 21 ? "trip8-21" : trip <= 60 ? "trip22-60" : "trip>60", 1, Integer::sum);
            }
            if (before == null) {
                retargets.merge("new", 1, Integer::sum);
                continue;
            }
            if (before[0] == now[0]) {
                continue;
            }
            boolean fromFront = frontTargets.contains(before[0]);
            boolean toFront = frontTargets.contains(now[0]);
            boolean gone = !this.ecsWorld.isAlive(before[0]) || (fromFront && this.frontEmpty(before[0]));
            String key = gone ? "merged" : (fromFront ? "front" : "region") + ">" + (toFront ? "front" : "region");
            if (before[1] > today - 1) {
                key += "(midway)";
            }
            retargets.merge(key, 1, Integer::sum);
        }
        for (Long formationId : previous.keySet()) {
            if (!current.containsKey(formationId)) {
                long[] before = previous.get(formationId);
                String reason = !this.ecsWorld.isAlive(formationId) ? "destroyed"
                    : !this.ecsWorld.isAlive(before[0]) ? "dropped:targetDead"
                    : frontTargets.contains(before[0]) && this.frontEmpty(before[0]) ? "dropped:frontGone"
                    : before[1] == WarUtils.PENDING ? "dropped:pending"
                    : before[1] > today - 1 ? "dropped:enRoute" : "dropped:arrived";
                retargets.merge(reason, 1, Integer::sum);
            }
        }
        previous.clear();
        previous.putAll(current);
    }

    private Map<String, Integer> placement() {
        int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        long onFront = this.ecsConstants.onFront();
        Map<String, Integer> counts = new java.util.TreeMap<>();
        Query query = this.ecsWorld.query().with(Formation.class).with(FormationAssignment.class).build();
        query.iter(iter -> {
            for (int i = 0; i < iter.count(); i++) {
                FormationAssignmentView assignment = iter.field(FormationAssignment.class, 1).getMutView(i);
                long targetId = assignment.targetId();
                if (!this.ecsWorld.isAlive(targetId) || !this.ecsWorld.obtainEntityView(targetId).has(Front.class)) {
                    continue;
                }
                long provinceId = iter.field(Formation.class, 0).<com.populaire.projetguerrefroide.component.FormationMutView>getMutView(i).provinceId();
                long destinationId = assignment.destinationId();
                boolean arrived = assignment.arrivalDay() != WarUtils.PENDING && assignment.arrivalDay() <= today;
                String key;
                if (arrived) {
                    key = this.ecsWorld.obtainEntityView(provinceId).has(onFront, targetId) ? "arrived:onLine" : "arrived:offLine";
                } else if (destinationId == 0) {
                    key = "pending";
                } else {
                    key = this.ecsWorld.obtainEntityView(destinationId).has(onFront, targetId) ? "enRoute:destinationOnLine" : "enRoute:destinationOffLine";
                }
                counts.merge(key, 1, Integer::sum);
            }
        });
        query.destruct();
        return counts;
    }

    private boolean frontEmpty(long frontId) {
        com.populaire.projetguerrefroide.component.FrontView front = this.ecsWorld.obtainEntityView(frontId).getView(Front.class);
        return front.attackerProvinces() + front.defenderProvinces() == 0;
    }

    private String name(long countryId) {
        return countryId == 0 ? "-" : this.ecsWorld.obtainEntity(countryId).name();
    }

    private String date() {
        return LocalDate.ofEpochDay(PoliticsUtils.today(this.ecsWorld, this.ecsConstants)).toString();
    }
}
