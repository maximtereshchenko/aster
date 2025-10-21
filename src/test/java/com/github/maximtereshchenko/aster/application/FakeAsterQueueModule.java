package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

final class FakeAsterQueueModule implements AsterQueueModule {

    private final Map<UUID, Consumer<UUID>> players = new ConcurrentHashMap<>();

    @Override
    public void createSessions() {
        //empty
    }

    @Override
    public void queue(UUID playerId, Consumer<UUID> sessionIdConsumer) {
        players.put(playerId, sessionIdConsumer);
    }

    @Override
    public void dequeue(UUID playerId) {
        players.remove(playerId);
    }

    Set<UUID> queue() {
        return players.keySet();
    }

    void clear() {
        players.clear();
    }

    void sendSessionId(UUID sessionId) {
        players.values().forEach(consumer -> consumer.accept(sessionId));
    }
}
