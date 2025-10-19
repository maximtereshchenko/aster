package com.github.maximtereshchenko.aster.queue.domain;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;

import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

public final class AsterQueueFacade implements AsterQueueModule {

    private final AsterCoreModule asterCoreModule;
    private final Queue<Player> players;

    public AsterQueueFacade(AsterCoreModule asterCoreModule) {
        this.asterCoreModule = asterCoreModule;
        this.players = new ConcurrentLinkedQueue<>();
    }

    @Override
    public void createSessions() {
        while (players.size() > 1) {
            var first = players.remove();
            var second = players.remove();
            var sessionId = UUID.randomUUID();
            asterCoreModule.createSession(sessionId, first.id(), second.id());
            first.sessionIdConsumer().accept(sessionId);
            second.sessionIdConsumer().accept(sessionId);
        }
    }

    @Override
    public void queue(UUID playerId, Consumer<UUID> sessionIdConsumer) {
        players.add(new Player(playerId, sessionIdConsumer));
    }

    @Override
    public void dequeue(UUID playerId) {
        players.removeIf(player -> player.id().equals(playerId));
    }
}
