package com.populaire.projetguerrefroide.protocol.command;

public record AnswerAllyCallCommand(long callId, boolean accept) implements GameCommand {
}
