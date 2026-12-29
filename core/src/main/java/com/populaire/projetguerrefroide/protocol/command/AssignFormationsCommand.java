package com.populaire.projetguerrefroide.protocol.command;

public record AssignFormationsCommand(long[] formationIds, long targetId, ArmyOrder order) implements GameCommand {
}
