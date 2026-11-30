package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.CountryCasualties;
import com.populaire.projetguerrefroide.component.CountryCasualtiesMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Unit;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.UnitView;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.SOLDIER_DEATH_SHARE;

public class UnitLossSystem {
    private final EcsConstants ecsConstants;

    public UnitLossSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("UnitLossSystem")
            .kind(phaseId)
            .with(UnitInstance.class)
            .without(AirWing.class)
            .read(ecsConstants.formationRouted())
            .iter(this::lose);
    }

    private void lose(Iter iter) {
        World world = iter.stage();
        long routed = this.ecsConstants.formationRouted();
        if (world.count(routed) == 0) {
            return;
        }
        long formationId = 0;
        boolean lost = false;
        long countryId = 0;
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            if (unit.formationId() != formationId) {
                formationId = unit.formationId();
                EntityView formation = world.obtainEntityView(formationId);
                lost = formation.has(routed);
                countryId = lost ? formation.<FormationView>getView(Formation.class).countryId() : 0;
            }
            if (!lost) {
                continue;
            }
            UnitView type = world.obtainEntityView(unit.typeId()).getView(Unit.class);
            CountryCasualtiesMutView casualties = world.obtainEntityView(countryId).getMutView(CountryCasualties.class);
            for (int k = 0; k < type.crewPopTypeIndexesLength(); k++) {
                int popTypeIndex = type.crewPopTypeIndexes(k);
                if (popTypeIndex < 0) {
                    break;
                }
                casualties.deaths(popTypeIndex, casualties.deaths(popTypeIndex) + SOLDIER_DEATH_SHARE * unit.strength() * type.crewAmounts(k));
            }
            world.obtainEntityView(iter.entity(i)).destruct();
            world.obtainEntityView(this.ecsConstants.warLedger()).<WarLedgerMutView>getMutView(WarLedger.class).casualtyDay(PoliticsUtils.today(world, this.ecsConstants));
        }
    }
}
