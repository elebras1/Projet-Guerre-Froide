package com.populaire.projetguerrefroide.protocol.command;

public record OfferPeaceCommand(long warId, WarGoal goal, long subjectId) implements GameCommand {
}
