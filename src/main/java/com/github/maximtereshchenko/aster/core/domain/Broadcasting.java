package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.Connection;
import com.github.maximtereshchenko.aster.core.api.event.*;
import com.github.maximtereshchenko.aster.core.api.state.Player;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.UUID;
import java.util.function.Consumer;

final class Broadcasting extends SideEffect {

    private final UUID playerId;
    private final Connection connection;

    Broadcasting(UUID playerId, Connection connection) {
        this.playerId = playerId;
        this.connection = connection;
    }

    @Override
    void onTrigger(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        switch (trigger) {
            case CommandRejected(var asterCommand, var reason) -> {
                if (asterCommand.playerId().equals(playerId)) {
                    connection.accept(new CommandRejectedEvent(asterCommand, reason));
                }
            }
            case SessionStarted() -> state.players()
                                         .stream()
                                         .map(Player::id)
                                         .filter(id -> !id.equals(playerId))
                                         .findAny()
                                         .map(SessionStartedEvent::new)
                                         .ifPresent(connection);
            case TileMarked(var row, var column, var actorId) -> connection.accept(
                new TileMarkedEvent(actorId, row, column)
            );
            case TurnStarted(var activePlayerId) ->
                connection.accept(new TurnStartedEvent(activePlayerId));
            case SessionEnded(var winnerId) -> {
                connection.accept(new SessionEndedEvent(winnerId));
                connection.close();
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
