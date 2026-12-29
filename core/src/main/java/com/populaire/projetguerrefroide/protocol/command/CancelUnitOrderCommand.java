package com.populaire.projetguerrefroide.protocol.command;

public record CancelUnitOrderCommand(long orderId) implements GameCommand {
}
