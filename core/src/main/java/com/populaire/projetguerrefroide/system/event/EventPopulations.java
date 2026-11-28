package com.populaire.projetguerrefroide.system.event;

import com.populaire.projetguerrefroide.component.Population;
import com.populaire.projetguerrefroide.component.PopulationIdeology;
import com.populaire.projetguerrefroide.component.PopulationIdeologyMutView;
import com.populaire.projetguerrefroide.component.PopulationMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_MILITANCY;

final class EventPopulations {
    private static final int MILITANCY = 0;
    private static final int IDEOLOGY = 1;
    private final FlecsSystem system;
    private final float[] shares = new float[IDEOLOGY_COUNT];
    private long countryId;
    private int mode;
    private int ideologyIndex;
    private float value;

    EventPopulations(World world) {
        this.system = world.system()
            .kind(0)
            .with(Population.class)
            .with(PopulationIdeology.class)
            .iter(this::update);
    }

    void addMilitancy(long countryId, float value) {
        this.countryId = countryId;
        this.mode = MILITANCY;
        this.value = value;
        this.system.run();
    }

    void shiftIdeology(long countryId, int ideologyIndex, float value) {
        this.countryId = countryId;
        this.mode = IDEOLOGY;
        this.ideologyIndex = ideologyIndex;
        this.value = value;
        this.system.run();
    }

    private void update(Iter iter) {
        Field<Population> populationField = iter.field(Population.class, 0);
        Field<PopulationIdeology> ideologyField = iter.field(PopulationIdeology.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            PopulationMutView population = populationField.getMutView(i);
            if (population.countryId() != this.countryId) {
                continue;
            }
            if (this.mode == MILITANCY) {
                population.militancy(Math.clamp(population.militancy() + this.value, 0f, MAX_MILITANCY));
                continue;
            }
            PopulationIdeologyMutView ideology = ideologyField.getMutView(i);
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                this.shares[k] = ideology.shares(k);
            }
            shift(this.shares, this.ideologyIndex, this.value);
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                ideology.shares(k, this.shares[k]);
            }
        }
    }

    static void shift(float[] shares, int index, float delta) {
        float previous = shares[index];
        float target = Math.clamp(previous + delta, 0f, 1f);
        float rest = 1f - previous;
        float targetRest = 1f - target;
        for (int k = 0; k < shares.length; k++) {
            if (k != index) {
                shares[k] = rest > 0f ? shares[k] * targetRest / rest : targetRest / (shares.length - 1);
            }
        }
        shares[index] = target;
    }
}
