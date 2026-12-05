package com.populaire.projetguerrefroide.system.event;

import com.github.tommyettinger.ds.LongSet;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import com.populaire.projetguerrefroide.system.territory.TerritoryUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.Entity;
import io.github.elebras1.flecs.EntityView;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class Effects {

    private Effects() {
    }

    static int relation(EventContext context, long countryId, long otherId) {
        EntityView country = context.world.obtainEntityView(countryId);
        if (!country.has(DiplomaticRelation.class, otherId)) {
            return 0;
        }
        return country.<DiplomaticRelationView>getView(DiplomaticRelation.class, otherId).value();
    }

    static boolean hasModifier(EventContext context, long holderId, long modifierId) {
        EntityView holder = context.world.obtainEntityView(holderId);
        return holder.has(EventModifier.class, modifierId)
            && holder.<EventModifierView>getView(EventModifier.class, modifierId).endDay() > context.today;
    }

    static void addModifier(EventContext context, long holderId, long modifierId, int duration) {
        int endDay = duration == PERMANENT_EVENT_MODIFIER ? Integer.MAX_VALUE : context.today + duration;
        context.world.obtainEntity(holderId).set(new EventModifier(endDay), modifierId);
    }

    static void setRelation(EventContext context, long countryId, long otherId, int value) {
        context.world.obtainEntity(countryId).set(new DiplomaticRelation(value), otherId);
    }

    public record EffectList(Effect[] effects, boolean[] targeted, long[] targets) implements Effect {
        public EffectList(Effect[] effects) {
            this(effects, new boolean[effects.length], new long[effects.length]);
            for (int e = 0; e < effects.length; e++) {
                this.targeted[e] = effects[e] instanceof TargetedEffect;
            }
        }

        @Override
        public void apply(EventContext context) {
            for (int e = 0; e < this.effects.length; e++) {
                if (this.targeted[e]) {
                    this.targets[e] = ((TargetedEffect) this.effects[e]).select(context);
                }
            }
            for (int e = 0; e < this.effects.length; e++) {
                if (!this.targeted[e]) {
                    this.effects[e].apply(context);
                } else if (this.targets[e] != 0) {
                    ((TargetedEffect) this.effects[e]).applyTo(context, this.targets[e]);
                }
            }
        }
    }

    public record Pending(int index) implements Effect {
        @Override
        public void apply(EventContext context) {
            context.registry.countPendingEffect(this.index);
        }
    }

    public record Conditional(Condition limit, Effect body) implements TargetedEffect {
        @Override
        public long select(EventContext context) {
            return this.limit.test(context) == Condition.TRUE ? 1 : 0;
        }

        @Override
        public void applyTo(EventContext context, long target) {
            this.body.apply(context);
        }
    }

    public record CountryScope(Target target, Condition limit, Effect body) implements TargetedEffect {
        @Override
        public long select(EventContext context) {
            long target = this.target.resolve(context);
            if (target == 0) {
                return 0;
            }
            long country = context.country;
            long province = context.province;
            context.country = target;
            context.province = 0;
            int passed = this.limit.test(context);
            context.country = country;
            context.province = province;
            return passed == Condition.TRUE ? target : 0;
        }

        @Override
        public void applyTo(EventContext context, long target) {
            long country = context.country;
            long province = context.province;
            context.country = target;
            context.province = 0;
            this.body.apply(context);
            context.country = country;
            context.province = province;
        }
    }

    public record OwnerScope(Condition limit, Effect body) implements TargetedEffect {
        @Override
        public long select(EventContext context) {
            long owner = Conditions.province(context, context.province).ownerId();
            if (owner == 0) {
                return 0;
            }
            long country = context.country;
            long province = context.province;
            context.country = owner;
            context.province = 0;
            int passed = this.limit.test(context);
            context.country = country;
            context.province = province;
            return passed == Condition.TRUE ? owner : 0;
        }

        @Override
        public void applyTo(EventContext context, long target) {
            long country = context.country;
            long province = context.province;
            context.country = target;
            context.province = 0;
            this.body.apply(context);
            context.country = country;
            context.province = province;
        }
    }

    public record ProvinceScope(long provinceId, Condition limit, Effect body) implements TargetedEffect {
        @Override
        public long select(EventContext context) {
            return provinceLimit(context, this.provinceId, this.limit) ? this.provinceId : 0;
        }

        @Override
        public void applyTo(EventContext context, long target) {
            applyInProvince(context, target, this.body);
        }
    }

    public record CapitalScope(Condition limit, Effect body) implements TargetedEffect {
        @Override
        public long select(EventContext context) {
            long capital = Conditions.country(context, context.country).capitalId();
            return capital != 0 && provinceLimit(context, capital, this.limit) ? capital : 0;
        }

        @Override
        public void applyTo(EventContext context, long target) {
            applyInProvince(context, target, this.body);
        }
    }

    public record RandomOwnedProvince(Condition limit, Effect body) implements TargetedEffect {
        @Override
        public long select(EventContext context) {
            int country = context.registry.countryIndex(context.country);
            int matches = 0;
            for (int k = 0; k < context.registry.ownedCount(country); k++) {
                if (provinceLimit(context, context.registry.ownedProvince(country, k), this.limit)) {
                    matches++;
                }
            }
            if (matches == 0) {
                return 0;
            }
            int chosen = (int) (context.draw() * matches);
            for (int k = 0; k < context.registry.ownedCount(country); k++) {
                long provinceId = context.registry.ownedProvince(country, k);
                if (provinceLimit(context, provinceId, this.limit) && chosen-- == 0) {
                    return provinceId;
                }
            }
            return 0;
        }

        @Override
        public void applyTo(EventContext context, long target) {
            applyInProvince(context, target, this.body);
        }
    }

    public record AnyOwnedProvince(Condition limit, Effect body) implements Effect {
        @Override
        public void apply(EventContext context) {
            int country = context.registry.countryIndex(context.country);
            for (int k = 0; k < context.registry.ownedCount(country); k++) {
                long provinceId = context.registry.ownedProvince(country, k);
                if (provinceLimit(context, provinceId, this.limit)) {
                    applyInProvince(context, provinceId, this.body);
                }
            }
        }
    }

    public record RandomNeighborProvince(Condition limit, Effect body) implements TargetedEffect {
        @Override
        public long select(EventContext context) {
            long origin = context.province;
            int matches = 0;
            int count = adjacencyCount(context, origin);
            for (int a = 0; a < count; a++) {
                if (provinceLimit(context, adjacency(context, origin, a), this.limit)) {
                    matches++;
                }
            }
            if (matches == 0) {
                return 0;
            }
            int chosen = (int) (context.draw() * matches);
            for (int a = 0; a < count; a++) {
                long provinceId = adjacency(context, origin, a);
                if (provinceLimit(context, provinceId, this.limit) && chosen-- == 0) {
                    return provinceId;
                }
            }
            return 0;
        }

        @Override
        public void applyTo(EventContext context, long target) {
            applyInProvince(context, target, this.body);
        }
    }

    public record RegionScope(long regionId, Effect body) implements Effect {
        @Override
        public void apply(EventContext context) {
            int region = context.registry.regionIndex(this.regionId);
            for (int k = 0; k < context.registry.regionCount(region); k++) {
                applyInProvince(context, context.registry.regionProvince(region, k), this.body);
            }
        }
    }

    public record RandomCountry(Condition limit, Effect body, boolean neighboursOnly) implements TargetedEffect {
        @Override
        public long select(EventContext context) {
            int self = context.registry.countryIndex(context.country);
            int matches = 0;
            for (int c = 0; c < context.registry.countryCount(); c++) {
                if (this.candidate(context, self, c)) {
                    matches++;
                }
            }
            if (matches == 0) {
                return 0;
            }
            int chosen = (int) (context.draw() * matches);
            for (int c = 0; c < context.registry.countryCount(); c++) {
                if (this.candidate(context, self, c) && chosen-- == 0) {
                    return context.registry.countryId(c);
                }
            }
            return 0;
        }

        private boolean candidate(EventContext context, int self, int index) {
            long countryId = context.registry.countryId(index);
            if (!context.registry.exists(countryId) || (this.neighboursOnly && !context.registry.neighbours(self, index))) {
                return false;
            }
            return countryLimit(context, countryId, this.limit);
        }

        @Override
        public void applyTo(EventContext context, long target) {
            applyInCountry(context, target, this.body);
        }
    }

    public record AnyCountry(Condition limit, Effect body, boolean neighboursOnly) implements Effect {
        @Override
        public void apply(EventContext context) {
            int self = context.registry.countryIndex(context.country);
            for (int c = 0; c < context.registry.countryCount(); c++) {
                long countryId = context.registry.countryId(c);
                if (!context.registry.exists(countryId) || (this.neighboursOnly && !context.registry.neighbours(self, c))) {
                    continue;
                }
                if (countryLimit(context, countryId, this.limit)) {
                    applyInCountry(context, countryId, this.body);
                }
            }
        }
    }

    public record IdeologyScope(long ideologyId, Effect body) implements Effect {
        @Override
        public void apply(EventContext context) {
            long ideology = context.ideology;
            context.ideology = this.ideologyId;
            this.body.apply(context);
            context.ideology = ideology;
        }
    }

    public record RandomChance(double chance, Effect body) implements Effect {
        @Override
        public void apply(EventContext context) {
            if (context.draw() * 100d < this.chance) {
                this.body.apply(context);
            }
        }
    }

    public record RandomList(double[] chances, Effect[] bodies, double total) implements Effect {
        @Override
        public void apply(EventContext context) {
            double draw = context.draw() * this.total;
            for (int b = 0; b < this.bodies.length; b++) {
                draw -= this.chances[b];
                if (draw < 0d) {
                    this.bodies[b].apply(context);
                    return;
                }
            }
        }
    }

    public record SetCountryFlag(long flagId, boolean set) implements Effect {
        @Override
        public void apply(EventContext context) {
            Entity country = context.world.obtainEntity(context.country);
            if (this.set) {
                country.add(context.ecsConstants.countryFlag(), this.flagId);
            } else {
                country.remove(context.ecsConstants.countryFlag(), this.flagId);
            }
        }
    }

    public record SetGlobalFlag(long flagId, boolean set) implements Effect {
        @Override
        public void apply(EventContext context) {
            Entity flag = context.world.obtainEntity(this.flagId);
            if (this.set) {
                flag.add(context.ecsConstants.globalFlagSet());
            } else {
                flag.remove(context.ecsConstants.globalFlagSet());
            }
        }
    }

    public record AddModifier(long modifierId, int duration, boolean province) implements Effect {
        @Override
        public void apply(EventContext context) {
            addModifier(context, this.province ? context.province : context.country, this.modifierId, this.duration);
        }
    }

    public record RemoveModifier(long modifierId, boolean province) implements Effect {
        @Override
        public void apply(EventContext context) {
            context.world.obtainEntity(this.province ? context.province : context.country).remove(EventModifier.class, this.modifierId);
        }
    }

    public record CountryEvent(EventDefinition event) implements Effect {
        @Override
        public void apply(EventContext context) {
            long pendingId = context.world.entity();
            context.world.obtainEntity(pendingId).set(new PendingEvent(context.country, this.event.entityId(), context.root, context.today, 0, 0, false, false));
        }
    }

    public record Relation(Target who, int value) implements Effect {
        @Override
        public void apply(EventContext context) {
            long otherId = this.who.resolve(context);
            if (otherId == 0 || otherId == context.country) {
                return;
            }
            int value = Math.clamp(relation(context, context.country, otherId) + this.value, MIN_RELATION, MAX_RELATION);
            setRelation(context, context.country, otherId, value);
            setRelation(context, otherId, context.country, value);
        }
    }

    public record Alliance(Target other, boolean create) implements Effect {
        @Override
        public void apply(EventContext context) {
            long otherId = this.other.resolve(context);
            if (otherId == 0 || otherId == context.country) {
                return;
            }
            if (this.create) {
                DiplomacyUtils.ally(context.world, context.ecsConstants, context.country, otherId);
            } else {
                DiplomacyUtils.breakAlliance(context.world, context.ecsConstants, context.country, otherId);
            }
        }
    }

    public record Guarantee(Target other) implements Effect {
        @Override
        public void apply(EventContext context) {
            long otherId = this.other.resolve(context);
            if (otherId != 0 && otherId != context.country) {
                DiplomacyUtils.guarantee(context.world, context.ecsConstants, context.country, otherId);
            }
        }
    }

    public record Reinforce(Reinforcement reinforcement) implements Effect {
        @Override
        public void apply(EventContext context) {
            for (Reinforcement.Force force : this.reinforcement.forces()) {
                long formationId = MilitaryUtils.createFormation(context.world, context.country, force.forceTypeTagId(), this.location(context, force), force.baseId(), force.nameId());
                for (Reinforcement.Troop troop : force.troops()) {
                    this.create(context, formationId, troop);
                }
            }
            for (Reinforcement.Wing wing : this.reinforcement.wings()) {
                context.world.obtainEntityView(this.create(context, 0L, wing.troop())).set(new AirWing(context.country, wing.baseId()));
            }
        }

        private long location(EventContext context, Reinforcement.Force force) {
            boolean land = force.forceTypeTagId() == context.ecsConstants.landForceTag();
            return !land || WarUtils.canEnter(context.world, context.ecsConstants, context.country, force.provinceId())
                ? force.provinceId() : Conditions.country(context, context.country).capitalId();
        }

        private long create(EventContext context, long formationId, Reinforcement.Troop troop) {
            return MilitaryUtils.createUnit(context.world, formationId, troop.typeId(), troop.strength(), troop.organisation(), troop.experience(), troop.nameId());
        }
    }

    public record CedeClaimed(Target claimant, LongSet except) implements Effect {
        @Override
        public void apply(EventContext context) {
            long claimantId = this.claimant.resolve(context);
            for (int c = 0; c < context.registry.countryCount(); c++) {
                long ownerId = context.registry.countryId(c);
                if (ownerId != context.country && DiplomacyUtils.overlord(context.world, context.ecsConstants, ownerId) != context.country) {
                    continue;
                }
                for (int k = 0; k < context.registry.ownedCount(c); k++) {
                    long provinceId = context.registry.ownedProvince(c, k);
                    if (!this.except.contains(provinceId) && WarUtils.hasCore(Conditions.province(context, provinceId), claimantId)) {
                        TerritoryUtils.transfer(context.world, provinceId, claimantId);
                    }
                }
            }
        }
    }

    public record DeclareWar(Target enemy, WarGoal goal) implements Effect {
        @Override
        public void apply(EventContext context) {
            long enemyId = this.enemy.resolve(context);
            if (enemyId == 0 || enemyId == context.country || !context.registry.exists(enemyId)
                || WarUtils.warBetween(context.world, context.ecsConstants, context.country, enemyId) != 0) {
                return;
            }
            WarUtils.declare(context.world, context.ecsConstants, context.country, enemyId, this.goal, 0, context.today);
        }
    }

    public record EndWar(Target enemy) implements Effect {
        @Override
        public void apply(EventContext context) {
            long enemyId = this.enemy.resolve(context);
            long warId = enemyId == 0 ? 0 : WarUtils.warBetween(context.world, context.ecsConstants, context.country, enemyId);
            if (warId != 0) {
                long leavingId = WarUtils.leader(context.world, warId, context.country) ? enemyId : context.country;
                WarUtils.withdraw(context.world, context.ecsConstants, warId, leavingId);
            }
        }
    }

    public record JoinWar(Target ally) implements Effect {
        @Override
        public void apply(EventContext context) {
            long allyId = this.ally.resolve(context);
            if (allyId != 0 && allyId != context.country && context.registry.exists(allyId)) {
                WarUtils.joinAlongside(context.world, context.ecsConstants, context.country, allyId);
            }
        }
    }

    public record MilitaryAccess(Target host) implements Effect {
        @Override
        public void apply(EventContext context) {
            long hostId = this.host.resolve(context);
            if (hostId != 0 && hostId != context.country) {
                DiplomacyUtils.grantMilitaryAccess(context.world, context.ecsConstants, context.country, hostId);
            }
        }
    }

    public record SecedeProvinces(long[] provinceIds, Target owner, int pendingIndex) implements Effect {
        @Override
        public void apply(EventContext context) {
            long ownerId = this.owner.resolve(context);
            if (ownerId == 0 || !context.world.obtainEntityView(ownerId).has(CountryMarket.class)) {
                context.registry.countPendingEffect(this.pendingIndex);
                return;
            }
            if (this.provinceIds == null) {
                TerritoryUtils.transfer(context.world, context.province, ownerId);
                return;
            }
            for (long provinceId : this.provinceIds) {
                TerritoryUtils.transfer(context.world, provinceId, ownerId);
            }
        }
    }

    public record Cores(long[] provinceIds, Target country, boolean added) implements Effect {
        @Override
        public void apply(EventContext context) {
            long countryId = this.country.resolve(context);
            if (this.provinceIds == null) {
                this.change(context, context.province, countryId);
                return;
            }
            for (long provinceId : this.provinceIds) {
                this.change(context, provinceId, countryId);
            }
        }

        private void change(EventContext context, long provinceId, long countryId) {
            ProvinceMutView province = context.world.obtainEntityView(provinceId).getMutView(Province.class);
            int free = -1;
            for (int k = 0; k < province.coreIdsLength(); k++) {
                if (province.coreIds(k) == countryId) {
                    if (!this.added) {
                        province.coreIds(k, 0L);
                    }
                    return;
                }
                if (free < 0 && province.coreIds(k) == 0) {
                    free = k;
                }
            }
            if (this.added) {
                province.coreIds(free, countryId);
            }
        }
    }

    public record Release(SubjectStatus status) implements Effect {
        @Override
        public void apply(EventContext context) {
            long subjectId = this.status.subject().resolve(context);
            if (context.registry.exists(subjectId) || !context.world.obtainEntityView(subjectId).has(CountryMarket.class)) {
                this.status.apply(context);
                return;
            }
            boolean born = false;
            for (int c = 0; c < context.registry.countryCount(); c++) {
                long ownerId = context.registry.countryId(c);
                if (ownerId != context.country && DiplomacyUtils.administrator(context.world, context.ecsConstants, ownerId) != context.country) {
                    continue;
                }
                for (int k = 0; k < context.registry.ownedCount(c); k++) {
                    long provinceId = context.registry.ownedProvince(c, k);
                    if (WarUtils.hasCore(context.world.obtainEntityView(provinceId).getView(Province.class), subjectId)) {
                        TerritoryUtils.transfer(context.world, provinceId, subjectId);
                        born = true;
                    }
                }
            }
            if (!born) {
                this.status.apply(context);
            } else if (!this.status.independence()) {
                DiplomacyUtils.makeProtectorate(context.world, context.ecsConstants, context.country, subjectId);
            }
        }
    }

    public record SubjectStatus(Target subject, boolean independence, int pendingIndex) implements Effect {
        @Override
        public void apply(EventContext context) {
            long subjectId = this.subject.resolve(context);
            if (subjectId == 0 || !context.registry.exists(subjectId)) {
                context.registry.countPendingEffect(this.pendingIndex);
                return;
            }
            if (DiplomacyUtils.overlord(context.world, context.ecsConstants, subjectId) != context.country) {
                return;
            }
            if (this.independence) {
                DiplomacyUtils.free(context.world, context.ecsConstants, subjectId);
            } else if (!context.world.obtainEntityView(subjectId).has(context.ecsConstants.isPuppetOf(), context.country)) {
                DiplomacyUtils.makeProtectorate(context.world, context.ecsConstants, context.country, subjectId);
            }
        }
    }

    public record WarExhaustion(float value) implements Effect {
        @Override
        public void apply(EventContext context) {
            CountryExhaustionMutView exhaustion = context.world.obtainEntityView(context.country).getMutView(CountryExhaustion.class);
            exhaustion.value(Math.clamp(exhaustion.value() + this.value, 0f, MAX_WAR_EXHAUSTION));
        }
    }

    public record Militancy(float value) implements Effect {
        @Override
        public void apply(EventContext context) {
            context.populations.addMilitancy(context.country, this.value);
            CountryPoliticsMutView politics = context.world.obtainEntityView(context.country).getMutView(CountryPolitics.class);
            politics.militancy(Math.clamp(politics.militancy() + this.value, 0f, MAX_MILITANCY));
        }
    }

    public record NationalUnity(float value) implements Effect {
        @Override
        public void apply(EventContext context) {
            CountryPoliticsMutView politics = context.world.obtainEntityView(context.country).getMutView(CountryPolitics.class);
            politics.nationalUnity(Math.clamp(politics.nationalUnity() + this.value, 0f, MAX_NATIONAL_UNITY));
        }
    }

    public record Popularity(float points, float[] shares) implements Effect {
        public Popularity(float points) {
            this(points, new float[IDEOLOGY_COUNT]);
        }

        @Override
        public void apply(EventContext context) {
            long ideologyId = context.ideology != 0 ? context.ideology : Conditions.country(context, context.country).ideologyId();
            int index = Conditions.ideologyIndex(context, ideologyId);
            context.populations.shiftIdeology(context.country, index, this.points / 100f);
            CountryPoliticsMutView politics = context.world.obtainEntityView(context.country).getMutView(CountryPolitics.class);
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                this.shares[k] = politics.popularity(k);
            }
            EventPopulations.shift(this.shares, index, this.points / 100f);
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                politics.popularity(k, this.shares[k]);
            }
        }
    }

    public record Neutrality(float value) implements Effect {
        @Override
        public void apply(EventContext context) {
            CountryDiplomacyMutView diplomacy = context.world.obtainEntityView(context.country).getMutView(CountryDiplomacy.class);
            diplomacy.neutrality(Math.clamp(diplomacy.neutrality() + this.value, 0f, MAX_NEUTRALITY));
        }
    }

    public record SetLaw(long lawId) implements Effect {
        @Override
        public void apply(EventContext context) {
            if (PoliticsUtils.enactable(context.world, context.ecsConstants, context.country, this.lawId, context.lawIds)) {
                PoliticsUtils.enact(context.world, context.ecsConstants, context.country, this.lawId, context.lawIds);
            }
        }
    }

    public record Elections(boolean start) implements Effect {
        @Override
        public void apply(EventContext context) {
            EntityView country = context.world.obtainEntityView(context.country);
            long governmentId = country.<CountryView>getView(Country.class).governmentId();
            boolean electoral = context.world.obtainEntityView(governmentId).has(ElectoralMechanism.class);
            CountryPoliticsMutView politics = context.world.obtainEntityView(context.country).getMutView(CountryPolitics.class);
            if (!this.start) {
                politics.nextElectionDay(0);
            } else if (electoral) {
                politics.nextElectionDay(context.today + 1);
            }
        }
    }

    public record SetLeader(long ministerId, long typeId, boolean headOfState) implements Effect {
        @Override
        public void apply(EventContext context) {
            long leaderId = this.ministerId;
            if (leaderId == 0) {
                CountryView country = Conditions.country(context, context.country);
                long excludedId = this.headOfState ? country.headOfGovernmentId() : country.headOfStateId();
                leaderId = context.ministerSearch.availableMinisterOfType(context.country, this.typeId, context.today, excludedId);
            } else {
                MinisterView minister = context.world.obtainEntityView(leaderId).getView(Minister.class);
                if (minister.countryId() != context.country || minister.startDate() > context.today || minister.deathDate() <= context.today) {
                    leaderId = 0;
                }
            }
            if (leaderId == 0) {
                return;
            }
            CountryMutView country = context.world.obtainEntityView(context.country).getMutView(Country.class);
            if (this.headOfState) {
                country.headOfStateId(leaderId);
            } else {
                country.headOfGovernmentId(leaderId);
            }
        }
    }

    public record KillLeader(long ministerId) implements Effect {
        @Override
        public void apply(EventContext context) {
            MinisterMutView minister = context.world.obtainEntityView(this.ministerId).getMutView(Minister.class);
            if (minister.deathDate() > context.today) {
                minister.deathDate(context.today);
            }
        }
    }

    static boolean provinceLimit(EventContext context, long provinceId, Condition limit) {
        long province = context.province;
        context.province = provinceId;
        int passed = limit.test(context);
        context.province = province;
        return passed == Condition.TRUE;
    }

    static boolean countryLimit(EventContext context, long countryId, Condition limit) {
        long country = context.country;
        long province = context.province;
        context.country = countryId;
        context.province = 0;
        int passed = limit.test(context);
        context.country = country;
        context.province = province;
        return passed == Condition.TRUE;
    }

    static void applyInProvince(EventContext context, long provinceId, Effect body) {
        long province = context.province;
        context.province = provinceId;
        body.apply(context);
        context.province = province;
    }

    static void applyInCountry(EventContext context, long countryId, Effect body) {
        long country = context.country;
        long province = context.province;
        context.country = countryId;
        context.province = 0;
        body.apply(context);
        context.country = country;
        context.province = province;
    }

    static int adjacencyCount(EventContext context, long provinceId) {
        EntityView province = context.world.obtainEntityView(provinceId);
        if (!province.has(Adjacencies.class)) {
            return 0;
        }
        int count = 0;
        for (int a = 0; ; a++) {
            long neighborId = adjacentProvince(context, provinceId, a);
            if (neighborId < 0) {
                return count;
            }
            if (neighborId != 0) {
                count++;
            }
        }
    }

    static long adjacency(EventContext context, long provinceId, int index) {
        int seen = 0;
        for (int a = 0; ; a++) {
            long neighborId = adjacentProvince(context, provinceId, a);
            if (neighborId < 0) {
                return 0;
            }
            if (neighborId != 0 && seen++ == index) {
                return neighborId;
            }
        }
    }

    private static long adjacentProvince(EventContext context, long provinceId, int slot) {
        AdjacenciesView adjacencies = context.world.obtainEntityView(provinceId).getView(Adjacencies.class);
        if (slot >= adjacencies.provinceIdsLength() || adjacencies.provinceIds(slot) == 0) {
            return -1;
        }
        long neighborId = adjacencies.provinceIds(slot);
        return context.world.obtainEntityView(neighborId).has(Province.class) ? neighborId : 0;
    }
}
