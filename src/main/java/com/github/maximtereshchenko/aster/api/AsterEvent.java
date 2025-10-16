package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public sealed interface AsterEvent permits CommandRejected, SessionStarted, TileMarked,
                                               TurnStarted {

    UUID sessionId();

    UUID playerId();
}
