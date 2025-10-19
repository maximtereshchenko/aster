package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.event.*;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.UUID;
import java.util.function.Consumer;

final class Broadcasting extends SideEffect {

    private final UUID playerId;
    private final Consumer<AsterEvent> consumer;

    Broadcasting(UUID playerId, Consumer<AsterEvent> consumer) {
        this.playerId = playerId;
        this.consumer = consumer;
    }

    @Override
    void onTrigger(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        switch (trigger) {
            case CommandRejected(var asterCommand, var reason) -> {
                if (asterCommand.playerId().equals(playerId)) {
                    consumer.accept(new CommandRejectedEvent(asterCommand, reason));
                }
            }
            case SessionStarted() -> consumer.accept(new SessionStartedEvent());
            case TileMarked(var row, var column, var actorId) -> consumer.accept(
                new TileMarkedEvent(actorId, row, column)
            );
            case TurnStarted(var activePlayerId) ->
                consumer.accept(new TurnStartedEvent(activePlayerId));
            case SessionEnded(var winnerId) -> consumer.accept(new SessionEndedEvent(winnerId));
            case PlayerReady ignored -> {
                //empty
            }
            case CommandApproved ignored -> {
                //empty
            }
        }
    }
}
