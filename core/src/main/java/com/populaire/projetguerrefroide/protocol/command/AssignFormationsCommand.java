package com.populaire.projetguerrefroide.protocol.command;

public record AssignFormationsCommand(long[] formationIds, long provinceId, boolean advance) implements GameCommand {
}
