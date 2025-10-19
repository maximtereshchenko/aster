package com.github.maximtereshchenko.aster;

import java.util.UUID;

public final class Identifiers {

    private int counter = 1;

    public UUID next() {
        return UUID.fromString("00000000-0000-0000-0000-%012d".formatted(counter++));
    }
}
