package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.RegionGuerrilla;
import com.populaire.projetguerrefroide.component.RegionGuerrillaMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class FormationGuerrillaSystem {
    private static final int ENTRY_SIZE = 5;
    private final EcsConstants ecsConstants;
    private final LongList formations = new LongList();

    public FormationGuerrillaSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FormationGuerrillaSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class).optional()
            .write(RegionGuerrilla.class)
            .run(this::spread);
    }

    private void spread(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        boolean active = today % MILITARY_AI_DAYS == 0;
        long landForceTag = this.ecsConstants.landForceTag();
        this.formations.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            boolean assigned = iter.isSet(2);
            Field<Formation> formationField = iter.field(Formation.class, 0);
            Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
            Field<FormationAssignment> assignmentField = assigned ? iter.field(FormationAssignment.class, 2) : null;
            for (int i = 0; i < iter.count(); i++) {
                FormationMutView formation = formationField.getMutView(i);
                FormationStrengthMutView strength = strengthField.getMutView(i);
                if (formation.forceTypeTagId() != landForceTag || strength.units() == 0) {
                    continue;
                }
                long countryId = formation.countryId();
                if (!WarUtils.atWar(world, this.ecsConstants, countryId)) {
                    continue;
                }
                long provinceId = formation.provinceId();
                long regionId = world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).regionId();
                boolean guerrilla = false;
                if (assigned) {
                    FormationAssignmentMutView assignment = assignmentField.getMutView(i);
                    guerrilla = assignment.order() == WarUtils.ORDER_GUERRILLA && assignment.targetId() == regionId && WarUtils.arrived(assignment, provinceId, today);
                }
                this.formations.add(countryId);
                this.formations.add(regionId);
                this.formations.add(provinceId);
                this.formations.add(Float.floatToRawIntBits(strength.strength()));
                this.formations.add(guerrilla ? 1L : 0L);
            }
        }
        if (!active) {
            return;
        }
        for (int f = 0; f < this.formations.size(); f += ENTRY_SIZE) {
            if (this.formations.get(f + 4) == 0L) {
                continue;
            }
            long countryId = this.formations.get(f);
            RegionGuerrillaMutView region = world.obtainEntityView(this.formations.get(f + 1)).getMutView(RegionGuerrilla.class);
            if (region.countryId() == 0) {
                region.countryId(countryId);
                region.provinceId(this.formations.get(f + 2));
            }
            if (region.countryId() == countryId) {
                region.guerrillaStrength(region.guerrillaStrength() + Float.intBitsToFloat((int) this.formations.get(f + 3)));
            }
        }
        for (int f = 0; f < this.formations.size(); f += ENTRY_SIZE) {
            if (this.formations.get(f + 4) != 0L) {
                continue;
            }
            RegionGuerrillaMutView region = world.obtainEntityView(this.formations.get(f + 1)).getMutView(RegionGuerrilla.class);
            long guerrillaId = region.countryId();
            if (guerrillaId != 0 && WarUtils.atWar(world, this.ecsConstants, this.formations.get(f), guerrillaId)) {
                region = world.obtainEntityView(this.formations.get(f + 1)).getMutView(RegionGuerrilla.class);
                region.occupierStrength(region.occupierStrength() + Float.intBitsToFloat((int) this.formations.get(f + 3)));
            }
        }
    }
}
