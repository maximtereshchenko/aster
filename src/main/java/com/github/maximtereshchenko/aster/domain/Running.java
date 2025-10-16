package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.CommandRejected;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;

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
    public Transition transition(SubmitReadinessCommand command) {
        return new Success(
            this,
            new CommandRejected(sessionId, command.playerId(), command, "Session is started")
        );
    }
}
