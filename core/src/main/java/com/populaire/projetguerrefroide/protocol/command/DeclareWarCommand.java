package com.populaire.projetguerrefroide.protocol.command;

public record DeclareWarCommand(long targetId, WarGoal goal, long subjectId) implements GameCommand {
}
