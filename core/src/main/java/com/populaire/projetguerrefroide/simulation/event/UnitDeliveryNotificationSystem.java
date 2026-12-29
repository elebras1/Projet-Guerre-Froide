package com.populaire.projetguerrefroide.simulation.event;

import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.AirWingMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

public class UnitDeliveryNotificationSystem {

    private final EventRing events;
    private final long unitDeliveredTag;

    public UnitDeliveryNotificationSystem(World ecsWorld, EcsConstants ecsConstants, EventRing events) {
        this.events = events;
        this.unitDeliveredTag = ecsConstants.unitDelivered();
        ecsWorld.system("UnitDeliveryNotificationSystem")
            .kind(Flecs.OnUpdate)
            .with(UnitInstance.class)
            .with(AirWing.class).optional()
            .with(this.unitDeliveredTag)
            .iter(this::notify);
    }

    private void notify(Iter iter) {
        World world = iter.stage();
        boolean wing = iter.isSet(1);
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            long provinceId = wing ? iter.field(AirWing.class, 1).<AirWingMutView>getMutView(i).baseId()
                : world.obtainEntityView(unit.formationId()).<FormationView>getView(Formation.class).provinceId();
            this.events.publish(EventKind.UNIT_DELIVERED, unit.typeId(), provinceId, 0.0);
            world.obtainEntityView(iter.entity(i)).remove(this.unitDeliveredTag);
        }
    }
}
