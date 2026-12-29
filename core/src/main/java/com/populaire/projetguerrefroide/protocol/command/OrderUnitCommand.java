package com.populaire.projetguerrefroide.protocol.command;

public record OrderUnitCommand(long unitTypeId) implements GameCommand {
}
