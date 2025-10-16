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

    Session(LinkedHashSet<UUID> playerIds) {
        this.subscribers = new Subscribers();
        this.sessionState = new AtomicReference<>(new Initializing(playerIds));
    }

    void execute(AsterCommand asterCommand) {
        var current = sessionState.get();
        var transition = switch (asterCommand) {
            case SubmitReadinessCommand command -> current.transition(command);
            case MarkTileCommand command -> current.transition(command);
        };
        sessionState.set(transition.next());
        subscribers.consume(transition.events());
    }

    void subscribe(UUID playerId, Consumer<AsterEvent> consumer) {
        subscribers.add(playerId, consumer);
    }
}
