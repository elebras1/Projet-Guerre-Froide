package com.populaire.projetguerrefroide.protocol.command;

public record TakeDecisionCommand(long decisionId) implements GameCommand {
}
