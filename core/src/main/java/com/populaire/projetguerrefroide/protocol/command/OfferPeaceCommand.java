package com.populaire.projetguerrefroide.protocol.command;

public record OfferPeaceCommand(long warId, WarGoal term) implements GameCommand {
}
