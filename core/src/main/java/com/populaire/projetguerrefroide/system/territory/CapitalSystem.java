package com.populaire.projetguerrefroide.system.territory;

import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.LongLongMap;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryDissolution;
import com.populaire.projetguerrefroide.component.CountryMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.ProvinceTransferView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class CapitalSystem {
    private final LongIntMap largestPopulations = new LongIntMap();
    private final LongLongMap largestProvinces = new LongLongMap();
    private final LongLongMap heirs = new LongLongMap();
    private final LongList countries = new LongList();

    public CapitalSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("CapitalSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(ProvinceTransfer.class).optional()
            .write(CountryDissolution.class)
            .run(this::choose);
    }

    private void choose(Iter iter) {
        World world = iter.stage();
        boolean active = world.count(ProvinceTransfer.class) > 0;
        this.largestPopulations.clear();
        this.largestProvinces.clear();
        this.heirs.clear();
        this.countries.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            boolean transferred = iter.isSet(1);
            Field<Province> provinceField = iter.field(Province.class, 0);
            Field<ProvinceTransfer> transferField = transferred ? iter.field(ProvinceTransfer.class, 1) : null;
            for (int i = 0; i < iter.count(); i++) {
                ProvinceView province = provinceField.getMutView(i);
                long ownerId = province.ownerId();
                int population = province.childrenAmount() + province.adultsAmount() + province.seniorsAmount();
                if (population > this.largestPopulations.getOrDefault(ownerId, -1)) {
                    this.largestPopulations.put(ownerId, population);
                    this.largestProvinces.put(ownerId, iter.entity(i));
                }
                if (transferred) {
                    ProvinceTransferView transfer = transferField.getMutView(i);
                    this.countries.add(ownerId);
                    this.countries.add(transfer.previousOwnerId());
                    this.heirs.put(transfer.previousOwnerId(), ownerId);
                }
            }
        }
        for (int c = 0; c < this.countries.size(); c++) {
            this.settle(world, this.countries.get(c));
        }
    }

    private void settle(World world, long countryId) {
        long largestProvinceId = this.largestProvinces.getOrDefault(countryId, 0L);
        EntityView country = world.obtainEntityView(countryId);
        if (largestProvinceId == 0) {
            country.set(new CountryDissolution(this.heirs.get(countryId)));
            return;
        }
        CountryMutView data = country.getMutView(Country.class);
        long capitalId = data.capitalId();
        if (capitalId == 0 || world.obtainEntityView(capitalId).<ProvinceView>getView(Province.class).ownerId() != countryId) {
            data.capitalId(largestProvinceId);
        }
    }
}
