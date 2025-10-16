package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterCommand;
import com.github.maximtereshchenko.aster.api.AsterEvent;
import com.github.maximtereshchenko.aster.api.MarkTileCommand;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;

import java.util.LinkedHashSet;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

final class Session {

    private final Subscribers subscribers;
    private final AtomicReference<SessionState> sessionState;

    Session(UUID sessionId, LinkedHashSet<UUID> playerIds) {
        this.subscribers = new Subscribers();
        this.sessionState = new AtomicReference<>(new Initializing(sessionId, playerIds));
    }

    void execute(AsterCommand asterCommand) {
        switch (transition(asterCommand)) {
            case Success(var next, var events) -> {
                sessionState.set(next);
                subscribers.consume(events);
            }
        }
    }

    void subscribe(UUID playerId, Consumer<AsterEvent> consumer) {
        subscribers.add(playerId, consumer);
    }

    private Transition transition(AsterCommand asterCommand) {
        var current = sessionState.get();
        return switch (asterCommand) {
            case SubmitReadinessCommand command -> current.transition(command);
            case MarkTileCommand command -> current.transition(command);
        };
    }
}
