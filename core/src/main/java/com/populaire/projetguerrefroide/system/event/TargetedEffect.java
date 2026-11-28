package com.populaire.projetguerrefroide.system.event;

public interface TargetedEffect extends Effect {
    long select(EventContext context);

    void applyTo(EventContext context, long target);

    @Override
    default void apply(EventContext context) {
        long target = this.select(context);
        if (target != 0) {
            this.applyTo(context, target);
        }
    }
}
