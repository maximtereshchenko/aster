package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.*;

import java.util.LinkedHashSet;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Running implements SessionState {

    private final LinkedHashSet<UUID> playerIds;
    private final UUID activePlayerId;
    private final MarkedTiles markedTiles;

    private Running(LinkedHashSet<UUID> playerIds, UUID activePlayerId, MarkedTiles markedTiles) {
        this.playerIds = playerIds;
        this.activePlayerId = activePlayerId;
        this.markedTiles = markedTiles;
    }

    Running(LinkedHashSet<UUID> playerIds, UUID activePlayerId) {
        this(playerIds, activePlayerId, new MarkedTiles());
    }

    @Override
    public Transition transition(SubmitReadinessCommand command) {
        return new Continue(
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
            return new Continue(
                this,
                new CommandRejected(
                    command.sessionId(),
                    command.playerId(),
                    command,
                    "Player is not currently active"
                )
            );
        }
        var nextMarkedTiles = markedTiles.with(new MarkedTile(command));
        return nextMarkedTiles.winnerId()
                   .<Transition>map(
                       winnerId -> new End(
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
                                                new SessionEnded(
                                                    command.sessionId(),
                                                    receiverId,
                                                    activePlayerId
                                                )
                                            )
                               )
                               .collect(Collectors.toCollection(LinkedHashSet::new))
                       )
                   )
                   .orElseGet(
                       () -> {
                           var nextPlayerId = playerIds.stream()
                                                  .filter(playerId -> !activePlayerId.equals(
                                                      playerId))
                                                  .findAny()
                                                  .orElseThrow();
                           return new Continue(
                               new Running(playerIds, nextPlayerId, nextMarkedTiles),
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
                                                    new TurnStarted(
                                                        command.sessionId(),
                                                        receiverId,
                                                        nextPlayerId
                                                    )
                                                )
                                   )
                                   .collect(Collectors.toCollection(LinkedHashSet::new))
                           );
                       });
    }
}
