package com.populaire.projetguerrefroide.loader;

import com.github.tommyettinger.ds.IntObjectMap;
import com.github.tommyettinger.ds.LongSet;
import com.github.tommyettinger.ds.ObjectList;
import com.github.tommyettinger.ds.ObjectLongMap;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.json.EventFactorJson;
import com.populaire.projetguerrefroide.dao.json.EventWeightJson;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.event.*;
import com.populaire.projetguerrefroide.system.plan.PlanPriority;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

import java.util.List;
import java.util.Map;
import java.util.Set;

final class EventCompiler {
    private static final Set<String> UNKNOWN_PREDICATES = Set.of("defcon", "num_of_centrifuges_greater", "num_of_warheads_greater",
        "total_amount_of_divisions", "total_amount_of_planes", "total_amount_of_ships", "total_amount_of_brigades", "treasury", "supplies",
        "fuel", "influence", "revolt_risk", "num_of_revolts", "revolt_percentage", "organisation", "is_org_member", "is_org_leader",
        "same_faction", "same_culture", "same_religion", "port", "country_units_in_province", "has_special_building",
        "check_variable");
    private static final Set<String> NULL_QUANTITIES = Set.of("naval_battles_fought", "air_battles_fought", "total_sunk_by_us");
    private static final Set<String> NULL_RELATIONS = Set.of("truce_with", "embargoed_by");
    private static final Set<String> PENDING_EFFECTS = Set.of("limited_war",
        "influence", "inherit", "change_tag",
        "capital", "create_revolt", "revolt_risk", "start_voting", "join_organisation", "outlaw_party", "government",
        "kill_random_leaders", "naval_base", "air_base", "anti_air", "infra", "treasury", "supplies", "fuel", "set_variable",
        "change_variable", "chg_global_var");
    private static final Set<String> PROVINCE_PREDICATES = Set.of("is_core", "controlled_by", "owned_by", "region", "continent",
        "has_province_modifier", "is_capital");
    private static final String RELATION_ORGANISATION = "relation_organisation";

    enum Scope {
        COUNTRY,
        PROVINCE
    }

    private final World ecsWorld;
    private final EcsConstants ecsConstants;
    private final EventRegistry registry;
    private final IntObjectMap<EventDefinition> eventsById;
    private final Set<String> organisations;
    private final Map<String, Reinforcement> reinforcements;
    private final ObjectLongMap<String> countryFlags = new ObjectLongMap<>();
    private final ObjectLongMap<String> globalFlags = new ObjectLongMap<>();
    private final ObjectLongMap<String> countryModifiers = new ObjectLongMap<>();
    private final ObjectLongMap<String> provinceModifiers = new ObjectLongMap<>();
    private String where;
    private int pendingEffects;

    EventCompiler(World ecsWorld, EcsConstants ecsConstants, EventRegistry registry, IntObjectMap<EventDefinition> eventsById, Set<String> organisations, Map<String, Reinforcement> reinforcements) {
        this.ecsWorld = ecsWorld;
        this.ecsConstants = ecsConstants;
        this.registry = registry;
        this.eventsById = eventsById;
        this.organisations = organisations;
        this.reinforcements = reinforcements;
    }

    void where(String where) {
        this.where = where;
    }

    void resetPendingEffects() {
        this.pendingEffects = 0;
    }

    int pendingEffects() {
        return this.pendingEffects;
    }

    long countryFlag(String name) {
        return this.named(this.countryFlags, "country_flag_", name);
    }

    long countryModifier(String name) {
        long modifierId = this.named(this.countryModifiers, "event_modifier_", name);
        this.registry.addCountryModifier(modifierId);
        return modifierId;
    }

    private long globalFlag(String name) {
        return this.named(this.globalFlags, "global_flag_", name);
    }

    private long provinceModifier(String name) {
        return this.named(this.provinceModifiers, "province_modifier_", name);
    }

    private long named(ObjectLongMap<String> names, String prefix, String name) {
        long entityId = names.getOrDefault(name, 0L);
        if (entityId == 0) {
            entityId = this.ecsWorld.entity(prefix + name);
            names.put(name, entityId);
        }
        return entityId;
    }

