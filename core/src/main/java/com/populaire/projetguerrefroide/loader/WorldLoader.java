package com.populaire.projetguerrefroide.loader;

import com.github.tommyettinger.ds.IntLongMap;
import com.populaire.projetguerrefroide.dao.WorldDao;
import com.populaire.projetguerrefroide.dao.json.CountryHistoryJson;
import com.populaire.projetguerrefroide.dao.json.OrganisationJson;
import com.populaire.projetguerrefroide.dao.json.UnitJson;
import com.populaire.projetguerrefroide.simulation.SimulationContext;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class WorldLoader {
    private final WorldDao worldDao;

    public WorldLoader(WorldDao worldDao) {
        this.worldDao = worldDao;
    }

    public WorldData createWorld(SimulationContext simulationContext) {
        WorldLoadingContext context = new WorldLoadingContext(simulationContext.getEcsWorld(), simulationContext.getEcsConstants());
        PoliticsLoader politics = new PoliticsLoader(context);
        EconomyLoader economy = new EconomyLoader(context);
        MilitaryLoader military = new MilitaryLoader(context);
        TechnologyLoader technology = new TechnologyLoader(context);
        CountryLoader country = new CountryLoader(context);
        MapLoader map = new MapLoader(context);
        EventLoader events = new EventLoader(context, simulationContext.getEventRegistry());

        economy.createGlobalMarket(this.worldDao.readStartDate());
        politics.loadIdeologies(this.worldDao.readIdeologies());
        politics.loadLaws(this.worldDao.readLaws());
        politics.loadGovernments(this.worldDao.readGovernments());
        politics.loadNationalIdeas(this.worldDao.readNationalIdeas());
        politics.loadMinisterTypes(this.worldDao.readMinisterTypes());
        economy.loadGoods(this.worldDao.readGoods());
        economy.loadPopulationTypes(this.worldDao.readPopulationTypes());
        Map<String, ProductionType> productionTypes = economy.loadProductionTypes(this.worldDao.readProductionTypes());
        economy.loadBuildings(this.worldDao.readBuildings(), productionTypes);
        economy.loadResourceProductions(this.worldDao.readResourceProductions(), productionTypes);
        economy.loadRgoModes(this.worldDao.readRgoModes());
        economy.loadStateConsumption(this.worldDao.readStateConsumption());
        military.loadTraits(this.worldDao.readTraits());
        Map<String, UnitJson> units = this.worldDao.readUnits();
        military.loadUnits(units);
        country.loadCountries(this.worldDao.readCountries());
        country.loadRelations(this.worldDao.readRelations());
        country.loadAlliances(this.worldDao.readAlliances());
        country.loadNonRecognitions(this.worldDao.readNonRecognitions());
        military.loadLeaders(this.worldDao.readLeaders());
        map.loadTerrains(this.worldDao.readTerrains());
        military.loadUnitTerrains(units);
        ProvinceBuildings provinceBuildings = map.loadProvinces(this.worldDao.readProvinces(), this.worldDao.readPopulationTemplates());
        map.loadRegions(this.worldDao.readRegions(), provinceBuildings);
        map.loadSeaZones(this.worldDao.readSeaZones());
        IntLongMap provinces = map.loadProvinceDefinitions(this.worldDao.readProvinceDefinitions());
        Borders borders = map.loadBorders(this.worldDao.readProvincesBitmap(), provinces);
        Map<String, CountryHistoryJson> countriesHistory = this.worldDao.readCountriesHistory();
        technology.loadTechnologies(this.worldDao.readTechnologies());
        politics.resolveLawReferences();
        country.loadCountriesHistory(countriesHistory);
        map.loadContinents(this.worldDao.readContinents());
        map.loadAdjacencies(this.worldDao.readAdjacencies());
        map.loadPositions(this.worldDao.readPositions());
        map.loadRoutes(this.worldDao.readStraits());
        military.loadForces(countriesHistory);
        military.loadWars(this.worldDao.readWars());
        Set<String> organisations = this.worldDao.readOrganisations().organisations().stream().map(OrganisationJson::id).collect(Collectors.toSet());
        events.loadEvents(this.worldDao.readEvents(), organisations, military.reinforcements(this.worldDao.readReinforcements()));
        events.loadModifiers(this.worldDao.readEventModifiers());
        events.loadHistory(countriesHistory);

        return new WorldData(provinces, borders);
    }
}
