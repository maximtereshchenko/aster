package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.Connection;
import com.github.maximtereshchenko.aster.core.api.event.*;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.UUID;
import java.util.function.Consumer;

final class Broadcasting extends SideEffect {

    private final UUID playerId;
    private final Connection player;

    Broadcasting(UUID playerId, Connection player) {
        this.playerId = playerId;
        this.player = player;
    }

    @Override
    void onTrigger(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        switch (trigger) {
            case CommandRejected(var asterCommand, var reason) -> {
                if (asterCommand.playerId().equals(playerId)) {
                    player.accept(new CommandRejectedEvent(asterCommand, reason));
                }
            }
            case SessionStarted() -> player.accept(new SessionStartedEvent());
            case TileMarked(var row, var column, var actorId) -> player.accept(
                new TileMarkedEvent(actorId, row, column)
            );
            case TurnStarted(var activePlayerId) ->
                player.accept(new TurnStartedEvent(activePlayerId));
            case SessionEnded(var winnerId) -> {
                player.accept(new SessionEndedEvent(winnerId));
                player.close();
            }
            case PlayerReady ignored -> {
                //empty
            }
            case CommandApproved ignored -> {
                //empty
            }
        }
    }
}
