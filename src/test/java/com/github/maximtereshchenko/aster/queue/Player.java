package com.github.maximtereshchenko.aster.queue;

import java.util.Optional;
import java.util.UUID;

final class Player {

    private final UUID id;
    private UUID sessionId;

    Player(UUID id) {
        this.id = id;
    }

    Optional<UUID> sessionId() {
        return Optional.ofNullable(sessionId);
    }
}
