package com.populaire.projetguerrefroide.simulation.command;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.command.*;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import com.populaire.projetguerrefroide.protocol.response.DiplomaticRefusal;
import com.populaire.projetguerrefroide.protocol.response.WarRefusal;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.event.EventEngine;
import com.populaire.projetguerrefroide.system.event.EventPreference;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.construction.ConstructionUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils;
import com.populaire.projetguerrefroide.system.technology.TechnologyEffectUtils;
import com.populaire.projetguerrefroide.simulation.DeploymentSearch;
import com.populaire.projetguerrefroide.simulation.SeaSearch;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import io.github.elebras1.flecs.Entity;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.LAW_GROUP_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_GOODS;
import static com.populaire.projetguerrefroide.simulation.Constants.STATE_OWNER;
import static com.populaire.projetguerrefroide.simulation.Constants.PLAN_MAXIMUM_MODERNIZATION;

public final class CommandService {
    private final World ecsWorld;
    private final EcsConstants ecsConstants;
    private final EconomyPipelines economyPipelines;
    private final SimulationState state;
    private final EventRing events;
    private final Query constructionSiteQuery;
    private final Query regionInstanceQuery;
    private final Query economyBuildingQuery;
    private final Query provinceQuery;
    private final DeploymentSearch deploymentSearch;
    private final SeaSearch seaSearch;
    private long claimantId;
    private long claimedOwnerId;
    private boolean claimFound;
    private int levelsQueued;
    private long regionInstanceId;
    private boolean typePresent;
    private final long[] lawIds = new long[LAW_GROUP_COUNT];

    public CommandService(SimulationContext simulationContext, EconomyPipelines economyPipelines, SimulationState state, EventRing events) {
        this.ecsWorld = simulationContext.getEcsWorld();
        this.ecsConstants = simulationContext.getEcsConstants();
        this.economyPipelines = economyPipelines;
        this.state = state;
        this.events = events;
        this.constructionSiteQuery = this.ecsWorld.query().with(ConstructionSite.class).build();
        this.regionInstanceQuery = this.ecsWorld.query().with(RegionInstance.class).build();
        this.economyBuildingQuery = this.ecsWorld.query().with(Building.class).with(EconomyBuilding.class).build();
        this.provinceQuery = this.ecsWorld.query().with(Province.class).build();
        this.deploymentSearch = new DeploymentSearch(this.ecsWorld, this.ecsConstants);
        this.seaSearch = new SeaSearch(this.ecsConstants);
    }

    public boolean handle(GameCommand command) {
        return switch (command) {
            case ChoosePlayerCountryCommand choose -> this.choosePlayerCountry(choose.countryId());
            case BuildBuildingCommand build -> this.buildBuilding(build.regionId(), build.buildingTypeId());
            case ExpandBuildingCommand expand -> this.expandBuilding(expand.buildingId());
            case SuspendBuildingCommand suspend -> this.suspendBuilding(suspend.buildingId());
            case ResumeBuildingCommand resume -> this.resumeBuilding(resume.buildingId());
            case DemolishBuildingCommand demolish -> this.demolishBuilding(demolish.buildingId());
            case EnactLawCommand enact -> this.enactLaw(enact.lawId());
            case ChooseEventOptionCommand choose -> this.economyPipelines.getEventEngine().choose(this.state.playerCountryId(), choose.pendingEventId(), choose.option());
            case TakeDecisionCommand take -> this.takeDecision(take.decisionId());
            case SetEventPreferenceCommand set -> this.setEventPreference(set.preference());
            case SetPlanModernizationCommand set -> this.setPlanModernization(set.share());
            case DiplomaticActionCommand diplomatic -> this.performDiplomaticAction(diplomatic.action(), diplomatic.targetId());
            case DeclareWarCommand declare -> this.declareWar(declare.targetId(), declare.goal(), declare.subjectId());
            case OrderUnitCommand order -> this.orderUnit(order.unitTypeId());
            case CancelUnitOrderCommand cancel -> this.cancelUnitOrder(cancel.orderId());
            case DisbandFormationCommand disband -> this.disbandFormation(disband.formationId());
            case AssignFormationsCommand assign -> this.assignFormations(assign.formationIds(), assign.targetId(), assign.order());
            case OfferPeaceCommand offer -> this.offerPeace(offer.warId(), offer.term());
            case AnswerPeaceCommand answer -> this.answerPeace(answer.offerId(), answer.accept());
            case AnswerAllyCallCommand answer -> this.answerAllyCall(answer.callId(), answer.accept());
        };
    }

