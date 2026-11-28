package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.protocol.request.MapMode;
import com.populaire.projetguerrefroide.protocol.LoadingStage;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.command.BuildBuildingCommand;
import com.populaire.projetguerrefroide.protocol.command.ChoosePlayerCountryCommand;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticActionCommand;
import com.populaire.projetguerrefroide.protocol.command.EnactLawCommand;
import com.populaire.projetguerrefroide.protocol.command.ExpandBuildingCommand;
import com.populaire.projetguerrefroide.protocol.command.SuspendBuildingCommand;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.protocol.request.Request;
import com.populaire.projetguerrefroide.protocol.request.RequestBoard;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.request.Response;
import com.populaire.projetguerrefroide.protocol.request.SortType;
import com.populaire.projetguerrefroide.protocol.response.*;
import com.populaire.projetguerrefroide.simulation.command.CommandJournal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.lang.management.ManagementFactory;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SimulationRuntimeTest {
    private static final LocalDate START_DATE = LocalDate.of(1946, 1, 1);
    private static final long NANOS_PER_TICK_AT_MAX_SPEED = 100_000_000L;
    private static final int TICKS = 12;
    private static final String PLAYER_COUNTRY = "USA";
    private static final long MAX_BYTES_PER_REQUEST = 16 * 1024;

    @BeforeAll
    public void setUp() {
        TestGdxFiles.install();
    }

    @Test
    public void replayIsIndependentOfClockCadence() {
        Run regular = this.play(NANOS_PER_TICK_AT_MAX_SPEED);
        Run irregular = this.play(37_000_000L);
        assertEquals(TICKS, regular.ticks);
        assertEquals(regular.ticks, irregular.ticks);
        assertEquals(regular.journal, irregular.journal);
        assertEquals(regular.digest, irregular.digest);
    }

    @Test
    public void servingRequestsAllocatesLittle() {
        FakeClock clock = new FakeClock();
        SimulationRuntime runtime = SimulationRuntime.inline(START_DATE, false, clock::now);
        runtime.start();
        assertEquals(LoadingStage.READY, runtime.loadingStage());
        Catalog catalog = runtime.catalog();
        int playerIndex = this.countryIndex(catalog, PLAYER_COUNTRY);
        runtime.send(new ChoosePlayerCountryCommand(catalog.countries().entityId(playerIndex)));
        runtime.pump();

        RequestBoard board = runtime.requests();
        Request<RegionsBuildings> regions = board.register(new Request<>(RequestKind.REGIONS_BUILDINGS, new RegionsBuildings(), new RegionsBuildings()));
        regions.params().option(SortType.POPULATION.ordinal());
        this.serve(runtime, regions);
        long buildingId = regions.response().buildingId(0);
        int provinceIndex = catalog.provinces().indexOfColor(catalog.provinces().color(0));
        List<Request<? extends Response>> requests = List.of(
            regions,
            this.request(board, RequestKind.COUNTRY_OVERVIEW, new CountryOverview(), new CountryOverview(), -1, 0, 0),
            this.request(board, RequestKind.COUNTRY_SUMMARY, new CountrySummary(), new CountrySummary(), playerIndex, 0, 0),
            this.request(board, RequestKind.PROVINCE_DETAILS, new ProvinceDetails(), new ProvinceDetails(), provinceIndex, 0, 0),
            this.request(board, RequestKind.PROVINCE_HOVER, new ProvinceHover(), new ProvinceHover(), provinceIndex, 0, 0),
            this.request(board, RequestKind.BUILDING_DETAILS, new BuildingDetails(), new BuildingDetails(), -1, buildingId, 0),
            this.request(board, RequestKind.POLITICAL_MAP, new PoliticalMap(), new PoliticalMap(), -1, 0, 0),
            this.request(board, RequestKind.MAP_MODE_COLORS, new MapModeColors(), new MapModeColors(), -1, 0, MapMode.POPULATION.ordinal()),
            this.request(board, RequestKind.MAP_BUILDINGS, new MapBuildings(), new MapBuildings(), -1, 0, 0),
            this.request(board, RequestKind.STATE_FINANCES, new StateFinances(), new StateFinances(), -1, 0, 0),
            this.request(board, RequestKind.NATIONAL_MARKET, new NationalMarket(), new NationalMarket(), -1, 0, 0),
            this.request(board, RequestKind.BUILDABLE_BUILDINGS, new BuildableBuildings(), new BuildableBuildings(), regions.response().regionIndex(0), 0, 0),
            this.request(board, RequestKind.DIPLOMACY_DETAILS, new DiplomacyDetails(), new DiplomacyDetails(), this.countryIndex(catalog, "ENG"), 0, 0));

        com.sun.management.ThreadMXBean threads = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        StringBuilder report = new StringBuilder("Bytes allocated per served request (after warm-up):");
        long worst = 0;
        for (Request<? extends Response> request : requests) {
            for (int i = 0; i < 50; i++) {
                this.serve(runtime, request);
            }
            int rounds = 200;
            long before = threads.getCurrentThreadAllocatedBytes();
            for (int i = 0; i < rounds; i++) {
                this.serve(runtime, request);
            }
            long perRequest = (threads.getCurrentThreadAllocatedBytes() - before) / rounds;
            worst = Math.max(worst, perRequest);
            report.append(System.lineSeparator()).append("  ").append(request.kind()).append(" : ").append(perRequest);
        }
        System.out.println(report);
        runtime.shutdown();
        assertEquals(LoadingStage.CLOSED, runtime.loadingStage());
        assertTrue(worst < MAX_BYTES_PER_REQUEST, report.toString());
    }

    @Test
    public void economyPanelPagesServeThePlayerCountry() {
        FakeClock clock = new FakeClock();
        SimulationRuntime runtime = SimulationRuntime.inline(START_DATE, false, clock::now);
        runtime.start();
        Catalog catalog = runtime.catalog();
        int playerIndex = this.countryIndex(catalog, PLAYER_COUNTRY);
        runtime.send(new ChoosePlayerCountryCommand(catalog.countries().entityId(playerIndex)));
        runtime.pump();
        runtime.requestSpeed(5);
        runtime.requestPaused(false);
        while (runtime.header().tick() < 3) {
            clock.advance(NANOS_PER_TICK_AT_MAX_SPEED);
            runtime.pump();
        }
        runtime.requestPaused(true);
        runtime.pump();

        RequestBoard board = runtime.requests();
        Request<RegionsBuildings> regions = board.register(new Request<>(RequestKind.REGIONS_BUILDINGS, new RegionsBuildings(), new RegionsBuildings()));
        Request<StateFinances> finances = this.request(board, RequestKind.STATE_FINANCES, new StateFinances(), new StateFinances(), -1, 0, 0);
        Request<NationalMarket> market = this.request(board, RequestKind.NATIONAL_MARKET, new NationalMarket(), new NationalMarket(), -1, 0, 0);
        this.serve(runtime, regions);
        this.serve(runtime, finances);
        this.serve(runtime, market);
        StateFinances budget = finances.response();
        System.out.printf("%s day 3: income %.0f (taxes %.0f, tariffs %.0f, profits %.0f), fixed %.0f, services %.0f, balance %.0f, treasury %.0f, debt %.0f, inflation %.4f, sites %d%n",
            PLAYER_COUNTRY, budget.income(), budget.taxes(), budget.tariffs(), budget.stateProfits(), budget.fixedExpenses(), budget.publicServices(),
            budget.balance(), budget.treasury(), budget.publicDebt(), budget.inflation(), budget.siteCount());
        assertTrue(budget.found());
        assertTrue(budget.income() > 0.0);
        assertEquals(catalog.goods().size(), market.response().count());

        int regionIndex = regions.response().regionIndex(0);
        Request<BuildableBuildings> buildable = this.request(board, RequestKind.BUILDABLE_BUILDINGS, new BuildableBuildings(), new BuildableBuildings(), regionIndex, 0, 0);
        this.serve(runtime, buildable);
        BuildableBuildings choices = buildable.response();
        assertTrue(choices.found());
        assertTrue(choices.count() > 0);
        int buildingType = choices.buildingType(0);
        runtime.send(new BuildBuildingCommand(catalog.regions().entityId(regionIndex), catalog.buildingTypes().entityId(buildingType)));
        runtime.pump();
        assertEquals(choices.allowed(), runtime.journal().entries().getLast().accepted());
        this.serve(runtime, buildable);
        boolean stillOffered = false;
        for (int building = 0; building < buildable.response().count(); building++) {
            stillOffered |= buildable.response().buildingType(building) == buildingType;
        }
        assertEquals(!choices.allowed(), stillOffered);
        runtime.send(new BuildBuildingCommand(catalog.regions().entityId(regionIndex), catalog.buildingTypes().entityId(buildingType)));
        runtime.pump();
        assertFalse(runtime.journal().entries().getLast().accepted());
        runtime.shutdown();
    }

    @Test
    public void diplomacyPanelServesThePlayerCountry() {
        FakeClock clock = new FakeClock();
        SimulationRuntime runtime = SimulationRuntime.inline(START_DATE, false, clock::now);
        runtime.start();
        Catalog catalog = runtime.catalog();
        int playerIndex = this.countryIndex(catalog, PLAYER_COUNTRY);
        runtime.send(new ChoosePlayerCountryCommand(catalog.countries().entityId(playerIndex)));
        runtime.pump();
        int england = this.countryIndex(catalog, "ENG");
        int communistChina = this.countryIndex(catalog, "CHC");
        RequestBoard board = runtime.requests();
        Request<DiplomacyDetails> diplomacy = this.request(board, RequestKind.DIPLOMACY_DETAILS, new DiplomacyDetails(), new DiplomacyDetails(), england, 0, 0);
        this.serve(runtime, diplomacy);
        DiplomacyDetails details = diplomacy.response();
        assertTrue(details.found());
        assertEquals(playerIndex, details.playerIndex());
        assertEquals(6, catalog.continents().size());
        assertEquals(england, details.selectedIndex());
        assertEquals(135, details.selectedRelation());
        assertTrue((details.selectedLinks() & DiplomacyDetails.LINK_OUR_ACCESS) != 0);
        assertEquals(DiplomacyDetails.DEPENDENCY_NONE, details.selectedDependency());
        assertTrue(details.selectedSubjectCount() > 30);
        assertEquals(DiplomaticRefusal.NO_INFLUENCE.ordinal(), details.actionRefusal(DiplomaticAction.PROPOSE_ALLIANCE));
        assertTrue(details.actionAccepts(DiplomaticAction.PROPOSE_ALLIANCE));
        assertEquals(80, details.actionAcceptedChange(DiplomaticAction.PROPOSE_ALLIANCE));
        assertEquals(-50, details.actionDeclinedChange(DiplomaticAction.PROPOSE_ALLIANCE));
        assertEquals(DiplomaticRefusal.ALREADY_DONE.ordinal(), details.actionRefusal(DiplomaticAction.RECOGNISE));
        for (int position = 1; position < details.relationCount(); position++) {
            assertTrue(details.relationValue(position - 1) >= details.relationValue(position));
        }
        boolean chinaFound = false;
        for (int row = 0; row < details.rowCount(); row++) {
            assertTrue(details.rowCountry(row) != playerIndex);
            if (details.rowCountry(row) == communistChina) {
                chinaFound = true;
                assertTrue((details.rowLinks(row) & DiplomacyDetails.LINK_WE_DO_NOT_RECOGNISE) != 0);
            }
        }
        assertTrue(chinaFound);

        Request<DiplomacyDetails> fallback = this.request(board, RequestKind.DIPLOMACY_DETAILS, new DiplomacyDetails(), new DiplomacyDetails(), -1, 0, 0);
        this.serve(runtime, fallback);
        assertTrue(fallback.response().selectedIndex() >= 0);
        runtime.send(new DiplomaticActionCommand(DiplomaticAction.IMPROVE_RELATION, catalog.countries().entityId(england)));
        runtime.pump();
        assertFalse(runtime.journal().entries().getLast().accepted());
    }

    @Test
    public void politicsPanelServesThePlayerCountry() {
        FakeClock clock = new FakeClock();
        SimulationRuntime runtime = SimulationRuntime.inline(START_DATE, false, clock::now);
        runtime.start();
        Catalog catalog = runtime.catalog();
        int playerIndex = this.countryIndex(catalog, PLAYER_COUNTRY);
        runtime.send(new ChoosePlayerCountryCommand(catalog.countries().entityId(playerIndex)));
        runtime.pump();
        runtime.requestSpeed(5);
        runtime.requestPaused(false);
        while (runtime.header().tick() < 3) {
            clock.advance(NANOS_PER_TICK_AT_MAX_SPEED);
            runtime.pump();
        }
        runtime.requestPaused(true);
        runtime.pump();
        int tradePolicy = -1;
        for (int g = 0; g < catalog.lawGroups().size(); g++) {
            if (catalog.lawGroups().nameId(g).equals("trade_policy")) {
                tradePolicy = g;
            }
        }
        RequestBoard board = runtime.requests();
        Request<PoliticsDetails> politics = this.request(board, RequestKind.POLITICS_DETAILS, new PoliticsDetails(), new PoliticsDetails(), tradePolicy, 0, 0);
        this.serve(runtime, politics);
        PoliticsDetails details = politics.response();
        assertTrue(details.found());
        assertEquals(playerIndex, details.countryIndex());
        assertEquals(catalog.ideologies().size(), details.ideologyCount());
        float total = 0f;
        for (int i = 0; i < details.ideologyCount(); i++) {
            total += details.popularity(i);
        }
        assertEquals(1f, total, 0.01f);
        assertEquals("social_liberal_idolg", catalog.ideologies().nameId(details.rulingIdeologyIndex()));
        assertEquals("Harry S. Truman", catalog.ministers().nameId(details.headOfGovernmentIndex()));
        assertEquals(LocalDate.of(1948, 11, 2).toEpochDay(), details.nextElectionDay());
        int enactable = -1;
        for (int position = 0; position < details.groupLawCount(); position++) {
            assertEquals(tradePolicy, catalog.lawGroupIndex(details.groupLawIndex(position)));
            if (details.groupLawIndex(position) == details.activeLawIndex(tradePolicy)) {
                assertEquals(PoliticsDetails.LAW_ACTIVE, details.groupLawState(position));
            } else if (details.groupLawState(position) == PoliticsDetails.LAW_ENACTABLE && enactable < 0) {
                enactable = details.groupLawIndex(position);
            }
        }
        assertTrue(enactable >= 0);
        runtime.send(new EnactLawCommand(catalog.laws().entityId(enactable)));
        runtime.pump();
        assertTrue(runtime.journal().entries().getLast().accepted());
        this.serve(runtime, politics);
        assertEquals(enactable, politics.response().enactingLawIndex());
        for (int position = 0; position < politics.response().groupLawCount(); position++) {
            int state = politics.response().groupLawState(position);
            assertFalse(state == PoliticsDetails.LAW_ENACTABLE);
            assertTrue(politics.response().groupLawSupportFor(position) + politics.response().groupLawSupportAgainst(position) <= 1.0001f);
        }
        assertEquals(enactable, politics.response().enactingLawIndex());
        assertTrue(politics.response().enactingSupportFor() > 0f || politics.response().enactingSupportAgainst() > 0f);
        for (int group = 0; group < catalog.lawGroups().size(); group++) {
            Request<PoliticsDetails> groupLaws = this.request(board, RequestKind.POLITICS_DETAILS, new PoliticsDetails(), new PoliticsDetails(), group, 0, 0);
            this.serve(runtime, groupLaws);
            PoliticsDetails laws = groupLaws.response();
            assertEquals(group, laws.selectedLawGroupIndex());
            for (int position = 0; position < laws.groupLawCount(); position++) {
                int lawIndex = laws.groupLawIndex(position);
                if (laws.groupLawState(position) == PoliticsDetails.LAW_MISSING_TECHNOLOGY) {
                    boolean missing = false;
                    for (int r = 0; r < catalog.lawTable().requirementCount(lawIndex); r++) {
                        missing |= laws.groupLawRequirementMissing(position, r);
                    }
                    assertTrue(missing, catalog.laws().nameId(lawIndex));
                }
                if (laws.groupLawState(position) == PoliticsDetails.LAW_INCOMPATIBLE && laws.groupLawGovernmentIndex(position) >= 0) {
                    assertTrue(laws.groupLawConflictCount(position) > 0, catalog.laws().nameId(lawIndex));
                }
            }
        }
        int start = runtime.header().tick();
        runtime.requestPaused(false);
        while (runtime.header().tick() < start + 130) {
            clock.advance(NANOS_PER_TICK_AT_MAX_SPEED);
            runtime.pump();
        }
        runtime.requestPaused(true);
        runtime.pump();
        this.serve(runtime, politics);
        assertEquals(-1, politics.response().enactingLawIndex());
        assertEquals(enactable, politics.response().lastEnactedLawIndex());
        assertTrue(politics.response().lastEnactmentDay() != 0);
        boolean notified = false;
        while (runtime.events().poll()) {
            if (runtime.events().kind() == EventKind.LAW_ENACTED || runtime.events().kind() == EventKind.LAW_REJECTED) {
                assertEquals(catalog.laws().entityId(enactable), runtime.events().first());
                assertEquals(politics.response().lastEnactmentPassed(), runtime.events().kind() == EventKind.LAW_ENACTED);
                notified = true;
            }
        }
        assertTrue(notified);
        runtime.shutdown();
    }

    private <R extends Response> Request<R> request(RequestBoard board, RequestKind kind, R first, R second, int index, long id, int option) {
        Request<R> request = board.register(new Request<>(kind, first, second));
        request.params().index(index).id(id).option(option);
        return request;
    }

    private Run play(long nanosPerPump) {
        FakeClock clock = new FakeClock();
        SimulationRuntime runtime = SimulationRuntime.inline(START_DATE, false, clock::now);
        runtime.start();
        assertEquals(LoadingStage.READY, runtime.loadingStage());
        Catalog catalog = runtime.catalog();
        int playerIndex = this.countryIndex(catalog, PLAYER_COUNTRY);
        runtime.send(new ChoosePlayerCountryCommand(catalog.countries().entityId(playerIndex)));
        runtime.pump();

        RequestBoard board = runtime.requests();
        Request<RegionsBuildings> regions = board.register(new Request<>(RequestKind.REGIONS_BUILDINGS, new RegionsBuildings(), new RegionsBuildings()));
        Request<CountryOverview> overview = board.register(new Request<>(RequestKind.COUNTRY_OVERVIEW, new CountryOverview(), new CountryOverview()));
        this.serve(runtime, regions);
        long expanded = regions.response().buildingId(0);
        long suspended = regions.response().buildingId(1);

        runtime.requestSpeed(5);
        runtime.requestPaused(false);
        boolean expandSent = false;
        boolean suspendSent = false;
        while (runtime.header().tick() < TICKS) {
            int tick = runtime.header().tick();
            if (tick == 2 && !expandSent) {
                runtime.send(new ExpandBuildingCommand(expanded));
                expandSent = true;
            }
            if (tick == 5 && !suspendSent) {
                runtime.send(new SuspendBuildingCommand(suspended));
                suspendSent = true;
            }
            clock.advance(nanosPerPump);
            runtime.pump();
        }
        runtime.requestPaused(true);
        runtime.pump();
        this.serve(runtime, regions);
        this.serve(runtime, overview);

        StringBuilder digest = new StringBuilder();
        RegionsBuildings result = regions.response();
        digest.append(overview.response().population()).append(';');
        for (int building = 0; building < result.buildingCount(); building++) {
            digest.append(result.buildingId(building)).append(':')
                .append(result.buildingSize(building)).append(':')
                .append(result.buildingLevelsQueued(building)).append(':')
                .append(result.buildingWorkers(building)).append(':')
                .append(Float.floatToIntBits(result.buildingProduction(building))).append(':')
                .append(result.buildingSuspended(building)).append(';');
        }
        StringBuilder journal = new StringBuilder();
        for (CommandJournal.Entry entry : runtime.journal().entries()) {
            journal.append(entry.tick()).append(' ').append(entry.command()).append(' ').append(entry.accepted()).append(';');
        }
        Run run = new Run(runtime.header().tick(), journal.toString(), digest.toString());
        runtime.shutdown();
        return run;
    }

    private void serve(SimulationRuntime runtime, Request<?> request) {
        assertTrue(runtime.requests().submit(request));
        runtime.requests().flush();
        runtime.pump();
        assertTrue(request.receive());
    }

    private int countryIndex(Catalog catalog, String nameId) {
        for (int index = 0; index < catalog.countries().size(); index++) {
            if (nameId.equals(catalog.countries().nameId(index))) {
                return index;
            }
        }
        throw new IllegalStateException("Country not found: " + nameId);
    }

    private record Run(int ticks, String journal, String digest) {
    }

    private static final class FakeClock {
        private long now = 1_000_000_000L;

        long now() {
            return this.now;
        }

        void advance(long nanos) {
            this.now += nanos;
        }
    }
}
