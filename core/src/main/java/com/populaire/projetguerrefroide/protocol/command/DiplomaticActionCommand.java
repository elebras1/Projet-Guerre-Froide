package com.populaire.projetguerrefroide.protocol.command;

public record DiplomaticActionCommand(DiplomaticAction action, long targetId) implements GameCommand {
}
