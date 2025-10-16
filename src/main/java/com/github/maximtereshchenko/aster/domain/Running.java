package com.github.maximtereshchenko.aster.domain;

import java.util.Set;
import java.util.UUID;

final class Running implements SessionState {

    private final UUID sessionId;
    private final Set<UUID> playerIds;

    Running(UUID sessionId, Set<UUID> playerIds) {
        this.sessionId = sessionId;
        this.playerIds = playerIds;
    }

    @Override
    public Transition whenPlayerReady(UUID playerId) {
        return new Success(this);
    }
}
