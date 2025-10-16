package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.*;

import java.util.LinkedHashSet;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Running implements SessionState {

    private final UUID sessionId;
    private final LinkedHashSet<UUID> playerIds;
    private final UUID activePlayerId;

    Running(UUID sessionId, LinkedHashSet<UUID> playerIds, UUID activePlayerId) {
        this.sessionId = sessionId;
        this.playerIds = playerIds;
        this.activePlayerId = activePlayerId;
    }

    @Override
    public Transition transition(SubmitReadinessCommand command) {
        return new Success(
            this,
            new CommandRejected(sessionId, command.playerId(), command, "Session is started")
        );
    }

    @Override
    public Transition transition(MarkTileCommand command) {
        var next = playerIds.stream()
                       .filter(playerId -> !activePlayerId.equals(playerId))
                       .findAny()
                       .orElseThrow();
        return new Success(
            this,
            playerIds.stream()
                .flatMap(receiverId ->
                             Stream.of(
                                 new TileMarked(
                                     sessionId,
                                     receiverId,
                                     activePlayerId,
                                     command.row(),
                                     command.column()
                                 ),
                                 new TurnStarted(sessionId, receiverId, next)
                             )
                )
                .collect(Collectors.toCollection(LinkedHashSet::new))
        );
    }
}
