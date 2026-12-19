package com.populaire.projetguerrefroide.protocol.command;

public record AssignFormationsCommand(long[] formationIds, long targetId, boolean advance) implements GameCommand {
}
