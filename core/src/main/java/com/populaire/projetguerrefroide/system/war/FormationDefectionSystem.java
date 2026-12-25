package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.DEFECTION_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_NATIONAL_UNITY;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_WAR_SUPPORT;

public class FormationDefectionSystem {
    private final EcsConstants ecsConstants;
    private final LongList queue = new LongList();
    private int[] stamps = new int[0];
    private int stamp;
    private long enemyId;
    private long enemyProvinceId;

    public FormationDefectionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FormationDefectionSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .without(FormationBattle.class)
            .without(ecsConstants.formationRouted())
            .write(FormationAssignment.class)
            .iter(this::defect);
    }

    private void defect(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        if (today % DEFECTION_DAYS != 0) {
            return;
        }
        long landForceTag = this.ecsConstants.landForceTag();
        long seed = WarUtils.seed(world, this.ecsConstants);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            FormationMutView formation = formationField.getMutView(i);
            if (formation.forceTypeTagId() != landForceTag || strengthField.<FormationStrengthMutView>getMutView(i).units() == 0) {
                continue;
            }
            long countryId = formation.countryId();
            if (!WarUtils.atWar(world, this.ecsConstants, countryId)) {
                continue;
            }
            float chance = this.chance(world, countryId);
            if (chance <= 0f) {
                continue;
            }
            long provinceId = formation.provinceId();
            int provinceIndex = world.obtainEntityView(provinceId).<RoutesView>getView(Routes.class).index();
            if (WarUtils.draw(seed, -provinceIndex - 1L, today) > chance || !this.encircled(world, countryId, provinceId)) {
                continue;
            }
            long warId = WarUtils.warBetween(world, this.ecsConstants, countryId, this.enemyId);
            formation.countryId(WarUtils.enemyLeader(world, this.ecsConstants, warId, countryId));
            formation.provinceId(this.enemyProvinceId);
            formation.baseId(0L);
            EntityView entity = world.obtainEntityView(iter.entity(i));
            if (entity.has(FormationAssignment.class)) {
                world.obtainEntity(iter.entity(i)).remove(FormationAssignment.class);
            }
        }
    }

    private float chance(World world, long countryId) {
        EntityView country = world.obtainEntityView(countryId);
        float support = country.<CountryWarSupportView>getView(CountryWarSupport.class).value();
        float unity = country.<CountryPoliticsView>getView(CountryPolitics.class).nationalUnity();
        return Math.max(0f, -support / MAX_WAR_SUPPORT) * Math.max(0f, 1f - unity / MAX_NATIONAL_UNITY);
    }

    private boolean encircled(World world, long countryId, long fromId) {
        int provinceCount = world.count(Routes.class);
        if (this.stamps.length != provinceCount) {
            this.stamps = new int[provinceCount];
        }
        this.stamp++;
        this.enemyId = 0L;
        this.enemyProvinceId = 0L;
        long capitalId = world.obtainEntityView(countryId).<CountryView>getView(Country.class).capitalId();
        if (!this.safe(world, countryId, fromId)) {
            return false;
        }
        this.queue.clear();
        this.queue.add(fromId);
        this.stamps[world.obtainEntityView(fromId).<RoutesView>getView(Routes.class).index()] = this.stamp;
        for (int head = 0; head < this.queue.size(); head++) {
            long provinceId = this.queue.get(head);
            RoutesView routes = world.obtainEntityView(provinceId).getView(Routes.class);
            if (provinceId == capitalId || routes.coastal()) {
                return false;
            }
            for (int k = 0; k < routes.count(); k++) {
                int next = routes.provinceIndexes(k);
                long nextId = routes.provinceIds(k);
                if (routes.throughIds(k) != 0 || this.stamps[next] == this.stamp) {
                    continue;
                }
                this.stamps[next] = this.stamp;
                if (this.safe(world, countryId, nextId)) {
                    this.queue.add(nextId);
                    continue;
                }
                long controllerId = world.obtainEntityView(nextId).<ProvinceView>getView(Province.class).controllerId();
                if (this.enemyId == 0L && controllerId != this.ecsConstants.rebels() && WarUtils.atWar(world, this.ecsConstants, countryId, controllerId)) {
                    this.enemyId = controllerId;
                    this.enemyProvinceId = nextId;
                }
            }
        }
        return this.enemyId != 0L;
    }

    private boolean safe(World world, long countryId, long provinceId) {
        ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
        return (WarUtils.access(world, this.ecsConstants, countryId, province.controllerId(), province.ownerId()) & WarUtils.SAFE) != 0;
    }
}
