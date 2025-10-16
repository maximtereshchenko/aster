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

    private final AtomicReference<SessionState> sessionState;
    private final Runnable onEnd;
    private final Subscribers subscribers;

    Session(LinkedHashSet<UUID> playerIds, Runnable onEnd) {
        this.sessionState = new AtomicReference<>(new Initializing(playerIds));
        this.onEnd = onEnd;
        this.subscribers = new Subscribers();
    }

    void execute(AsterCommand asterCommand) {
        var current = sessionState.get();
        switch (transition(asterCommand, current)) {
            case Continue(var next, var events) -> {
                sessionState.set(next);
                subscribers.consume(events);
            }
            case End(var events) -> {
                subscribers.consume(events);
                onEnd.run();
            }
        }
    }

    void subscribe(UUID playerId, Consumer<AsterEvent> consumer) {
        subscribers.add(playerId, consumer);
    }

    private Transition transition(AsterCommand asterCommand, SessionState current) {
        return switch (asterCommand) {
            case SubmitReadinessCommand command -> current.transition(command);
            case MarkTileCommand command -> current.transition(command);
        };
    }
}
