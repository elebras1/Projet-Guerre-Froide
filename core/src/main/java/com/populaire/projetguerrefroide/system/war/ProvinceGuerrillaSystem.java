package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryMutView;
import com.populaire.projetguerrefroide.component.ProvinceMutView;
import com.populaire.projetguerrefroide.component.RegionGuerrilla;
import com.populaire.projetguerrefroide.component.RegionGuerrillaMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class ProvinceGuerrillaSystem {
    private static final int ENTRY_SIZE = 5;
    private final EcsConstants ecsConstants;
    private final LongList provinces = new LongList();
    private final LongList regions = new LongList();

    public ProvinceGuerrillaSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("ProvinceGuerrillaSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(ProvinceMilitary.class)
            .write(RegionGuerrilla.class)
            .run(this::rise);
    }

    private void rise(Iter iter) {
        World world = iter.stage();
        boolean active = PoliticsUtils.today(world, this.ecsConstants) % MILITARY_AI_DAYS == 0;
        long rebels = this.ecsConstants.rebels();
        this.provinces.clear();
        this.regions.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            Field<Province> provinceField = iter.field(Province.class, 0);
            Field<ProvinceMilitary> militaryField = iter.field(ProvinceMilitary.class, 1);
            for (int i = 0; i < iter.count(); i++) {
                ProvinceMutView province = provinceField.getMutView(i);
                long controllerId = province.controllerId();
                if (controllerId == 0 || controllerId == rebels) {
                    continue;
                }
                long regionId = province.regionId();
                long guerrillaId = militaryField.<ProvinceMilitaryMutView>getMutView(i).guerrillaId();
                boolean held = WarUtils.guerrillaHeld(guerrillaId, controllerId);
                RegionGuerrillaMutView region = world.obtainEntityView(regionId).getMutView(RegionGuerrilla.class);
                if (region.controllerId() == 0) {
                    region.controllerId(controllerId);
                } else if (region.controllerId() != controllerId) {
                    region.contested(true);
                }
                if (held && region.countryId() == 0) {
                    region.countryId(controllerId);
                }
                if (region.countryId() != 0 && !this.regions.contains(regionId)) {
                    this.regions.add(regionId);
                }
                this.provinces.add(iter.entity(i));
                this.provinces.add(regionId);
                this.provinces.add(controllerId);
                this.provinces.add((long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount());
                this.provinces.add(held ? 1L : 0L);
            }
        }
        if (!active) {
            return;
        }
        for (int r = 0; r < this.regions.size(); r++) {
            this.take(world, this.regions.get(r));
        }
    }

    private void take(World world, long regionId) {
        RegionGuerrillaMutView region = world.obtainEntityView(regionId).getMutView(RegionGuerrilla.class);
        long countryId = region.countryId();
        int ideology = this.ecsConstants.ideologyIndex(world.obtainEntityView(countryId).<CountryView>getView(Country.class).ideologyId());
        region = world.obtainEntityView(regionId).getMutView(RegionGuerrilla.class);
        float support = ideology < 0 || region.population() == 0 ? 0f : region.supporters(ideology) / region.population();
        float guerrillaStrength = region.guerrillaStrength();
        float occupierStrength = region.occupierStrength();
        int own = 0;
        int enemy = 0;
        long occupierId = 0L;
        long occupierPopulation = -1L;
        long heldId = 0L;
        for (int p = 0; p < this.provinces.size(); p += ENTRY_SIZE) {
            if (this.provinces.get(p + 1) != regionId) {
                continue;
            }
            long controllerId = this.provinces.get(p + 2);
            if (controllerId == countryId && this.provinces.get(p + 4) != 0L) {
                own++;
                if (heldId == 0) {
                    heldId = this.provinces.get(p);
                }
            } else if (WarUtils.atWar(world, this.ecsConstants, countryId, controllerId)) {
                enemy++;
                if (this.provinces.get(p + 3) > occupierPopulation) {
                    occupierPopulation = this.provinces.get(p + 3);
                    occupierId = controllerId;
                }
            }
        }
        region = world.obtainEntityView(regionId).getMutView(RegionGuerrilla.class);
        region.occupierId(occupierId);
        if (region.provinceId() == 0) {
            region.provinceId(heldId);
        }
        if (guerrillaStrength <= 0f) {
            return;
        }
        int target = (int) Math.ceil(support * (own + enemy) * guerrillaStrength / (guerrillaStrength + occupierStrength));
        while (own < target) {
            int least = -1;
            for (int p = 0; p < this.provinces.size(); p += ENTRY_SIZE) {
                if (this.provinces.get(p + 1) == regionId && this.provinces.get(p + 2) != countryId
                    && WarUtils.atWar(world, this.ecsConstants, countryId, this.provinces.get(p + 2))
                    && (least < 0 || this.provinces.get(p + 3) < this.provinces.get(least + 3))) {
                    least = p;
                }
            }
            if (least < 0) {
                return;
            }
            WarUtils.rise(world, this.ecsConstants, this.provinces.get(least), countryId);
            this.provinces.set(least + 2, countryId);
            this.provinces.set(least + 4, 1L);
            own++;
        }
    }
}
