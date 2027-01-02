package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.request.Request;
import com.populaire.projetguerrefroide.protocol.request.RequestBoard;
import com.populaire.projetguerrefroide.protocol.response.*;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.event.EventEngine;

public final class RequestService {
    private final CountryOverviewHandler countryOverview;
    private final CountrySummaryHandler countrySummary;
    private final CountryRankingsHandler countryRankings;
    private final ProvinceDetailsHandler provinceDetails;
    private final ProvinceHoverHandler provinceHover;
    private final RegionsBuildingsHandler regionsBuildings;
    private final BuildingDetailsHandler buildingDetails;
    private final PoliticalMapHandler politicalMap;
    private final MapModeColorsHandler mapModeColors;
    private final MapBuildingsHandler mapBuildings;
    private final StateFinancesHandler stateFinances;
    private final NationalMarketHandler nationalMarket;
    private final BuildableBuildingsHandler buildableBuildings;
    private final ProductionOverviewHandler productionOverview;
    private final WarDetailsHandler warDetails;
    private final PoliticsDetailsHandler politicsDetails;
    private final DiplomacyDetailsHandler diplomacyDetails;
    private final CountryEventsHandler countryEvents;
    private final CountryModifiersHandler countryModifiers;
    private final MilitaryOverviewHandler militaryOverview;
    private final FormationRoutesHandler formationRoutes;
    private final FleetRangeHandler fleetRange;
    private final BattleDetailsHandler battleDetails;
    private final MapForcesHandler mapForces;

    public RequestService(SimulationContext simulationContext, SimulationState state, SimulationHeader header, EventEngine eventEngine) {
        this.countryOverview = new CountryOverviewHandler(simulationContext, state, header);
        this.countrySummary = new CountrySummaryHandler(simulationContext, state, header);
        this.countryRankings = new CountryRankingsHandler(simulationContext, state, header);
        this.provinceDetails = new ProvinceDetailsHandler(simulationContext, state, header);
        this.provinceHover = new ProvinceHoverHandler(simulationContext, state, header);
        this.regionsBuildings = new RegionsBuildingsHandler(simulationContext, state, header);
        this.buildingDetails = new BuildingDetailsHandler(simulationContext, state, header);
        this.politicalMap = new PoliticalMapHandler(simulationContext, state, header);
        this.mapModeColors = new MapModeColorsHandler(simulationContext, state, header);
        this.mapBuildings = new MapBuildingsHandler(simulationContext, state, header);
        this.stateFinances = new StateFinancesHandler(simulationContext, state, header);
        this.nationalMarket = new NationalMarketHandler(simulationContext, state, header);
        this.buildableBuildings = new BuildableBuildingsHandler(simulationContext, state, header);
        this.productionOverview = new ProductionOverviewHandler(simulationContext, state, header);
        this.warDetails = new WarDetailsHandler(simulationContext, state, header);
        this.politicsDetails = new PoliticsDetailsHandler(simulationContext, state, header);
        this.diplomacyDetails = new DiplomacyDetailsHandler(simulationContext, state, header, eventEngine);
        this.countryEvents = new CountryEventsHandler(simulationContext, state, header, eventEngine);
        this.countryModifiers = new CountryModifiersHandler(simulationContext, state, header);
        this.militaryOverview = new MilitaryOverviewHandler(simulationContext, state, header);
        this.formationRoutes = new FormationRoutesHandler(simulationContext, state, header);
        this.fleetRange = new FleetRangeHandler(simulationContext, state, header);
        this.battleDetails = new BattleDetailsHandler(simulationContext, state, header);
        this.mapForces = new MapForcesHandler(simulationContext, state, header);
    }

