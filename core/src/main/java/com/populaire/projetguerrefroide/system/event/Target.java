package com.populaire.projetguerrefroide.system.event;

public record Target(int kind, long entityId) {
    public static final int ENTITY = 0;
    public static final int THIS = 1;
    public static final int FROM = 2;
    public static final Target ROOT = new Target(THIS, 0);
    public static final Target SENDER = new Target(FROM, 0);

    public long resolve(EventContext context) {
        return switch (this.kind) {
            case THIS -> context.root;
            case FROM -> context.from;
            default -> this.entityId;
        };
    }
}
