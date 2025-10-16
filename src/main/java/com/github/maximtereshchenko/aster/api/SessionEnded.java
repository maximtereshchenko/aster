package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public record SessionEnded(UUID sessionId, UUID playerId, UUID winnerId) implements AsterEvent {}
