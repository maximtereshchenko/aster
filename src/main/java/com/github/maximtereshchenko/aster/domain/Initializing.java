package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.MarkTileCommand;
import com.github.maximtereshchenko.aster.api.SessionStarted;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;
import com.github.maximtereshchenko.aster.api.TurnStarted;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Initializing implements SessionState {

    private final LinkedHashSet<UUID> playerIds;
    private final Set<UUID> ready;

    private Initializing(LinkedHashSet<UUID> playerIds, Set<UUID> ready) {
        this.playerIds = playerIds;
        this.ready = ready;
    }

    Initializing(LinkedHashSet<UUID> playerIds) {
        this(playerIds, new HashSet<>());
    }

    @Override
    public Transition transition(SubmitReadinessCommand command) {
        var copy = new HashSet<>(ready);
        copy.add(command.playerId());
        if (!copy.containsAll(playerIds)) {
            return new Transition(new Initializing(playerIds, copy));
        }
        var activePlayerId = playerIds.getFirst();
        return new Transition(
            new Running(playerIds, activePlayerId),
            playerIds.stream()
                .flatMap(receiverId ->
                             Stream.of(
                                 new SessionStarted(command.sessionId(), receiverId),
                                 new TurnStarted(command.sessionId(), receiverId, activePlayerId)
                             )
                )
                .collect(Collectors.toCollection(LinkedHashSet::new))
        );
    }

    @Override
    public Transition transition(MarkTileCommand command) {
        throw new UnsupportedOperationException(); //TODO
    }
}
