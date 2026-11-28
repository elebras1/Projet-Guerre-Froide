package com.populaire.projetguerrefroide.system.event;

public interface Condition {
    int FALSE = 0;
    int TRUE = 1;
    int UNKNOWN = 2;

    int test(EventContext context);

    static int of(boolean value) {
        return value ? TRUE : FALSE;
    }

    static int not(int value) {
        return value == TRUE ? FALSE : value == FALSE ? TRUE : UNKNOWN;
    }
}
