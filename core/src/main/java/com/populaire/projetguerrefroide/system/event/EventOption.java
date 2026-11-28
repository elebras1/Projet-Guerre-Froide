package com.populaire.projetguerrefroide.system.event;

public record EventOption(String name, boolean historical, Effect effects, Weight aiChance, int pendingEffects) {
}
