package com.populaire.projetguerrefroide.system.event;

public final class EventRandom {
    private static final long GOLDEN = 0x9E3779B97F4A7C15L;

    private EventRandom() {
    }

    public static long mix(long value) {
        long z = value;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    public static long key(long first, long second) {
        return mix(first * GOLDEN + second);
    }

    public static long key(String text) {
        return mix(text.hashCode());
    }

    public static double unit(long seed, int day, long key, int draw) {
        long hash = mix(mix(seed ^ key) + day * GOLDEN + draw);
        return (hash >>> 11) * 0x1.0p-53;
    }
}
