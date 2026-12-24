package com.populaire.projetguerrefroide.system.event;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import io.github.elebras1.flecs.EntityView;

public final class Conditions {
    public static final Condition ALWAYS = new Constant(Condition.TRUE);
    public static final Condition NEVER = new Constant(Condition.FALSE);
    public static final Condition UNKNOWN = new Constant(Condition.UNKNOWN);

    private Conditions() {
    }

    public static long requiredCountry(Condition condition) {
        if (condition instanceof Tag tag && tag.target().kind() == Target.ENTITY) {
            return tag.target().entityId();
        }
        if (condition instanceof All all) {
            for (Condition child : all.children()) {
                long countryId = requiredCountry(child);
                if (countryId != 0) {
                    return countryId;
                }
            }
        }
        return 0;
    }

    static CountryView country(EventContext context, long countryId) {
        return context.world.obtainEntityView(countryId).getView(Country.class);
    }

    static ProvinceView province(EventContext context, long provinceId) {
        return context.world.obtainEntityView(provinceId).getView(Province.class);
    }

    static CountryPoliticsView politics(EventContext context, long countryId) {
        return context.world.obtainEntityView(countryId).getView(CountryPolitics.class);
    }

    static int ideologyIndex(EventContext context, long ideologyId) {
        return context.world.obtainEntityView(ideologyId).<IdeologyView>getView(Ideology.class).index();
    }

    public record Constant(int value) implements Condition {
        @Override
        public int test(EventContext context) {
            return this.value;
        }
    }

    public record All(Condition[] children) implements Condition {
        @Override
        public int test(EventContext context) {
            int result = TRUE;
            for (Condition child : this.children) {
                int value = child.test(context);
                if (value == FALSE) {
                    return FALSE;
                }
                if (value == UNKNOWN) {
                    result = UNKNOWN;
                }
            }
            return result;
        }
    }

    public record Any(Condition[] children) implements Condition {
        @Override
        public int test(EventContext context) {
            int result = FALSE;
            for (Condition child : this.children) {
                int value = child.test(context);
                if (value == TRUE) {
                    return TRUE;
                }
                if (value == UNKNOWN) {
                    result = UNKNOWN;
                }
            }
            return result;
        }
    }

