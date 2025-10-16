package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public record TileMarked(UUID sessionId, UUID playerId, UUID actorId, int row, int column)
    implements AsterEvent {}
