package com.github.maximtereshchenko.aster.core.domain;

import java.util.Optional;
import java.util.UUID;

record SessionEnded(Optional<UUID> winnerId) implements Trigger {

    SessionEnded(UUID playerId) {
        this(Optional.of(playerId));
    }

    SessionEnded() {
        this(Optional.empty());
    }
}
