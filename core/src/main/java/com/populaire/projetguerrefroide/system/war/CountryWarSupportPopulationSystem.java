package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.LongSet;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.CountryWarSupport;
import com.populaire.projetguerrefroide.component.CountryWarSupportMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.RegionGuerrilla;
import com.populaire.projetguerrefroide.component.RegionGuerrillaView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_DAYS;

public class CountryWarSupportPopulationSystem {
    private static final int ENTRY_SIZE = 4;
    private final EcsConstants ecsConstants;
    private final LongList provinces = new LongList();
    private final LongSet frontRegions = new LongSet();

    public CountryWarSupportPopulationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CountryWarSupportPopulationSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(ProvinceMilitary.class)
            .run(this::spread);
    }

    private void spread(Iter iter) {
        World world = iter.stage();
        boolean active = PoliticsUtils.today(world, this.ecsConstants) % WAR_SUPPORT_DAYS == 0 && world.count(War.class) > 0;
        long onFront = this.ecsConstants.onFront();
        this.provinces.clear();
        this.frontRegions.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            Field<Province> provinceField = iter.field(Province.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                long provinceId = iter.entity(i);
                ProvinceView province = provinceField.getMutView(i);
                long regionId = province.regionId();
                if (world.obtainEntityView(provinceId).target(onFront, 0) != 0 || world.obtainEntityView(regionId).<RegionGuerrillaView>getView(RegionGuerrilla.class).countryId() != 0) {
                    this.frontRegions.add(regionId);
                }
                long ownerId = province.ownerId();
                if (!WarUtils.atWar(world, this.ecsConstants, ownerId)) {
                    continue;
                }
                long controllerId = province.controllerId();
                boolean occupied = controllerId != ownerId && WarUtils.atWar(world, this.ecsConstants, ownerId, controllerId);
                boolean capital = world.obtainEntityView(ownerId).<CountryView>getView(Country.class).capitalId() == provinceId;
                this.provinces.add(ownerId);
                this.provinces.add(capital ? 0L : regionId);
                this.provinces.add((long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount());
                this.provinces.add(occupied ? 1L : 0L);
            }
        }
        if (!active) {
            return;
        }
        for (int p = 0; p < this.provinces.size(); p += ENTRY_SIZE) {
            long regionId = this.provinces.get(p + 1);
            if (regionId != 0 && !this.frontRegions.contains(regionId)) {
                continue;
            }
            long population = this.provinces.get(p + 2);
            CountryWarSupportMutView support = world.obtainEntityView(this.provinces.get(p)).getMutView(CountryWarSupport.class);
            support.inPlayPopulation(support.inPlayPopulation() + population);
            if (this.provinces.get(p + 3) != 0L) {
                support.occupiedPopulation(support.occupiedPopulation() + population);
            }
        }
    }
}