    public void setCatalog(Catalog catalog) {
        this.countryOverview.setCatalog(catalog);
        this.countrySummary.setCatalog(catalog);
        this.countryRankings.setCatalog(catalog);
        this.provinceDetails.setCatalog(catalog);
        this.provinceHover.setCatalog(catalog);
        this.regionsBuildings.setCatalog(catalog);
        this.buildingDetails.setCatalog(catalog);
        this.politicalMap.setCatalog(catalog);
        this.mapModeColors.setCatalog(catalog);
        this.mapBuildings.setCatalog(catalog);
        this.stateFinances.setCatalog(catalog);
        this.nationalMarket.setCatalog(catalog);
        this.buildableBuildings.setCatalog(catalog);
        this.productionOverview.setCatalog(catalog);
        this.warDetails.setCatalog(catalog);
        this.politicsDetails.setCatalog(catalog);
        this.diplomacyDetails.setCatalog(catalog);
        this.countryEvents.setCatalog(catalog);
        this.countryModifiers.setCatalog(catalog);
        this.militaryOverview.setCatalog(catalog);
        this.formationRoutes.setCatalog(catalog);
        this.fleetRange.setCatalog(catalog);
        this.battleDetails.setCatalog(catalog);
        this.mapForces.setCatalog(catalog);
    }

    public int serve(RequestBoard board, long publishedBatch) {
        int count = board.count();
        int served = 0;
        for (int i = 0; i < count; i++) {
            Request<?> request = board.get(i);
            if (request.isPendingUpTo(publishedBatch)) {
                this.serve(request);
                served++;
            }
        }
        return served;
    }

    @SuppressWarnings("unchecked")
    private boolean serve(Request<?> request) {
        return switch (request.kind()) {
            case COUNTRY_OVERVIEW -> this.countryOverview.serve((Request<CountryOverview>) request);
            case COUNTRY_SUMMARY -> this.countrySummary.serve((Request<CountrySummary>) request);
            case COUNTRY_RANKINGS -> this.countryRankings.serve((Request<CountryRankings>) request);
            case PROVINCE_DETAILS -> this.provinceDetails.serve((Request<ProvinceDetails>) request);
            case PROVINCE_HOVER -> this.provinceHover.serve((Request<ProvinceHover>) request);
            case REGIONS_BUILDINGS -> this.regionsBuildings.serve((Request<RegionsBuildings>) request);
            case BUILDING_DETAILS -> this.buildingDetails.serve((Request<BuildingDetails>) request);
            case POLITICAL_MAP -> this.politicalMap.serve((Request<PoliticalMap>) request);
            case MAP_MODE_COLORS -> this.mapModeColors.serve((Request<MapModeColors>) request);
            case MAP_BUILDINGS -> this.mapBuildings.serve((Request<MapBuildings>) request);
            case STATE_FINANCES -> this.stateFinances.serve((Request<StateFinances>) request);
            case NATIONAL_MARKET -> this.nationalMarket.serve((Request<NationalMarket>) request);
            case PRODUCTION_OVERVIEW -> this.productionOverview.serve((Request<ProductionOverview>) request);
            case WAR_DETAILS -> this.warDetails.serve((Request<WarDetails>) request);
            case BUILDABLE_BUILDINGS -> this.buildableBuildings.serve((Request<BuildableBuildings>) request);
            case POLITICS_DETAILS -> this.politicsDetails.serve((Request<PoliticsDetails>) request);
            case DIPLOMACY_DETAILS -> this.diplomacyDetails.serve((Request<DiplomacyDetails>) request);
            case COUNTRY_EVENTS -> this.countryEvents.serve((Request<CountryEvents>) request);
            case COUNTRY_MODIFIERS -> this.countryModifiers.serve((Request<CountryModifiers>) request);
            case MILITARY_OVERVIEW -> this.militaryOverview.serve((Request<MilitaryOverview>) request);
            case FORMATION_ROUTES -> this.formationRoutes.serve((Request<FormationRoutes>) request);
            case FLEET_RANGE -> this.fleetRange.serve((Request<FleetRange>) request);
            case BATTLE_DETAILS -> this.battleDetails.serve((Request<BattleDetails>) request);
            case MAP_FORCES -> this.mapForces.serve((Request<MapForces>) request);
        };
    }
}