    private boolean declareWar(long targetId, WarGoal goal, long subjectId) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || goal == null || targetId == 0 || !this.ecsWorld.isAlive(targetId) || !this.ecsWorld.obtainEntityView(targetId).has(CountryDiplomacy.class)) {
            return false;
        }
        long enemyId = targetId;
        long overlordId;
        while ((overlordId = DiplomacyUtils.overlord(this.ecsWorld, this.ecsConstants, enemyId)) != 0) {
            enemyId = overlordId;
        }
        int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        boolean claims = goal == WarGoal.CEDE_CORES && this.claims(countryId, enemyId);
        if (WarUtils.refusal(this.ecsWorld, this.ecsConstants, countryId, enemyId, goal, subjectId, claims, today) != WarRefusal.NONE) {
            return false;
        }
        WarUtils.declare(this.ecsWorld, this.ecsConstants, countryId, enemyId, goal, subjectId, today);
        return true;
    }

    private boolean claims(long claimantId, long ownerId) {
        this.claimantId = claimantId;
        this.claimedOwnerId = ownerId;
        this.claimFound = false;
        this.provinceQuery.iter(iter -> {
            Field<Province> provinceField = iter.field(Province.class, 0);
            for (int i = 0; i < iter.count() && !this.claimFound; i++) {
                ProvinceView province = provinceField.getMutView(i);
                this.claimFound = province.ownerId() == this.claimedOwnerId && WarUtils.hasCore(province, this.claimantId);
            }
        });
        return this.claimFound;
    }

    private boolean assignFormations(long[] formationIds, long targetId, ArmyOrder armyOrder) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || formationIds == null || formationIds.length == 0 || targetId == 0 || !this.ecsWorld.isAlive(targetId)) {
            return false;
        }
        EntityView target = this.ecsWorld.obtainEntityView(targetId);
        if (target.has(ProvinceMilitary.class)) {
            return this.seaSearch.harbour(this.ecsWorld, countryId, targetId) && this.orderFormations(formationIds, countryId, this.ecsConstants.seaForceTag(), targetId, ArmyOrder.HOLD);
        }
        if (target.has(SeaZone.class)) {
            return (armyOrder == ArmyOrder.PATROL || armyOrder == ArmyOrder.RAID) && this.orderFormations(formationIds, countryId, this.ecsConstants.seaForceTag(), targetId, armyOrder);
        }
        boolean front = target.has(Front.class) && WarUtils.side(this.ecsWorld, this.ecsConstants, countryId, target.<FrontView>getView(Front.class).warId()) != WarUtils.NO_SIDE;
        if (!front && !target.has(this.ecsConstants.regionTag())) {
            return false;
        }
        if (armyOrder == ArmyOrder.GUERRILLA) {
            int ideology = this.ecsConstants.ideologyIndex(this.ecsWorld.obtainEntityView(countryId).<CountryView>getView(Country.class).ideologyId());
            if (front || !WarUtils.guerrillaAllowed(this.ecsWorld, this.ecsConstants, countryId, ideology, this.ecsWorld.obtainEntityView(targetId).getView(RegionGuerrilla.class))) {
                return false;
            }
        }
        return this.orderFormations(formationIds, countryId, this.ecsConstants.landForceTag(), targetId, armyOrder);
    }

    private boolean orderFormations(long[] formationIds, long countryId, long forceTypeTagId, long targetId, ArmyOrder armyOrder) {
        boolean ordered = false;
        for (long formationId : formationIds) {
            if (formationId == 0 || !this.ecsWorld.isAlive(formationId) || !this.ecsWorld.obtainEntityView(formationId).has(Formation.class)) {
                continue;
            }
            EntityView formation = this.ecsWorld.obtainEntityView(formationId);
            FormationView data = formation.getView(Formation.class);
            if (data.countryId() != countryId || data.forceTypeTagId() != forceTypeTagId) {
                continue;
            }
            if (formation.has(FormationBattle.class) && (!formation.has(FormationAssignment.class) || formation.<FormationAssignmentView>getView(FormationAssignment.class).targetId() != targetId)) {
                continue;
            }
            FormationOrderMutView order = formation.ensure(FormationOrder.class);
            order.targetId(targetId);
            order.order(armyOrder.ordinal());
            ordered = true;
        }
        return ordered;
    }

    private boolean orderUnit(long unitTypeId) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || !this.ecsWorld.isAlive(unitTypeId) || !this.ecsWorld.obtainEntityView(unitTypeId).has(Unit.class)) {
            return false;
        }
        EntityView country = this.ecsWorld.obtainEntityView(countryId);
        EntityView unitType = this.ecsWorld.obtainEntityView(unitTypeId);
        if (unitType.has(UnitUnlock.class) && !country.<CountryTechnologyView>getView(CountryTechnology.class).acquired(unitType.<UnitUnlockView>getView(UnitUnlock.class).technologyIndex())) {
            return false;
        }
        long provinceId = this.deploymentSearch.province(countryId, unitType.<UnitView>getView(Unit.class).forceTypeTagId());
        if (provinceId == 0) {
            return false;
        }
        UnitView unit = this.ecsWorld.obtainEntityView(unitTypeId).getView(Unit.class);
        CountryMarketView countryMarket = this.ecsWorld.obtainEntityView(countryId).getView(CountryMarket.class);
        int duration = unit.buildTime();
        int[] goodIndexes = new int[MAX_GOODS];
        float[] goodAmounts = new float[MAX_GOODS];
        float[] dailyGoods = new float[MAX_GOODS];
        double committedCost = 0.0;
        for (int k = 0; k < MAX_GOODS; k++) {
            goodIndexes[k] = unit.buildCostGoodIndexes(k);
            if (goodIndexes[k] < 0) {
                continue;
            }
            goodAmounts[k] = unit.buildCostAmounts(k);
            dailyGoods[k] = goodAmounts[k] / duration;
            committedCost += (double) goodAmounts[k] * countryMarket.goodBudgetPrices(goodIndexes[k]);
        }
        CountryInvestmentMutView countryInvestment = this.ecsWorld.obtainEntityView(countryId).getMutView(CountryInvestment.class);
        countryInvestment.committed(STATE_OWNER, countryInvestment.committed(STATE_OWNER) + committedCost);
        this.ecsWorld.obtainEntityView(this.ecsWorld.entity()).set(new UnitConstruction(countryId, unitTypeId, provinceId, duration, committedCost,
            goodIndexes, goodAmounts, dailyGoods, new float[MAX_GOODS]));
        return true;
    }

    private boolean cancelUnitOrder(long orderId) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || !this.ecsWorld.isAlive(orderId) || !this.ecsWorld.obtainEntityView(orderId).has(UnitConstruction.class)) {
            return false;
        }
        UnitConstructionView construction = this.ecsWorld.obtainEntityView(orderId).getView(UnitConstruction.class);
        if (construction.countryId() != countryId) {
            return false;
        }
        CountryInvestmentMutView countryInvestment = this.ecsWorld.obtainEntityView(countryId).getMutView(CountryInvestment.class);
        countryInvestment.committed(STATE_OWNER, Math.max(0.0, countryInvestment.committed(STATE_OWNER) - construction.committedCost()));
        this.ecsWorld.obtainEntityView(orderId).destruct();
        return true;
    }

    private boolean disbandFormation(long formationId) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || !this.ecsWorld.isAlive(formationId) || !this.ecsWorld.obtainEntityView(formationId).has(Formation.class)) {
            return false;
        }
        EntityView formation = this.ecsWorld.obtainEntityView(formationId);
        if (formation.<FormationView>getView(Formation.class).countryId() != countryId || formation.has(FormationBattle.class)) {
            return false;
        }
        formation.add(this.ecsConstants.formationDisbandOrder());
        return true;
    }

    private boolean offerPeace(long warId, WarGoal term) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || warId == 0 || !this.ecsWorld.isAlive(warId) || !this.ecsWorld.obtainEntityView(warId).has(War.class)
            || WarUtils.side(this.ecsWorld, this.ecsConstants, countryId, warId) == WarUtils.NO_SIDE) {
            return false;
        }
        int today = PoliticsUtils.today(this.ecsWorld, this.ecsConstants);
        if (WarUtils.peaceRefusal(this.ecsWorld, this.ecsConstants, warId, countryId, term, today) != WarRefusal.NONE) {
            return false;
        }
        if (!WarUtils.leader(this.ecsWorld, warId, countryId)) {
            WarUtils.withdraw(this.ecsWorld, this.ecsConstants, warId, countryId);
            return true;
        }
        WarView war = this.ecsWorld.obtainEntityView(warId).getView(War.class);
        WarUtils.sign(this.ecsWorld, warId, term.ordinal(), term.ordinal() == war.goalType() ? war.goalSubjectId() : 0L);
        return true;
    }

    private boolean answerPeace(long offerId, boolean accept) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || offerId == 0 || !this.ecsWorld.isAlive(offerId) || !this.ecsWorld.obtainEntityView(offerId).has(PeaceOffer.class)) {
            return false;
        }
        PeaceOfferView offer = this.ecsWorld.obtainEntityView(offerId).getView(PeaceOffer.class);
        long warId = offer.warId();
        int goalType = offer.goalType();
        long subjectId = offer.subjectId();
        if (this.ecsWorld.isAlive(warId)) {
            this.ecsWorld.obtainEntityView(warId).<WarMutView>getMutView(War.class).offerFromId(0L);
            if (accept) {
                WarUtils.sign(this.ecsWorld, warId, goalType, subjectId);
            }
        }
        this.ecsWorld.obtainEntity(offerId).destruct();
        return true;
    }

    private boolean answerAllyCall(long callId, boolean accept) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || callId == 0 || !this.ecsWorld.isAlive(callId) || !this.ecsWorld.obtainEntityView(callId).has(AllyCall.class)) {
            return false;
        }
        AllyCallView call = this.ecsWorld.obtainEntityView(callId).getView(AllyCall.class);
        long warId = call.warId();
        long defenderId = call.defenderId();
        if (call.allyId() != countryId) {
            return false;
        }
        this.ecsWorld.obtainEntity(callId).destruct();
        if (!this.ecsWorld.isAlive(warId) || this.ecsWorld.obtainEntityView(warId).has(PeaceTreaty.class)) {
            return false;
        }
        WarUtils.answerCall(this.ecsWorld, this.ecsConstants, warId, countryId, defenderId, accept);
        return true;
    }

    private boolean performDiplomaticAction(DiplomaticAction action, long targetId) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || action == null || targetId == 0 || !this.ecsWorld.isAlive(targetId) || !this.ecsWorld.obtainEntityView(targetId).has(CountryDiplomacy.class)) {
            return false;
        }
        if (DiplomacyUtils.refusal(this.ecsWorld, this.ecsConstants, countryId, targetId, action) != DiplomaticRefusal.NONE) {
            return false;
        }
        boolean accepted = DiplomacyUtils.perform(this.ecsWorld, this.ecsConstants, countryId, targetId, action);
        this.events.publish(EventKind.DIPLOMACY_RESULT, targetId, action.ordinal(), accepted ? 1d : 0d);
        return true;
    }

    private boolean setPlanModernization(float share) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || share < 0f || share > PLAN_MAXIMUM_MODERNIZATION) {
            return false;
        }
        EntityView country = this.ecsWorld.obtainEntityView(countryId);
        if (!PlanUtils.planned(country.getView(CountryProductionPolicy.class))) {
            return false;
        }
        country.<CountryPlanMutView>getMutView(CountryPlan.class).modernization(share);
        return true;
    }

    private boolean setEventPreference(int preference) {
        if (preference < 0 || preference > EventPreference.FREE.ordinal()) {
            return false;
        }
        this.ecsWorld.obtainEntityView(this.ecsConstants.eventSettings()).<EventSettingsMutView>getMutView(EventSettings.class).preference(preference);
        return true;
    }

    private boolean enactLaw(long lawId) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || lawId == 0 || !this.ecsWorld.isAlive(lawId) || !this.ecsWorld.obtainEntityView(lawId).has(Law.class)) {
            return false;
        }
        if (this.ecsWorld.obtainEntityView(countryId).<CountryPoliticsView>getView(CountryPolitics.class).enactingLawId() != 0
            || !PoliticsUtils.enactable(this.ecsWorld, this.ecsConstants, countryId, lawId, this.lawIds)) {
            return false;
        }
        LawView law = this.ecsWorld.obtainEntityView(lawId).getView(Law.class);
        LawGroupView group = this.ecsWorld.obtainEntityView(law.lawGroupId()).getView(LawGroup.class);
        CountryPoliticsMutView politics = this.ecsWorld.obtainEntityView(countryId).getMutView(CountryPolitics.class);
        politics.enactingLawId(lawId);
        politics.enactmentEndDay(PoliticsUtils.today(this.ecsWorld, this.ecsConstants) + group.enactmentDuration());
        return true;
    }

    private boolean takeDecision(long decisionId) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || decisionId == 0 || !this.ecsWorld.isAlive(decisionId) || !this.ecsWorld.obtainEntityView(decisionId).has(DecisionType.class)) {
            return false;
        }
        EventEngine eventEngine = this.economyPipelines.getEventEngine();
        return eventEngine.takeDecision(countryId, eventEngine.registry().decisionOf(decisionId));
    }

    private boolean choosePlayerCountry(long countryId) {
        if (countryId == 0 || !this.ecsWorld.isAlive(countryId) || !this.ecsWorld.obtainEntityView(countryId).has(Country.class)) {
            return false;
        }
        long previousCountryId = this.state.playerCountryId();
        if (previousCountryId != 0) {
            this.ecsWorld.obtainEntity(previousCountryId).remove(this.ecsConstants.player());
        }
        this.ecsWorld.obtainEntity(countryId).add(this.ecsConstants.player());
        this.state.playerCountryId(countryId);
        if (!this.state.economyInitialized()) {
            this.economyPipelines.initialize();
            this.economyPipelines.getEventEngine().seed(System.nanoTime());
            this.state.markEconomyInitialized();
        }
        return true;
    }

    private boolean isPlayerBuilding(long buildingId) {
        if (buildingId == 0 || !this.ecsWorld.isAlive(buildingId)) {
            return false;
        }
        EntityView building = this.ecsWorld.obtainEntityView(buildingId);
        if (!building.has(Building.class)) {
            return false;
        }
        return building.<BuildingMutView>getMutView(Building.class).countryId() == this.state.playerCountryId();
    }

    private boolean stateControlled(EntityView building) {
        if (!building.has(EconomyBuilding.class)) {
            return true;
        }
        EconomyBuildingView economyBuilding = building.getMutView(EconomyBuilding.class);
        return economyBuilding.ownerTagId() == this.ecsConstants.countryTag();
    }

    private int countLevelsQueued(long buildingId) {
        this.levelsQueued = 0;
        this.constructionSiteQuery.iter(iter -> {
            Field<ConstructionSite> siteField = iter.field(ConstructionSite.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                ConstructionSiteView site = siteField.getMutView(i);
                if (site.buildingId() == buildingId) {
                    this.levelsQueued++;
                }
            }
        });
        return this.levelsQueued;
    }

    private boolean demolishBuilding(long buildingId) {
        if (!this.isPlayerBuilding(buildingId) || !this.stateControlled(this.ecsWorld.obtainEntityView(buildingId))) {
            return false;
        }
        EconomyBuildingUtils.releaseAssets(this.ecsWorld, this.ecsConstants, buildingId);
        Entity building = this.ecsWorld.obtainEntity(buildingId);
        building.destruct();
        return true;
    }

    private boolean buildBuilding(long regionId, long buildingTypeId) {
        long countryId = this.state.playerCountryId();
        if (countryId == 0 || !this.ecsWorld.isAlive(buildingTypeId) || !this.ecsWorld.obtainEntityView(buildingTypeId).has(EconomyBuildingType.class)) {
            return false;
        }
        EntityView country = this.ecsWorld.obtainEntityView(countryId);
        if (country.<CountryProductionPolicyView>getView(CountryProductionPolicy.class).stateConstruction() <= 0f) {
            return false;
        }
        int typeIndex = this.ecsWorld.obtainEntityView(buildingTypeId).<EconomyBuildingTypeView>getView(EconomyBuildingType.class).typeIndex();
        if (!TechnologyEffectUtils.unlocked(this.ecsConstants, country.getView(CountryProductionTechnology.class), typeIndex)) {
            return false;
        }
        long regionInstanceId = this.playerRegionInstance(regionId, countryId);
        if (regionInstanceId == 0 || this.regionHasType(regionId, buildingTypeId)) {
            return false;
        }
        ConstructionUtils.startSite(this.ecsWorld, this.ecsConstants, 0, buildingTypeId, regionInstanceId, countryId, this.ecsConstants.countryTag());
        return true;
    }

    private long playerRegionInstance(long regionId, long countryId) {
        this.regionInstanceId = 0;
        this.regionInstanceQuery.iter(iter -> {
            Field<RegionInstance> regionInstanceField = iter.field(RegionInstance.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                RegionInstanceView regionInstance = regionInstanceField.getMutView(i);
                if (regionInstance.regionId() == regionId && regionInstance.ownerId() == countryId) {
                    this.regionInstanceId = iter.entity(i);
                }
            }
        });
        return this.regionInstanceId;
    }

    private boolean regionHasType(long regionId, long buildingTypeId) {
        this.typePresent = false;
        this.economyBuildingQuery.iter(iter -> {
            Field<Building> buildingField = iter.field(Building.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                BuildingView building = buildingField.getMutView(i);
                long parentId = building.parentId();
                if (parentId != 0 && this.inRegion(parentId, regionId) && this.ecsWorld.obtainEntityView(iter.entity(i)).target(Flecs.IsA, 0) == buildingTypeId) {
                    this.typePresent = true;
                }
            }
        });
        this.constructionSiteQuery.iter(iter -> {
            Field<ConstructionSite> siteField = iter.field(ConstructionSite.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                ConstructionSiteView site = siteField.getMutView(i);
                if (site.buildingId() == 0 && site.buildingTypeId() == buildingTypeId && this.inRegion(site.regionInstanceId(), regionId)) {
                    this.typePresent = true;
                }
            }
        });
        return this.typePresent;
    }

    private boolean inRegion(long regionInstanceId, long regionId) {
        EntityView regionInstance = this.ecsWorld.obtainEntityView(regionInstanceId);
        return regionInstance.has(RegionInstance.class) && regionInstance.<RegionInstanceView>getView(RegionInstance.class).regionId() == regionId;
    }

    private boolean expandBuilding(long buildingId) {
        if (!this.isPlayerBuilding(buildingId)) {
            return false;
        }
        EntityView building = this.ecsWorld.obtainEntityView(buildingId);
        if (!this.stateControlled(building)) {
            return false;
        }
        BuildingView buildingData = building.getMutView(Building.class);
        long buildingTypeId = building.target(Flecs.IsA, 0);
        int size = buildingData.size();
        long parentId = buildingData.parentId();
        long countryId = buildingData.countryId();
        int maxLevel;
        if (building.has(EconomyBuildingType.class)) {
            maxLevel = building.<EconomyBuildingTypeView>getView(EconomyBuildingType.class).maxLevel();
        } else if (building.has(SpecialBuildingType.class)) {
            maxLevel = building.<SpecialBuildingTypeView>getView(SpecialBuildingType.class).maxLevel();
        } else {
            maxLevel = building.<DevelopmentBuildingTypeView>getView(DevelopmentBuildingType.class).maxLevel();
        }
        if (size + this.countLevelsQueued(buildingId) >= maxLevel) {
            return false;
        }
        ConstructionUtils.startSite(this.ecsWorld, this.ecsConstants, buildingId, buildingTypeId, parentId, countryId, this.ecsConstants.countryTag());
        return true;
    }

    private boolean suspendBuilding(long buildingId) {
        if (!this.isPlayerBuilding(buildingId) || !this.stateControlled(this.ecsWorld.obtainEntityView(buildingId))) {
            return false;
        }
        this.ecsWorld.obtainEntity(buildingId).add(this.ecsConstants.suspended());
        return true;
    }

    private boolean resumeBuilding(long buildingId) {
        if (!this.isPlayerBuilding(buildingId) || !this.stateControlled(this.ecsWorld.obtainEntityView(buildingId))) {
            return false;
        }
        this.ecsWorld.obtainEntity(buildingId).remove(this.ecsConstants.suspended());
        return true;
    }
}
