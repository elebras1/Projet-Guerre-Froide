package com.populaire.projetguerrefroide.system.event;

public final class CountryModifierUtils {
    private CountryModifierUtils() {
    }

    public static float share(int remainingDays, int fadeDays) {
        if (remainingDays <= 0) {
            return 0f;
        }
        return fadeDays > 0 ? Math.min(1f, (float) remainingDays / fadeDays) : 1f;
    }
}
