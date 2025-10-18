package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.command.SubmitReadinessCommand;

import java.util.UUID;

record PlayerReady(UUID playerId) implements Trigger {

    PlayerReady(SubmitReadinessCommand command) {
        this(command.playerId());
    }
}
