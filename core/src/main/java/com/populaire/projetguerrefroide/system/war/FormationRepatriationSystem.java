package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationRepatriationSystem {
    private final EcsConstants ecsConstants;
    private final LongList queue = new LongList();
    private int[] stamps = new int[0];
    private int stamp;

    public FormationRepatriationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FormationRepatriationSystem")
            .kind(phaseId)
            .with(Formation.class)
            .without(FormationBattle.class)
            .write(FormationAssignment.class)
            .iter(this::repatriate);
    }

    private void repatriate(Iter iter) {
        World world = iter.stage();
        long landForceTag = this.ecsConstants.landForceTag();
        Field<Formation> formationField = iter.field(Formation.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            FormationMutView formation = formationField.getMutView(i);
            if (formation.forceTypeTagId() != landForceTag) {
                continue;
            }
            long countryId = formation.countryId();
            ProvinceView province = world.obtainEntityView(formation.provinceId()).getView(Province.class);
            long controllerId = province.controllerId();
            if (controllerId == 0 || controllerId == countryId || WarUtils.atWar(world, this.ecsConstants, countryId, controllerId)) {
                continue;
            }
            if ((WarUtils.access(world, this.ecsConstants, countryId, controllerId, province.ownerId()) & WarUtils.ENTER) != 0) {
                continue;
            }
            long nearestId = this.nearest(world, countryId, formation.provinceId());
            formation.provinceId(nearestId != 0 ? nearestId : world.obtainEntityView(countryId).<CountryView>getView(Country.class).capitalId());
            world.obtainEntity(iter.entity(i)).remove(FormationAssignment.class);
        }
    }

    private long nearest(World world, long countryId, long fromId) {
        int provinceCount = world.count(Routes.class);
        if (this.stamps.length != provinceCount) {
            this.stamps = new int[provinceCount];
        }
        this.stamp++;
        this.queue.clear();
        this.queue.add(fromId);
        this.stamps[world.obtainEntityView(fromId).<RoutesView>getView(Routes.class).index()] = this.stamp;
        for (int head = 0; head < this.queue.size(); head++) {
            long provinceId = this.queue.get(head);
            ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
            if ((WarUtils.access(world, this.ecsConstants, countryId, province.controllerId(), province.ownerId()) & WarUtils.SAFE) != 0) {
                return provinceId;
            }
            RoutesView routes = world.obtainEntityView(provinceId).getView(Routes.class);
            for (int k = 0; k < routes.count(); k++) {
                int next = routes.provinceIndexes(k);
                if (this.stamps[next] != this.stamp) {
                    this.stamps[next] = this.stamp;
                    this.queue.add(routes.provinceIds(k));
                }
            }
        }
        return 0L;
    }
}
