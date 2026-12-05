package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesMutView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class CivilWarEndSystem {
    private static final int CONTACT_SIZE = 3;
    private static final int WAR_SIZE = 3;
    private final EcsConstants ecsConstants;
    private final LongList contacts = new LongList();
    private final LongList wars = new LongList();

    public CivilWarEndSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CivilWarEndSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(Routes.class)
            .write(PeaceTreaty.class)
            .run(this::end);
    }

    private void end(Iter iter) {
        World world = iter.stage();
        boolean active = PoliticsUtils.today(world, this.ecsConstants) % MILITARY_AI_DAYS == 0;
        this.contacts.clear();
        this.wars.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            Field<Province> provinceField = iter.field(Province.class, 0);
            Field<Routes> routesField = iter.field(Routes.class, 1);
            for (int i = 0; i < iter.count(); i++) {
                ProvinceView province = provinceField.getMutView(i);
                long controllerId = province.controllerId();
                if (controllerId == 0) {
                    continue;
                }
                int landmass = routesField.<RoutesMutView>getMutView(i).landmass();
                long population = (long) province.childrenAmount() + province.adultsAmount() + province.seniorsAmount();
                for (int w = 0; ; w++) {
                    long warId = WarUtils.war(world, this.ecsConstants, controllerId, w);
                    if (warId == 0) {
                        break;
                    }
                    EntityView war = world.obtainEntityView(warId);
                    if (war.has(PeaceTreaty.class) || !WarUtils.civilWar(war.<WarView>getView(War.class))) {
                        continue;
                    }
                    int side = WarUtils.side(world, this.ecsConstants, controllerId, warId);
                    this.mark(warId, landmass, side);
                    this.count(warId, side, population);
                }
            }
        }
        for (int e = 0; e < this.wars.size(); e += WAR_SIZE) {
            long warId = this.wars.get(e);
            if (this.contact(warId)) {
                continue;
            }
            WarView war = world.obtainEntityView(warId).getView(War.class);
            long winnerId = this.wars.get(e + 1) >= this.wars.get(e + 2) ? war.attackerId() : war.defenderId();
            WarUtils.sign(world, warId, war.goalType(), winnerId);
        }
    }

    private void mark(long warId, int landmass, int side) {
        for (int e = 0; e < this.contacts.size(); e += CONTACT_SIZE) {
            if (this.contacts.get(e) == warId && this.contacts.get(e + 1) == landmass) {
                this.contacts.set(e + 2, this.contacts.get(e + 2) | side);
                return;
            }
        }
        this.contacts.add(warId);
        this.contacts.add(landmass);
        this.contacts.add(side);
    }

    private void count(long warId, int side, long population) {
        int slot = side == WarUtils.ATTACKER ? 1 : 2;
        for (int e = 0; e < this.wars.size(); e += WAR_SIZE) {
            if (this.wars.get(e) == warId) {
                this.wars.set(e + slot, this.wars.get(e + slot) + population);
                return;
            }
        }
        this.wars.add(warId);
        this.wars.add(side == WarUtils.ATTACKER ? population : 0L);
        this.wars.add(side == WarUtils.ATTACKER ? 0L : population);
    }

    private boolean contact(long warId) {
        int both = WarUtils.ATTACKER | WarUtils.DEFENDER;
        for (int e = 0; e < this.contacts.size(); e += CONTACT_SIZE) {
            if (this.contacts.get(e) == warId && this.contacts.get(e + 2) == both) {
                return true;
            }
        }
        return false;
    }
}
