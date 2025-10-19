package com.github.maximtereshchenko.aster.queue;

import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;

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

    void queue(AsterQueueModule module) {
        module.queue(id, created -> sessionId = created);
    }

    void deque(AsterQueueModule module) {
        module.dequeue(id);
    }
}
