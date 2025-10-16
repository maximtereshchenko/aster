package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public sealed interface AsterEvent permits SessionStarted {

    UUID sessionId();

    UUID playerId();
}