    public record Not(Condition child) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.not(this.child.test(context));
        }
    }

    public record Tag(Target target) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.country == this.target.resolve(context));
        }
    }

    public record Exists(Target target) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.registry.exists(this.target.resolve(context)));
        }
    }

    public record IdeologyIs(long ideologyId, boolean ofRoot) implements Condition {
        @Override
        public int test(EventContext context) {
            long expected = this.ofRoot ? country(context, context.root).ideologyId() : this.ideologyId;
            return Condition.of(country(context, context.country).ideologyId() == expected);
        }
    }

    public record GovernmentIs(long governmentId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(country(context, context.country).governmentId() == this.governmentId);
        }
    }

    public record LawIs(int groupIndex, long lawId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(country(context, context.country).activeLawIds(this.groupIndex) == this.lawId);
        }
    }

    public record IdentityIs(long ideaId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(country(context, context.country).identityId() == this.ideaId);
        }
    }

    public record AttitudeIs(long ideaId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(country(context, context.country).attitudeId() == this.ideaId);
        }
    }

    public record NationalUnityAtLeast(float value) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(politics(context, context.country).nationalUnity() >= this.value);
        }
    }

    public record WarExhaustionAtLeast(float value) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.world.obtainEntityView(context.country).<CountryExhaustionView>getView(CountryExhaustion.class).value() >= this.value);
        }
    }

    public record MilitancyAtLeast(float value) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(politics(context, context.country).militancy() >= this.value);
        }
    }

    public record PlanStarted(int outcome) implements Condition {
        @Override
        public int test(EventContext context) {
            CountryPlanView countryPlan = context.world.obtainEntityView(context.country).getView(CountryPlan.class);
            int day = context.world.obtainEntityView(context.ecsConstants.economyCalendar()).<EconomyCalendarView>getView(EconomyCalendar.class).day();
            return Condition.of(countryPlan.number() > 0 && countryPlan.startDay() == day && PlanUtils.outcome(countryPlan) == this.outcome);
        }
    }

    public record PlanPriorityIs(int priority) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.world.obtainEntityView(context.country).<CountryPlanView>getView(CountryPlan.class).priority() == this.priority);
        }
    }

    public record PopularityAtLeast(float value) implements Condition {
        @Override
        public int test(EventContext context) {
            int ruling = ideologyIndex(context, country(context, context.country).ideologyId());
            return Condition.of(politics(context, context.country).popularity(ruling) * 100f >= this.value);
        }
    }

    public record NeutralityAtLeast(float value) implements Condition {
        @Override
        public int test(EventContext context) {
            CountryDiplomacyView diplomacy = context.world.obtainEntityView(context.country).getView(CountryDiplomacy.class);
            return Condition.of(diplomacy.neutrality() >= this.value);
        }
    }

    public record RelationAtLeast(Target who, int value) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(Effects.relation(context, context.country, this.who.resolve(context)) >= this.value);
        }
    }

    public record HasRelationship(long relationship, Target other) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.world.obtainEntityView(context.country).has(this.relationship, this.other.resolve(context)));
        }
    }

    public record AtWar(boolean expected) implements Condition {
        @Override
        public int test(EventContext context) {
            boolean atWar = WarUtils.atWar(context.world, context.ecsConstants, context.country);
            return Condition.of(atWar == this.expected);
        }
    }

    public record AtWarWith(Target other) implements Condition {
        @Override
        public int test(EventContext context) {
            long otherId = this.other.resolve(context);
            return Condition.of(otherId != 0 && context.registry.exists(otherId)
                && WarUtils.atWar(context.world, context.ecsConstants, context.country, otherId));
        }
    }

    public record VassalOf(Target overlord) implements Condition {
        @Override
        public int test(EventContext context) {
            long overlordId = this.overlord.resolve(context);
            return Condition.of(overlordId != 0 && DiplomacyUtils.overlord(context.world, context.ecsConstants, context.country) == overlordId);
        }
    }

    public record IsSubject(boolean expected) implements Condition {
        @Override
        public int test(EventContext context) {
            boolean subject = !DiplomacyUtils.sovereign(context.world, context.ecsConstants, context.country);
            return Condition.of(subject == this.expected);
        }
    }

    public record HasMilitaryAccess(Target host) implements Condition {
        @Override
        public int test(EventContext context) {
            long hostId = this.host.resolve(context);
            return Condition.of(hostId != 0 && DiplomacyUtils.hasMilitaryAccess(context.world, context.ecsConstants, context.country, hostId));
        }
    }

    public record Neighbour(Target other) implements Condition {
        @Override
        public int test(EventContext context) {
            int country = context.registry.countryIndex(context.country);
            int other = context.registry.countryIndex(this.other.resolve(context));
            return Condition.of(country >= 0 && other >= 0 && context.registry.neighbours(country, other));
        }
    }

    public record YearAtLeast(int value) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.year >= this.value);
        }
    }

    public record MonthAtLeast(int value) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.month >= this.value);
        }
    }

    public record Ai(boolean expected) implements Condition {
        @Override
        public int test(EventContext context) {
            boolean ai = !context.world.obtainEntityView(context.country).has(context.ecsConstants.player());
            return Condition.of(ai == this.expected);
        }
    }

    public record HasCountryFlag(long flagId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.world.obtainEntityView(context.country).has(context.ecsConstants.countryFlag(), this.flagId));
        }
    }

    public record HasGlobalFlag(long flagId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(context.world.obtainEntityView(this.flagId).has(context.ecsConstants.globalFlagSet()));
        }
    }

    public record HasCountryModifier(long modifierId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(Effects.hasModifier(context, context.country, this.modifierId));
        }
    }

    public record HasProvinceModifier(long modifierId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(Effects.hasModifier(context, context.province, this.modifierId));
        }
    }

    public record HeadOfStateIs(long ministerId, long typeId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(leaderMatches(context, country(context, context.country).headOfStateId(), this.ministerId, this.typeId));
        }
    }

    public record HeadOfGovernmentIs(long ministerId, long typeId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(leaderMatches(context, country(context, context.country).headOfGovernmentId(), this.ministerId, this.typeId));
        }
    }

    static boolean leaderMatches(EventContext context, long leaderId, long ministerId, long typeId) {
        if (leaderId == 0) {
            return false;
        }
        if (ministerId != 0) {
            return leaderId == ministerId;
        }
        return context.world.obtainEntityView(leaderId).<MinisterView>getView(Minister.class).typeId() == typeId;
    }

    public record Owns(long provinceId) implements Condition {
        @Override
        public int test(EventContext context) {
            long ownerId = province(context, this.provinceId).ownerId();
            return Condition.of(ownerId == context.country || DiplomacyUtils.administrator(context.world, context.ecsConstants, ownerId) == context.country);
        }
    }

    public record Controls(long provinceId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(province(context, this.provinceId).controllerId() == context.country);
        }
    }

    public record LostNationalAtLeast(float value) implements Condition {
        @Override
        public int test(EventContext context) {
            int country = context.registry.countryIndex(context.country);
            return Condition.of(context.registry.lostNational(country) >= this.value);
        }
    }

    public record IsCore(Target country) implements Condition {
        @Override
        public int test(EventContext context) {
            ProvinceView province = province(context, context.province);
            long countryId = this.country.resolve(context);
            for (int k = 0; k < province.coreIdsLength(); k++) {
                if (province.coreIds(k) == countryId) {
                    return TRUE;
                }
            }
            return FALSE;
        }
    }

    public record ControlledBy(Target country) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(province(context, context.province).controllerId() == this.country.resolve(context));
        }
    }

    public record OwnedBy(Target country) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(province(context, context.province).ownerId() == this.country.resolve(context));
        }
    }

    public record RegionIs(long regionId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(province(context, context.province).regionId() == this.regionId);
        }
    }

    public record ContinentIs(long continentId) implements Condition {
        @Override
        public int test(EventContext context) {
            return Condition.of(province(context, context.province).continentId() == this.continentId);
        }
    }

    public record IsCapital() implements Condition {
        @Override
        public int test(EventContext context) {
            long ownerId = province(context, context.province).ownerId();
            return Condition.of(ownerId != 0 && country(context, ownerId).capitalId() == context.province);
        }
    }

    public record CountryScope(Target target, Condition condition) implements Condition {
        @Override
        public int test(EventContext context) {
            long country = context.country;
            long province = context.province;
            context.country = this.target.resolve(context);
            context.province = 0;
            int value = this.condition.test(context);
            context.country = country;
            context.province = province;
            return value;
        }
    }

    public record ProvinceScope(long provinceId, Condition condition) implements Condition {
        @Override
        public int test(EventContext context) {
            long province = context.province;
            context.province = this.provinceId;
            int value = this.condition.test(context);
            context.province = province;
            return value;
        }
    }

    public record CapitalScope(Condition condition) implements Condition {
        @Override
        public int test(EventContext context) {
            long province = context.province;
            context.province = country(context, context.country).capitalId();
            int value = this.condition.test(context);
            context.province = province;
            return value;
        }
    }

    public record Owner(Condition condition) implements Condition {
        @Override
        public int test(EventContext context) {
            long country = context.country;
            long province = context.province;
            context.country = province(context, province).ownerId();
            context.province = 0;
            int value = context.country == 0 ? FALSE : this.condition.test(context);
            context.country = country;
            context.province = province;
            return value;
        }
    }

    public record RegionScope(long regionId, Condition condition) implements Condition {
        @Override
        public int test(EventContext context) {
            int region = context.registry.regionIndex(this.regionId);
            long province = context.province;
            int result = TRUE;
            for (int k = 0; k < context.registry.regionCount(region) && result != FALSE; k++) {
                context.province = context.registry.regionProvince(region, k);
                int value = this.condition.test(context);
                if (value != TRUE) {
                    result = value;
                }
            }
            context.province = province;
            return result;
        }
    }

    public record AnyOwnedProvince(Condition condition) implements Condition {
        @Override
        public int test(EventContext context) {
            int country = context.registry.countryIndex(context.country);
            long province = context.province;
            int result = FALSE;
            for (int k = 0; k < context.registry.ownedCount(country) && result != TRUE; k++) {
                context.province = context.registry.ownedProvince(country, k);
                int value = this.condition.test(context);
                if (value != FALSE) {
                    result = value;
                }
            }
            context.province = province;
            return result;
        }
    }

    public record AnyNeighborProvince(Condition condition) implements Condition {
        @Override
        public int test(EventContext context) {
            long province = context.province;
            int count = Effects.adjacencyCount(context, province);
            int result = FALSE;
            for (int a = 0; a < count && result != TRUE; a++) {
                long neighbourId = Effects.landAdjacency(context, province, a);
                if (neighbourId == 0) {
                    continue;
                }
                context.province = neighbourId;
                int value = this.condition.test(context);
                context.province = province;
                if (value != FALSE) {
                    result = value;
                }
            }
            return result;
        }
    }

    public record AnyCountry(Condition condition, boolean neighboursOnly) implements Condition {
        @Override
        public int test(EventContext context) {
            long country = context.country;
            long province = context.province;
            int self = context.registry.countryIndex(country);
            int result = FALSE;
            for (int c = 0; c < context.registry.countryCount() && result != TRUE; c++) {
                long candidate = context.registry.countryId(c);
                if (!context.registry.exists(candidate) || (this.neighboursOnly && !context.registry.neighbours(self, c))) {
                    continue;
                }
                context.country = candidate;
                context.province = 0;
                int value = this.condition.test(context);
                if (value != FALSE) {
                    result = value;
                }
            }
            context.country = country;
            context.province = province;
            return result;
        }
    }
}