    Weight weight(EventWeightJson weight) {
        if (weight == null) {
            return Weight.ONE;
        }
        return this.weight(weight.factor(), weight.modifiers());
    }

    Weight weight(double factor, List<EventFactorJson> modifiers) {
        if (modifiers == null) {
            return new Weight(factor, new double[0], new Condition[0]);
        }
        double[] factors = new double[modifiers.size()];
        Condition[] conditions = new Condition[modifiers.size()];
        for (int m = 0; m < modifiers.size(); m++) {
            factors[m] = modifiers.get(m).factor();
            conditions[m] = this.condition(modifiers.get(m).condition(), Scope.COUNTRY);
        }
        return new Weight(factor, factors, conditions);
    }

    Condition condition(Object node, Scope scope) {
        if (node == null) {
            return Conditions.ALWAYS;
        }
        if (node instanceof List<?> list) {
            return new Conditions.All(this.conditions(list, scope));
        }
        Map<String, Object> map = this.map(node);
        if (map.size() == 1) {
            Map.Entry<String, Object> entry = map.entrySet().iterator().next();
            return this.predicate(entry.getKey(), entry.getValue(), scope);
        }
        Condition[] children = new Condition[map.size()];
        int c = 0;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            children[c++] = this.predicate(entry.getKey(), entry.getValue(), scope);
        }
        return new Conditions.All(children);
    }

    private Condition[] conditions(List<?> list, Scope scope) {
        Condition[] children = new Condition[list.size()];
        for (int c = 0; c < list.size(); c++) {
            children[c] = this.condition(list.get(c), scope);
        }
        return children;
    }

    private Condition predicate(String key, Object value, Scope scope) {
        if (UNKNOWN_PREDICATES.contains(key)) {
            return Conditions.UNKNOWN;
        }
        if (NULL_QUANTITIES.contains(key)) {
            return 0d >= this.atLeast(value) ? Conditions.ALWAYS : Conditions.NEVER;
        }
        if (NULL_RELATIONS.contains(key)) {
            this.target(value);
            return Conditions.NEVER;
        }
        return switch (key) {
            case "all" -> new Conditions.All(this.conditions(this.list(value), scope));
            case "any" -> new Conditions.Any(this.conditions(this.list(value), scope));
            case "not" -> new Conditions.Not(this.condition(value, scope));
            case "country_scope" -> {
                Map<String, Object> map = this.map(value);
                yield new Conditions.CountryScope(this.target(map.get("tag")), this.condition(map.get("condition"), Scope.COUNTRY));
            }
            case "province_scope" -> {
                Map<String, Object> map = this.map(value);
                yield new Conditions.ProvinceScope(this.province(map.get("id")), this.condition(map.get("condition"), Scope.PROVINCE));
            }
            case "region_scope" -> {
                Map<String, Object> map = this.map(value);
                yield new Conditions.RegionScope(this.region(map.get("region")), this.condition(map.get("condition"), Scope.PROVINCE));
            }
            case "capital_scope" -> new Conditions.CapitalScope(this.condition(value, this.require(scope, Scope.COUNTRY, Scope.PROVINCE, key)));
            case "owner" -> new Conditions.Owner(this.condition(value, this.require(scope, Scope.PROVINCE, Scope.COUNTRY, key)));
            case "any_owned_province" -> new Conditions.AnyOwnedProvince(this.condition(value, this.require(scope, Scope.COUNTRY, Scope.PROVINCE, key)));
            case "any_neighbor_country" -> new Conditions.AnyCountry(this.condition(value, this.require(scope, Scope.COUNTRY, Scope.COUNTRY, key)), true);
            case "any_country" -> new Conditions.AnyCountry(this.condition(value, Scope.COUNTRY), false);
            case "any_neighbor_province" -> new Conditions.AnyNeighborProvince(this.condition(value, this.require(scope, Scope.PROVINCE, Scope.PROVINCE, key)));
            case "exists" -> new Conditions.Exists(this.target(value));
            case "year" -> new Conditions.YearAtLeast((int) this.atLeast(value));
            case "month" -> new Conditions.MonthAtLeast((int) this.atLeast(value));
            case "has_global_flag" -> new Conditions.HasGlobalFlag(this.globalFlag(this.string(value)));
            case "war" -> new Conditions.AtWar(this.bool(value));
            case "is_embargoed" -> this.bool(value) ? Conditions.NEVER : Conditions.ALWAYS;
            default -> {
                if (PROVINCE_PREDICATES.contains(key)) {
                    this.require(scope, Scope.PROVINCE, Scope.PROVINCE, key);
                    yield this.provincePredicate(key, value);
                }
                yield scope == Scope.COUNTRY ? this.countryPredicate(key, value) : new Conditions.Owner(this.countryPredicate(key, value));
            }
        };
    }

    private Condition countryPredicate(String key, Object value) {
        return switch (key) {
            case "tag" -> new Conditions.Tag(this.target(value));
            case "ideology" -> "THIS".equals(value) ? new Conditions.IdeologyIs(0, true) : new Conditions.IdeologyIs(this.entity(value, Ideology.class), false);
            case "government" -> new Conditions.GovernmentIs(this.entity(value, GovernmentPolicy.class));
            case "law" -> {
                Map<String, Object> map = this.map(value);
                long lawId = this.law(map.get("group"), map.get("is"));
                yield new Conditions.LawIs(this.lawGroupIndex(lawId), lawId);
            }
            case "national_identity" -> new Conditions.IdentityIs(this.idea(value));
            case "national_attitude" -> new Conditions.AttitudeIs(this.idea(value));
            case "national_unity" -> new Conditions.NationalUnityAtLeast((float) this.atLeast(value));
            case "war_exhaustion" -> new Conditions.WarExhaustionAtLeast((float) this.atLeast(value));
            case "militancy" -> new Conditions.MilitancyAtLeast((float) this.atLeast(value));
            case "plan_started" -> switch ((String) value) {
                case "first" -> new Conditions.PlanStarted(PlanUtils.PLAN_FIRST);
                case "fulfilled" -> new Conditions.PlanStarted(PlanUtils.PLAN_FULFILLED);
                case "missed" -> new Conditions.PlanStarted(PlanUtils.PLAN_MISSED);
                default -> throw new IllegalArgumentException("Unknown plan outcome: " + value);
            };
            case "plan_priority" -> new Conditions.PlanPriorityIs(PlanPriority.forKey((String) value).ordinal());
            case "popularity" -> new Conditions.PopularityAtLeast((float) this.atLeast(value));
            case "neutrality" -> new Conditions.NeutralityAtLeast((float) this.atLeast(value));
            case "relation_with" -> {
                Map<String, Object> map = this.map(value);
                yield new Conditions.RelationAtLeast(this.target(map.get("who")), (int) this.number(map.get("at_least")));
            }
            case "alliance_with" -> new Conditions.HasRelationship(this.ecsConstants.alliedWith(), this.target(value));
            case "war_with" -> new Conditions.AtWarWith(this.target(value));
            case "guarantee" -> new Conditions.HasRelationship(this.ecsConstants.guarantees(), this.target(value));
            case "military_access" -> new Conditions.HasMilitaryAccess(this.target(value));
            case "vassal_of" -> new Conditions.VassalOf(this.target(value));
            case "is_subject" -> new Conditions.IsSubject(this.bool(value));
            case "neighbour" -> new Conditions.Neighbour(this.target(value));
            case "ai" -> new Conditions.Ai(this.bool(value));
            case "has_country_flag" -> new Conditions.HasCountryFlag(this.countryFlag(this.string(value)));
            case "has_country_modifier" -> new Conditions.HasCountryModifier(this.countryModifier(this.string(value)));
            case "head_of_state" -> {
                long id = this.leader(value);
                yield this.isMinister(id) ? new Conditions.HeadOfStateIs(id, 0) : new Conditions.HeadOfStateIs(0, id);
            }
            case "head_of_government" -> {
                long id = this.leader(value);
                yield this.isMinister(id) ? new Conditions.HeadOfGovernmentIs(id, 0) : new Conditions.HeadOfGovernmentIs(0, id);
            }
            case "owns" -> new Conditions.Owns(this.province(value));
            case "controls" -> new Conditions.Controls(this.province(value));
            case "lost_national" -> new Conditions.LostNationalAtLeast((float) this.atLeast(value));
            default -> throw this.error("condition " + key + " inconnue ou hors d'une portée pays");
        };
    }

    private Condition provincePredicate(String key, Object value) {
        return switch (key) {
            case "is_core" -> new Conditions.IsCore(this.target(value));
            case "controlled_by" -> new Conditions.ControlledBy(this.target(value));
            case "owned_by" -> new Conditions.OwnedBy(this.target(value));
            case "region" -> new Conditions.RegionIs(this.region(value));
            case "continent" -> new Conditions.ContinentIs(this.named(value));
            case "has_province_modifier" -> new Conditions.HasProvinceModifier(this.provinceModifier(this.string(value)));
            case "is_capital" -> this.bool(value) ? new Conditions.IsCapital() : new Conditions.Not(new Conditions.IsCapital());
            default -> throw this.error("condition " + key + " inconnue ou hors d'une portée province");
        };
    }

    Effect effects(Object node, Scope scope) {
        if (node == null) {
            return new Effects.EffectList(new Effect[0]);
        }
        List<Effect> effects = new ObjectList<>();
        for (Object item : this.list(node)) {
            Map<String, Object> map = this.map(item);
            if (map.containsKey("scope")) {
                effects.add(this.scoped(map, scope));
                continue;
            }
            if (map.containsKey("limit")) {
                Condition limit = this.condition(map.get("limit"), scope);
                List<Effect> body = new ObjectList<>();
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    if (!entry.getKey().equals("limit")) {
                        body.add(this.effect(entry.getKey(), entry.getValue(), scope));
                    }
                }
                effects.add(new Effects.Conditional(limit, new Effects.EffectList(body.toArray(new Effect[0]))));
                continue;
            }
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                effects.add(this.effect(entry.getKey(), entry.getValue(), scope));
            }
        }
        return new Effects.EffectList(effects.toArray(new Effect[0]));
    }

    private Effect scoped(Map<String, Object> map, Scope scope) {
        String kind = this.string(map.get("scope"));
        Object limit = map.get("limit");
        Object body = map.get("effects");
        return switch (kind) {
            case "random_owned" -> {
                this.require(scope, Scope.COUNTRY, Scope.PROVINCE, kind);
                yield new Effects.RandomOwnedProvince(this.condition(limit, Scope.PROVINCE), this.effects(body, Scope.PROVINCE));
            }
            case "any_owned" -> {
                this.require(scope, Scope.COUNTRY, Scope.PROVINCE, kind);
                yield new Effects.AnyOwnedProvince(this.condition(limit, Scope.PROVINCE), this.effects(body, Scope.PROVINCE));
            }
            case "random_country" -> new Effects.RandomCountry(this.condition(limit, Scope.COUNTRY), this.effects(body, Scope.COUNTRY), false);
            case "any_country" -> new Effects.AnyCountry(this.condition(limit, Scope.COUNTRY), this.effects(body, Scope.COUNTRY), false);
            case "any_neighbor_country" -> {
                this.require(scope, Scope.COUNTRY, Scope.COUNTRY, kind);
                yield new Effects.AnyCountry(this.condition(limit, Scope.COUNTRY), this.effects(body, Scope.COUNTRY), true);
            }
            case "owner" -> {
                this.require(scope, Scope.PROVINCE, Scope.COUNTRY, kind);
                yield new Effects.OwnerScope(this.condition(limit, Scope.COUNTRY), this.effects(body, Scope.COUNTRY));
            }
            case "capital_scope" -> {
                this.require(scope, Scope.COUNTRY, Scope.PROVINCE, kind);
                yield new Effects.CapitalScope(this.condition(limit, Scope.PROVINCE), this.effects(body, Scope.PROVINCE));
            }
            case "random_neighbor_province" -> {
                this.require(scope, Scope.PROVINCE, Scope.PROVINCE, kind);
                yield new Effects.RandomNeighborProvince(this.condition(limit, Scope.PROVINCE), this.effects(body, Scope.PROVINCE));
            }
            default -> throw this.error("portée d'effets " + kind + " inconnue");
        };
    }

    private Effect effect(String key, Object value, Scope scope) {
        switch (key) {
            case "country_scope" -> {
                Map<String, Object> map = this.map(value);
                return new Effects.CountryScope(this.target(map.get("tag")), this.condition(map.get("limit"), Scope.COUNTRY),
                    this.effects(map.get("effects"), Scope.COUNTRY));
            }
            case "province_scope" -> {
                Map<String, Object> map = this.map(value);
                return new Effects.ProvinceScope(this.province(map.get("id")), Conditions.ALWAYS, this.effects(map.get("effects"), Scope.PROVINCE));
            }
            case "region_scope" -> {
                Map<String, Object> map = this.map(value);
                return new Effects.RegionScope(this.region(map.get("region")), this.effects(map.get("effects"), Scope.PROVINCE));
            }
            case "ideology_scope" -> {
                Map<String, Object> map = this.map(value);
                return new Effects.IdeologyScope(this.entity(map.get("ideology"), Ideology.class), this.effects(map.get("effects"), scope));
            }
            case "random" -> {
                Map<String, Object> map = this.map(value);
                return new Effects.RandomChance(this.number(map.get("chance")), this.effects(map.get("effects"), scope));
            }
            case "random_list" -> {
                List<?> branches = this.list(value);
                double[] chances = new double[branches.size()];
                Effect[] bodies = new Effect[branches.size()];
                double total = 0d;
                for (int b = 0; b < branches.size(); b++) {
                    Map<String, Object> branch = this.map(branches.get(b));
                    chances[b] = this.number(branch.get("chance"));
                    bodies[b] = this.effects(branch.get("effects"), scope);
                    total += chances[b];
                }
                return new Effects.RandomList(chances, bodies, total);
            }
            case "set_global_flag" -> {
                return new Effects.SetGlobalFlag(this.globalFlag(this.string(value)), true);
            }
            case "clr_global_flag" -> {
                return new Effects.SetGlobalFlag(this.globalFlag(this.string(value)), false);
            }
            case "add_core", "remove_core" -> {
                boolean added = key.equals("add_core");
                if (value instanceof Map<?, ?>) {
                    Map<String, Object> map = this.map(value);
                    return new Effects.Cores(this.provinces(map.get("provinces")), this.target(map.get("of")), added);
                }
                this.require(scope, Scope.PROVINCE, Scope.PROVINCE, key);
                return new Effects.Cores(null, this.target(value), added);
            }
            case "secede_province" -> {
                int pending = this.registry.pendingEffect(key);
                if (value instanceof Map<?, ?>) {
                    Map<String, Object> map = this.map(value);
                    return new Effects.SecedeProvinces(this.provinces(map.get("provinces")), this.target(map.get("to")), pending);
                }
                this.require(scope, Scope.PROVINCE, Scope.PROVINCE, key);
                return new Effects.SecedeProvinces(null, this.target(value), pending);
            }
            case "add_province_modifier" -> {
                this.require(scope, Scope.PROVINCE, Scope.PROVINCE, key);
                Map<String, Object> map = this.map(value);
                return new Effects.AddModifier(this.provinceModifier(this.string(map.get("name"))), (int) this.number(map.get("duration")), true);
            }
            case "remove_province_modifier" -> {
                this.require(scope, Scope.PROVINCE, Scope.PROVINCE, key);
                return new Effects.RemoveModifier(this.provinceModifier(this.string(value)), true);
            }
            default -> {
                if (PENDING_EFFECTS.contains(key)) {
                    return this.pending(key);
                }
                if (scope == Scope.PROVINCE) {
                    return new Effects.OwnerScope(Conditions.ALWAYS, new Effects.EffectList(new Effect[]{this.countryEffect(key, value)}));
                }
                return this.countryEffect(key, value);
            }
        }
    }

    private Effect countryEffect(String key, Object value) {
        return switch (key) {
            case "set_country_flag" -> new Effects.SetCountryFlag(this.countryFlag(this.string(value)), true);
            case "clr_country_flag" -> new Effects.SetCountryFlag(this.countryFlag(this.string(value)), false);
            case "add_country_modifier" -> {
                Map<String, Object> map = this.map(value);
                yield new Effects.AddModifier(this.countryModifier(this.string(map.get("name"))), (int) this.number(map.get("duration")), false);
            }
            case "remove_country_modifier" -> new Effects.RemoveModifier(this.countryModifier(this.string(value)), false);
            case "country_event" -> {
                EventDefinition event = this.eventsById.get((int) this.number(value));
                if (event == null) {
                    throw this.error("country_event vers un événement inconnu " + value);
                }
                yield new Effects.CountryEvent(event);
            }
            case "relation" -> {
                Map<String, Object> map = this.map(value);
                Object who = map.get("who");
                if (this.organisations.contains(who)) {
                    yield this.pending(RELATION_ORGANISATION);
                }
                yield new Effects.Relation(this.target(who), (int) this.number(map.get("value")));
            }
            case "war_exhaustion" -> new Effects.WarExhaustion((float) this.number(value));
            case "militancy" -> new Effects.Militancy((float) this.number(value));
            case "national_unity" -> new Effects.NationalUnity((float) this.number(value));
            case "plan_priority" -> new Effects.SetPlanPriority(PlanPriority.forKey((String) value).ordinal());
            case "popularity" -> new Effects.Popularity((float) this.number(value));
            case "neutrality" -> new Effects.Neutrality((float) this.number(value));
            case "set_law" -> {
                Map<String, Object> map = this.map(value);
                yield new Effects.SetLaw(this.law(map.get("group"), map.get("to")));
            }
            case "election" -> new Effects.Elections(this.bool(value));
            case "start_election" -> new Effects.Elections(true);
            case "head_of_state", "head_of_government" -> {
                long id = this.leader(value);
                boolean headOfState = key.equals("head_of_state");
                yield this.isMinister(id) ? new Effects.SetLeader(id, 0, headOfState) : new Effects.SetLeader(0, id, headOfState);
            }
            case "kill_leader" -> new Effects.KillLeader(this.entity(value, Minister.class));
            case "create_alliance" -> new Effects.Alliance(this.target(value), true);
            case "leave_alliance" -> new Effects.Alliance(this.target(value), false);
            case "guarantee" -> new Effects.Guarantee(this.target(value));
            case "military_access" -> new Effects.MilitaryAccess(this.target(value));
            case "war" -> new Effects.DeclareWar(this.target(value), WarGoal.STATUS_QUO);
            case "civil_war" -> new Effects.DeclareWar(this.target(value), WarGoal.CIVIL_WAR);
            case "reinforcements" -> {
                Reinforcement reinforcement = this.reinforcements.get(this.string(value));
                if (reinforcement == null) {
                    throw this.error("renfort inconnu " + value);
                }
                yield new Effects.Reinforce(reinforcement);
            }
            case "cede_claimed" -> {
                Map<String, Object> map = this.map(value);
                yield new Effects.CedeClaimed(this.target(map.get("to")), new LongSet(this.provinces(map.get("except"))));
            }
            case "end_war" -> new Effects.EndWar(this.target(value));
            case "join_war" -> new Effects.JoinWar(this.target(value));
            case "release" -> new Effects.Release(new Effects.SubjectStatus(this.target(value), true, this.registry.pendingEffect(key)));
            case "release_vassal" -> new Effects.Release(new Effects.SubjectStatus(this.target(value), false, this.registry.pendingEffect(key)));
            case "liberate_puppet" -> new Effects.SubjectStatus(this.target(value), true, this.registry.pendingEffect(key));
            case "create_vassal" -> new Effects.SubjectStatus(this.target(value), false, this.registry.pendingEffect(key));
            case "non_aggression_pact" -> new Effects.EffectList(new Effect[0]);
            default -> throw this.error("effet " + key + " inconnu");
        };
    }

    private Effect pending(String key) {
        this.pendingEffects++;
        return new Effects.Pending(this.registry.pendingEffect(key));
    }

    private Scope require(Scope scope, Scope expected, Scope inner, String key) {
        if (scope != expected) {
            throw this.error(key + " exige une portée " + expected);
        }
        return inner;
    }

    private Target target(Object value) {
        String tag = this.string(value);
        if (tag.equals("THIS")) {
            return Target.ROOT;
        }
        if (tag.equals("FROM")) {
            return Target.SENDER;
        }
        long countryId = this.ecsWorld.lookup(tag);
        if (countryId == 0 || !this.ecsWorld.obtainEntityView(countryId).has(this.ecsConstants.countryTag())) {
            throw this.error("pays inconnu " + tag);
        }
        return new Target(Target.ENTITY, countryId);
    }

    private long[] provinces(Object value) {
        List<?> ids = this.list(value);
        long[] provinceIds = new long[ids.size()];
        for (int p = 0; p < provinceIds.length; p++) {
            provinceIds[p] = this.province(ids.get(p));
        }
        return provinceIds;
    }

    private long province(Object value) {
        long provinceId = this.ecsWorld.lookup(String.valueOf((int) this.number(value)));
        if (provinceId == 0 || !this.ecsWorld.obtainEntityView(provinceId).has(Province.class)) {
            throw this.error("province inconnue " + value);
        }
        return provinceId;
    }

    private long region(Object value) {
        long regionId = this.ecsWorld.lookup(this.string(value));
        if (regionId == 0 || !this.ecsWorld.obtainEntityView(regionId).has(this.ecsConstants.regionTag())) {
            throw this.error("région inconnue " + value);
        }
        return regionId;
    }

    private long law(Object group, Object name) {
        long lawId = this.entity(name, Law.class);
        long groupId = this.entity(group, LawGroup.class);
        if (this.ecsWorld.obtainEntityView(lawId).<LawView>getView(Law.class).lawGroupId() != groupId) {
            throw this.error("loi " + name + " hors du groupe " + group);
        }
        return lawId;
    }

    private int lawGroupIndex(long lawId) {
        long groupId = this.ecsWorld.obtainEntityView(lawId).<LawView>getView(Law.class).lawGroupId();
        return this.ecsWorld.obtainEntityView(groupId).<LawGroupView>getView(LawGroup.class).index();
    }

    private long idea(Object value) {
        return this.named(value);
    }

    private long leader(Object value) {
        return this.named(value);
    }

    private boolean isMinister(long entityId) {
        return this.ecsWorld.obtainEntityView(entityId).has(Minister.class);
    }

    private long named(Object value) {
        long entityId = this.ecsWorld.lookup(this.string(value));
        if (entityId == 0) {
            throw this.error("nom inconnu " + value);
        }
        return entityId;
    }

    private long entity(Object value, Class<?> component) {
        long entityId = this.ecsWorld.lookup(this.string(value));
        if (entityId == 0) {
            throw this.error(component.getSimpleName() + " inconnu " + value);
        }
        EntityView entity = this.ecsWorld.obtainEntityView(entityId);
        if (!entity.has(component)) {
            throw this.error(value + " n'est pas un " + component.getSimpleName());
        }
        return entityId;
    }

    private double atLeast(Object value) {
        return this.number(this.map(value).get("at_least"));
    }

    private double number(Object value) {
        if (!(value instanceof Number number)) {
            throw this.error("nombre attendu : " + value);
        }
        return number.doubleValue();
    }

    private boolean bool(Object value) {
        if (!(value instanceof Boolean bool)) {
            throw this.error("booléen attendu : " + value);
        }
        return bool;
    }

    private String string(Object value) {
        if (!(value instanceof String string)) {
            throw this.error("texte attendu : " + value);
        }
        return string;
    }

    private List<?> list(Object value) {
        if (!(value instanceof List<?> list)) {
            throw this.error("liste attendue : " + value);
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> map(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw this.error("objet attendu : " + value);
        }
        return (Map<String, Object>) map;
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException("Événement " + this.where + " : " + message);
    }
}
