package com.github.maximtereshchenko.aster.api.event;

import java.util.Optional;
import java.util.UUID;

public record SessionEndedEvent(Optional<UUID> winnerId) implements AsterEvent {

    public SessionEndedEvent(UUID winnerId) {
        this(Optional.of(winnerId));
    }

    public SessionEndedEvent() {
        this(Optional.empty());
    }
}
