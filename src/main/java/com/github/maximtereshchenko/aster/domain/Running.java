package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.*;

import java.util.LinkedHashSet;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Running implements SessionState {

    private final LinkedHashSet<UUID> playerIds;
    private final UUID activePlayerId;

    Running(LinkedHashSet<UUID> playerIds, UUID activePlayerId) {
        this.playerIds = playerIds;
        this.activePlayerId = activePlayerId;
    }

    @Override
    public Transition transition(SubmitReadinessCommand command) {
        return new Transition(
            this,
            new CommandRejected(
                command.sessionId(),
                command.playerId(),
                command,
                "Session is started"
            )
        );
    }

    @Override
    public Transition transition(MarkTileCommand command) {
        if (!command.playerId().equals(activePlayerId)) {
            return new Transition(
                this,
                new CommandRejected(
                    command.sessionId(),
                    command.playerId(),
                    command,
                    "Player is not currently active"
                )
            );
        }
        var next = playerIds.stream()
                       .filter(playerId -> !activePlayerId.equals(playerId))
                       .findAny()
                       .orElseThrow();
        return new Transition(
            this,
            playerIds.stream()
                .flatMap(receiverId ->
                             Stream.of(
                                 new TileMarked(
                                     command.sessionId(),
                                     receiverId,
                                     activePlayerId,
                                     command.row(),
                                     command.column()
                                 ),
                                 new TurnStarted(command.sessionId(), receiverId, next)
                             )
                )
                .collect(Collectors.toCollection(LinkedHashSet::new))
        );
    }
}
