package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterEvent;
import com.github.maximtereshchenko.aster.api.SessionStarted;

import java.util.*;
import java.util.function.Consumer;

final class Session {

    private final UUID id;
    private final UUID firstPlayerId;
    private final UUID secondPlayerId;
    private final Map<UUID, Consumer<AsterEvent>> consumers;
    private final Set<UUID> ready;

    Session(UUID id, UUID firstPlayerId, UUID secondPlayerId) {
        this.id = id;
        this.firstPlayerId = firstPlayerId;
        this.secondPlayerId = secondPlayerId;
        this.consumers = new HashMap<>();
        this.ready = new HashSet<>();
    }

    void submitReadiness(UUID playerId) {
        ready.add(playerId);
        if (ready.containsAll(Set.of(firstPlayerId, secondPlayerId))) {
            consumers.values()
                .forEach(consumer -> consumer.accept(new SessionStarted(id)));
        }
    }

    void subscribe(UUID playerId, Consumer<AsterEvent> consumer) {
        consumers.put(playerId, consumer);
    }
}
