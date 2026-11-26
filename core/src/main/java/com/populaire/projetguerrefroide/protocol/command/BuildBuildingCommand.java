package com.populaire.projetguerrefroide.protocol.command;

public record BuildBuildingCommand(long regionId, long buildingTypeId) implements GameCommand {
}
