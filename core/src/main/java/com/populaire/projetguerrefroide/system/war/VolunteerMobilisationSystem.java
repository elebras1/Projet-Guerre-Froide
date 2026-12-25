package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.FloatList;
import com.github.tommyettinger.ds.IntList;
import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.LongLongMap;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import com.populaire.projetguerrefroide.system.population.PopulationMobilityUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;
import static com.populaire.projetguerrefroide.system.state.IncomeTypeUtils.MILITARY_INCOME_TYPE;
import static com.populaire.projetguerrefroide.simulation.Constants.POP_TYPE_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.PROMOTION_RATE;
import static com.populaire.projetguerrefroide.simulation.Constants.VOLUNTEER_FORMATION_NAME;
import static com.populaire.projetguerrefroide.simulation.Constants.VOLUNTEER_UNIT_NAME;

public class VolunteerMobilisationSystem {
    private final EcsConstants ecsConstants;
    private final LongList pledgePopIds = new LongList();
    private final LongList pledgeProvinceIds = new LongList();
    private final IntList pledgeRegions = new IntList();
    private final FloatList pledgeAmounts = new FloatList();
    private final LongIntMap regionIndexes = new LongIntMap();
    private final LongList regionIds = new LongList();
    private final LongList regionCountryIds = new LongList();
    private final LongList regionProvinceIds = new LongList();
    private final FloatList regionPledges = new FloatList();
    private final FloatList regionBestPledges = new FloatList();
    private final IntList regionRaised = new IntList();
    private final FloatList regionWalked = new FloatList();
    private final LongLongMap[] militaryPopIds = new LongLongMap[POP_TYPE_COUNT];
    private final boolean[] supportedIdeologies = new boolean[IDEOLOGY_COUNT];
    private float rate;
    private int crew;

