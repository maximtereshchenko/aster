package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.SubmitReadinessCommand;

import java.util.UUID;

record PlayerReady(UUID playerId) implements Trigger {

    PlayerReady(SubmitReadinessCommand command) {
        this(command.playerId());
    }
}
