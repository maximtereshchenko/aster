package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.SessionStarted;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

final class Initializing implements SessionState {

    private final UUID sessionId;
    private final Set<UUID> playerIds;
    private final Set<UUID> ready;

    private Initializing(UUID sessionId, Set<UUID> playerIds, Set<UUID> ready) {
        this.sessionId = sessionId;
        this.playerIds = playerIds;
        this.ready = ready;
    }

    Initializing(UUID sessionId, Set<UUID> playerIds) {
        this(sessionId, playerIds, new HashSet<>());
    }

    @Override
    public Transition transition(SubmitReadinessCommand command) {
        var copy = new HashSet<>(ready);
        copy.add(command.playerId());
        if (!copy.containsAll(playerIds)) {
            return new Success(new Initializing(sessionId, playerIds, copy));
        }
        return new Success(
            new Running(sessionId, playerIds),
            playerIds.stream()
                .map(receiverId -> new SessionStarted(sessionId, receiverId))
                .collect(Collectors.toCollection(LinkedHashSet::new))
        );
    }
}