    public VolunteerMobilisationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            this.militaryPopIds[p] = new LongLongMap();
        }
        ecsWorld.system("VolunteerMobilisationSystem")
            .kind(phaseId)
            .with(Population.class)
            .with(PopulationType.class)
            .with(PopulationIdeology.class)
            .write(RegionVolunteers.class)
            .write(Formation.class)
            .write(FormationStrength.class)
            .write(UnitInstance.class)
            .run(this::mobilise);
    }

    private void mobilise(Iter iter) {
        World world = iter.stage();
        boolean monthly = PopulationMobilityUtils.isMobilityDay(world, this.ecsConstants);
        this.clear();
        if (monthly) {
            this.crew = this.crew(world.obtainEntityView(this.ecsConstants.volunteerUnitType()).getView(Unit.class));
        }
        while (iter.next()) {
            if (monthly) {
                this.collect(world, iter);
            }
        }
        for (int region = 0; region < this.regionIds.size(); region++) {
            this.raise(world, region);
        }
        for (int entry = 0; entry < this.pledgePopIds.size(); entry++) {
            this.enlist(world, entry);
        }
    }

    private void clear() {
        this.pledgePopIds.clear();
        this.pledgeProvinceIds.clear();
        this.pledgeRegions.clear();
        this.pledgeAmounts.clear();
        this.regionIndexes.clear();
        this.regionIds.clear();
        this.regionCountryIds.clear();
        this.regionProvinceIds.clear();
        this.regionPledges.clear();
        this.regionBestPledges.clear();
        this.regionRaised.clear();
        this.regionWalked.clear();
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            this.militaryPopIds[p].clear();
        }
    }

    private void collect(World world, Iter iter) {
        int popType = iter.field(PopulationType.class, 1).<PopulationTypeView>getView(0).index();
        boolean military = this.ecsConstants.incomeTypes()[popType] == MILITARY_INCOME_TYPE;
        Field<Population> populationField = iter.field(Population.class, 0);
        Field<PopulationIdeology> ideologyField = iter.field(PopulationIdeology.class, 2);
        long countryId = 0L;
        long provinceId = 0L;
        long controllerId = 0L;
        for (int i = 0; i < iter.count(); i++) {
            PopulationMutView population = populationField.getMutView(i);
            if (population.countryId() != countryId) {
                countryId = population.countryId();
                this.prepare(world, countryId);
            }
            if (this.rate <= 0f) {
                continue;
            }
            if (military) {
                this.militaryPopIds[popType].put(population.provinceId(), iter.entity(i));
                continue;
            }
            if (population.provinceId() != provinceId) {
                provinceId = population.provinceId();
                controllerId = world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).controllerId();
            }
            if (controllerId != countryId || population.amount() <= 0) {
                continue;
            }
            this.pledge(iter.entity(i), population, ideologyField.getMutView(i), countryId);
        }
    }

    private void prepare(World world, long countryId) {
        this.rate = 0f;
        if (!WarUtils.atWar(world, this.ecsConstants, countryId)) {
            return;
        }
        this.rate = PROMOTION_RATE * world.obtainEntityView(countryId).<CountryBudgetPolicyView>getView(CountryBudgetPolicy.class).volunteerMobilisation();
        long governmentId = world.obtainEntityView(countryId).<CountryView>getView(Country.class).governmentId();
        GovernmentPolicyView government = world.obtainEntityView(governmentId).getView(GovernmentPolicy.class);
        for (int k = 0; k < IDEOLOGY_COUNT; k++) {
            this.supportedIdeologies[k] = false;
        }
        for (int i = 0; i < government.associatedIdeologieIdsLength(); i++) {
            long ideologyId = government.associatedIdeologieIds(i);
            if (ideologyId != 0L) {
                this.supportedIdeologies[this.ecsConstants.ideologyIndex(ideologyId)] = true;
            }
        }
    }

    private void pledge(long popId, PopulationMutView population, PopulationIdeologyMutView ideology, long countryId) {
        float share = 0f;
        for (int k = 0; k < IDEOLOGY_COUNT; k++) {
            if (this.supportedIdeologies[k]) {
                share += ideology.shares(k);
            }
        }
        float amount = population.amount() * Math.min(1f, share) * this.rate;
        if (amount <= 0f) {
            return;
        }
        long regionId = population.regionInstanceId();
        long provinceId = population.provinceId();
        int region = this.regionIndexes.getOrDefault(regionId, -1);
        if (region < 0) {
            region = this.regionIds.size();
            this.regionIndexes.put(regionId, region);
            this.regionIds.add(regionId);
            this.regionCountryIds.add(countryId);
            this.regionProvinceIds.add(provinceId);
            this.regionPledges.add(0f);
            this.regionBestPledges.add(0f);
            this.regionRaised.add(0);
            this.regionWalked.add(0f);
        }
        this.regionPledges.set(region, this.regionPledges.get(region) + amount);
        if (amount > this.regionBestPledges.get(region)) {
            this.regionBestPledges.set(region, amount);
            this.regionProvinceIds.set(region, provinceId);
        }
        this.pledgePopIds.add(popId);
        this.pledgeProvinceIds.add(provinceId);
        this.pledgeRegions.add(region);
        this.pledgeAmounts.add(amount);
    }

    private void raise(World world, int region) {
        EntityView regionEntity = world.obtainEntityView(this.regionIds.get(region));
        RegionVolunteersMutView volunteers = regionEntity.getMutView(RegionVolunteers.class);
        float pledged = volunteers.pledged() + this.regionPledges.get(region);
        long formationId = volunteers.formationId();
        long unitTypeId = this.ecsConstants.volunteerUnitType();
        UnitView unit = world.obtainEntityView(unitTypeId).getView(Unit.class);
        int regiments = (int) (pledged / this.crew);
        float organisation = unit.defaultOrganisation();
        if (regiments > 0) {
            long countryId = this.regionCountryIds.get(region);
            if (!this.stationed(world, formationId, countryId, this.regionIds.get(region))) {
                formationId = MilitaryUtils.createFormation(world, countryId, this.ecsConstants.landForceTag(), this.regionProvinceIds.get(region), 0L, VOLUNTEER_FORMATION_NAME);
            }
            for (int r = 0; r < regiments; r++) {
                MilitaryUtils.createUnit(world, formationId, unitTypeId, 1f, organisation, 0f, VOLUNTEER_UNIT_NAME);
            }
        }
        this.regionRaised.set(region, regiments * this.crew);
        volunteers.pledged(pledged - regiments * this.crew);
        volunteers.formationId(formationId);
    }

    private boolean stationed(World world, long formationId, long countryId, long regionInstanceId) {
        if (formationId == 0L || !world.isAlive(formationId)) {
            return false;
        }
        EntityView entity = world.obtainEntityView(formationId);
        if (!entity.has(Formation.class) || entity.has(this.ecsConstants.formationRouted())) {
            return false;
        }
        FormationView formation = entity.getView(Formation.class);
        if (formation.countryId() != countryId) {
            return false;
        }
        long provinceId = formation.provinceId();
        long regionId = world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).regionInstanceId();
        return regionId == regionInstanceId;
    }

    private void enlist(World world, int entry) {
        int region = this.pledgeRegions.get(entry);
        int raised = this.regionRaised.get(region);
        if (raised == 0) {
            return;
        }
        float total = this.regionPledges.get(region);
        float walked = this.regionWalked.get(region);
        float next = walked + this.pledgeAmounts.get(entry);
        this.regionWalked.set(region, next);
        int recruits = Math.round(raised * Math.min(1f, next / total)) - Math.round(raised * Math.min(1f, walked / total));
        long provinceId = this.pledgeProvinceIds.get(entry);
        UnitView unit = world.obtainEntityView(this.ecsConstants.volunteerUnitType()).getView(Unit.class);
        PopulationMutView source = world.obtainEntityView(this.pledgePopIds.get(entry)).getMutView(Population.class);
        recruits = Math.min(recruits, source.amount());
        int walkedCrew = 0;
        for (int k = 0; k < unit.crewPopTypeIndexesLength() && unit.crewPopTypeIndexes(k) >= 0; k++) {
            int before = (int) ((long) recruits * walkedCrew / this.crew);
            walkedCrew += unit.crewAmounts(k);
            int moving = (int) ((long) recruits * walkedCrew / this.crew) - before;
            int popType = unit.crewPopTypeIndexes(k);
            if (moving <= 0) {
                continue;
            }
            int current = source.amount();
            float savings = source.savings() * moving / current;
            float deposit = source.deposit() * moving / current;
            source.amount(current - moving);
            source.savings(source.savings() - savings);
            source.deposit(source.deposit() - deposit);
            source.employment(Math.min(source.employment(), source.amount()));
            PopulationMutView target = world.obtainEntityView(this.militaryPopIds[popType].get(provinceId)).getMutView(Population.class);
            target.amount(target.amount() + moving);
            target.savings(target.savings() + savings);
            target.deposit(target.deposit() + deposit);
        }
    }

    private int crew(UnitView unit) {
        int total = 0;
        for (int k = 0; k < unit.crewPopTypeIndexesLength() && unit.crewPopTypeIndexes(k) >= 0; k++) {
            total += unit.crewAmounts(k);
        }
        return total;
    }
}
