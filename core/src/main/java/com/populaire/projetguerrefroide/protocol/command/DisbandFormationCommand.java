package com.populaire.projetguerrefroide.protocol.command;

public record DisbandFormationCommand(long formationId) implements GameCommand {
}
