package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.PoliticalMap;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.github.tommyettinger.ds.LongIntMap;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontView;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

public final class PoliticalMapHandler extends RequestHandler<PoliticalMap> {
    private final FlecsSystem provincesSystem;
    private final FlecsSystem countriesSystem;
    private final FlecsSystem frontsSystem;
    private final LongIntMap frontNumbers = new LongIntMap();
    private PoliticalMap response;

    public PoliticalMapHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.provincesSystem = this.ecsWorld.system("PoliticalMapProvincesRequest")
            .kind(0)
            .with(Province.class)
            .iter(this::collectProvinces);
        this.countriesSystem = this.ecsWorld.system("PoliticalMapCountriesRequest")
            .kind(0)
            .with(Country.class)
            .iter(this::collectCountries);
        this.frontsSystem = this.ecsWorld.system("PoliticalMapFrontsRequest")
            .kind(0)
            .with(Province.class)
            .with(this.ecsConstants.onFront(), Flecs.Wildcard)
            .iter(this::collectFronts);
    }

    @Override
    protected boolean fill(RequestParams params, PoliticalMap response) {
        response.clear(this.catalog.provinces().size(), this.catalog.countries().size());
        this.response = response;
        this.provincesSystem.run();
        this.countriesSystem.run();
        this.frontNumbers.clear();
        this.frontsSystem.run();
        this.response = null;
        return true;
    }

    private void collectProvinces(Iter iter) {
        Field<Province> provinceField = iter.field(Province.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            int provinceIndex = this.catalog.provinces().indexOf(iter.entity(i));
            if (provinceIndex < 0) {
                continue;
            }
            ProvinceView province = provinceField.getMutView(i);
            this.response.setProvince(provinceIndex, this.countryIndex(province.ownerId()), this.controllerIndex(province.controllerId()));
        }
    }

    private void collectFronts(Iter iter) {
        Field<Province> provinceField = iter.field(Province.class, 0);
        long onFront = this.ecsConstants.onFront();
        long playerId = this.state.playerCountryId();
        for (int i = 0; i < iter.count(); i++) {
            long provinceId = iter.entity(i);
            int provinceIndex = this.catalog.provinces().indexOf(provinceId);
            if (provinceIndex < 0) {
                continue;
            }
            ProvinceView province = provinceField.getMutView(i);
            long controllerId = province.controllerId();
            for (int k = 0; ; k++) {
                long frontId = this.ecsWorld.obtainEntityView(provinceId).target(onFront, k);
                if (frontId == 0) {
                    break;
                }
                long warId = this.ecsWorld.obtainEntityView(frontId).<FrontView>getView(Front.class).warId();
                int side = WarUtils.side(this.ecsWorld, this.ecsConstants, controllerId, warId);
                int playerSide = playerId == 0 ? WarUtils.NO_SIDE : WarUtils.side(this.ecsWorld, this.ecsConstants, playerId, warId);
                int tone = playerSide == WarUtils.NO_SIDE ? PoliticalMap.FRONT_NEUTRAL : playerSide == side ? PoliticalMap.FRONT_PLAYER : PoliticalMap.FRONT_ENEMY;
                int number = this.frontNumbers.getOrDefault(frontId, -1);
                if (number < 0) {
                    number = this.frontNumbers.size();
                    this.frontNumbers.put(frontId, number);
                }
                this.response.addFront(provinceIndex, PoliticalMap.frontSlot(number, tone, side == WarUtils.DEFENDER ? 1 : 0));
            }
        }
    }

    private int controllerIndex(long controllerId) {
        return controllerId == this.ecsConstants.rebels() ? PoliticalMap.REBELS : this.countryIndex(controllerId);
    }

    private void collectCountries(Iter iter) {
        Field<Country> countryField = iter.field(Country.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            long countryId = iter.entity(i);
            int countryIndex = this.countryIndex(countryId);
            if (countryIndex < 0) {
                continue;
            }
            CountryView country = countryField.getMutView(i);
            long capitalId = country.capitalId();
            int capitalIndex = capitalId == 0 ? -1 : this.catalog.provinces().indexOf(capitalId);
            this.response.setCountry(countryIndex, this.colonizerIndex(countryId), capitalIndex);
        }
    }
}
