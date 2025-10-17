package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.*;

import java.util.LinkedHashSet;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Running implements SessionState {

    private final LinkedHashSet<UUID> playerIds;
    private final UUID activePlayerId;
    private final Tiles markedTiles;

    private Running(LinkedHashSet<UUID> playerIds, UUID activePlayerId, Tiles markedTiles) {
        this.playerIds = playerIds;
        this.activePlayerId = activePlayerId;
        this.markedTiles = markedTiles;
    }

    Running(LinkedHashSet<UUID> playerIds, UUID activePlayerId) {
        this(playerIds, activePlayerId, new Tiles());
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
        var next = markedTiles.with(new MarkedTile(command));
        return next.winnerId()
                   .<Transition>map(
                       winnerId -> new End(
                           events(
                               command,
                               receiverId -> new SessionEnded(
                                   command.sessionId(),
                                   receiverId,
                                   activePlayerId
                               )
                           )
                       )
                   )
                   .orElseGet(() -> whenNoWinner(command, next));
    }

    private Transition whenNoWinner(MarkTileCommand command, Tiles next) {
        if (!next.hasFreeTiles()) {
            return new End(
                events(
                    command,
                    receiverId -> new SessionEnded(command.sessionId(), receiverId)
                )
            );
        }
        var nextPlayerId = playerIds.stream()
                               .filter(playerId -> !activePlayerId.equals(playerId))
                               .findAny()
                               .orElseThrow();
        return new Continue(
            new Running(playerIds, nextPlayerId, next),
            events(
                command,
                receiverId -> new TurnStarted(
                    command.sessionId(),
                    receiverId,
                    nextPlayerId
                )
            )
        );
    }

    private LinkedHashSet<AsterEvent> events(
        MarkTileCommand command,
        Function<UUID, AsterEvent> function
    ) {
        return playerIds.stream()
                   .flatMap(receiverId ->
                                Stream.of(
                                    new TileMarked(
                                        command.sessionId(),
                                        receiverId,
                                        activePlayerId,
                                        command.row(),
                                        command.column()
                                    ),
                                    function.apply(receiverId)
                                )
                   )
                   .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
