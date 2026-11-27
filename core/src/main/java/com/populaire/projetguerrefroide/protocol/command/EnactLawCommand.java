package com.populaire.projetguerrefroide.protocol.command;

public record EnactLawCommand(long lawId) implements GameCommand {
}
