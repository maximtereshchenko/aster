package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public sealed interface AsterCommand permits SubmitReadinessCommand {

    UUID sessionId();

    UUID playerId();
}
