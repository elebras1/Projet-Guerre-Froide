package com.populaire.projetguerrefroide.protocol.command;

public record AnswerPeaceCommand(long offerId, boolean accept) implements GameCommand {
}
