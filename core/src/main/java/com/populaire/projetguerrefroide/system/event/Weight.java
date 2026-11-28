package com.populaire.projetguerrefroide.system.event;

public record Weight(double factor, double[] factors, Condition[] conditions) {
    public static final Weight ONE = new Weight(1d, new double[0], new Condition[0]);

    public double value(EventContext context) {
        double value = this.factor;
        for (int m = 0; m < this.conditions.length; m++) {
            if (this.conditions[m].test(context) == Condition.TRUE) {
                value *= this.factors[m];
            }
        }
        return value;
    }
}
