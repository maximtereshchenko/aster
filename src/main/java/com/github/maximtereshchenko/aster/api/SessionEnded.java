package com.github.maximtereshchenko.aster.api;

import java.util.Optional;
import java.util.UUID;

public record SessionEnded(UUID sessionId, UUID playerId, Optional<UUID> winnerId)
    implements AsterEvent {

    public SessionEnded(UUID sessionId, UUID playerId, UUID winnerId) {
        this(sessionId, playerId, Optional.of(winnerId));
    }

    public SessionEnded(UUID sessionId, UUID playerId) {
        this(sessionId, playerId, Optional.empty());
    }
}
