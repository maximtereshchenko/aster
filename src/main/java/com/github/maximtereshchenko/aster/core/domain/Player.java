package com.github.maximtereshchenko.aster.core.domain;

import java.util.UUID;

record Player(UUID id, PlayerStatus status) {

    Player(UUID id) {
        this(id, PlayerStatus.PENDING);
    }

    Player withStatus(PlayerStatus status) {
        return new Player(id, status);
    }
}
