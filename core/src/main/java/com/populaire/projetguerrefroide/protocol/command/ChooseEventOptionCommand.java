package com.populaire.projetguerrefroide.protocol.command;

public record ChooseEventOptionCommand(long pendingEventId, int option) implements GameCommand {
}
