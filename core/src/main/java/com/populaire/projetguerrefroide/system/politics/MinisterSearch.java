package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.Minister;
import com.populaire.projetguerrefroide.component.MinisterView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import io.github.elebras1.flecs.callback.IterCallback;

public final class MinisterSearch {
    private final Query ministerQuery;
    private final IterCallback scan = this::scan;
    private long countryId;
    private long ideologyId;
    private long typeId;
    private int today;
    private long excludedId;
    private long bestId;
    private float bestLoyalty;
    private int bestStart;

    public MinisterSearch(World ecsWorld) {
        this.ministerQuery = ecsWorld.query().with(Minister.class).build();
    }

    public long availableMinister(long countryId, long ideologyId, int today, long excludedId) {
        return this.search(countryId, ideologyId, 0, today, excludedId);
    }

    public long availableMinisterOfType(long countryId, long typeId, int today, long excludedId) {
        return this.search(countryId, 0, typeId, today, excludedId);
    }

    private long search(long countryId, long ideologyId, long typeId, int today, long excludedId) {
        this.countryId = countryId;
        this.excludedId = excludedId;
        this.ideologyId = ideologyId;
        this.typeId = typeId;
        this.today = today;
        this.bestId = 0;
        this.bestLoyalty = -1f;
        this.bestStart = Integer.MAX_VALUE;
        this.ministerQuery.iter(this.scan);
        return this.bestId;
    }

    private void scan(Iter iter) {
        Field<Minister> ministerField = iter.field(Minister.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            MinisterView minister = ministerField.getMutView(i);
            if (minister.countryId() != this.countryId || (this.ideologyId != 0 && minister.ideologyId() != this.ideologyId)
                || (this.typeId != 0 && minister.typeId() != this.typeId)
                || minister.startDate() > this.today || minister.deathDate() <= this.today || iter.entity(i) == this.excludedId) {
                continue;
            }
            if (minister.loyalty() > this.bestLoyalty || (minister.loyalty() == this.bestLoyalty && minister.startDate() < this.bestStart)) {
                this.bestId = iter.entity(i);
                this.bestLoyalty = minister.loyalty();
                this.bestStart = minister.startDate();
            }
        }
    }
}
