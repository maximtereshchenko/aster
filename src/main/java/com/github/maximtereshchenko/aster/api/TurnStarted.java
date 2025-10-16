package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public record TurnStarted(UUID sessionId, UUID playerId, UUID activePlayerId)
    implements AsterEvent {}
