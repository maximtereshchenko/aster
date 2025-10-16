package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterEvent;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

final class Subscribers {

    private final Map<UUID, Consumer<AsterEvent>> consumers = new ConcurrentHashMap<>();

    void add(UUID playerId, Consumer<AsterEvent> consumer) {
        consumers.put(playerId, consumer);
    }

    void consume(LinkedHashSet<AsterEvent> events) {
        events.forEach(event -> consumers.get(event.playerId()).accept(event));
    }
}
