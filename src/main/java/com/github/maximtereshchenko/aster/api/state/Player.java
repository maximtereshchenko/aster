package com.github.maximtereshchenko.aster.api.state;

import java.util.UUID;

public record Player(UUID id, PlayerStatus status) {

    public Player(UUID id) {
        this(id, PlayerStatus.PENDING);
    }

    public Player withStatus(PlayerStatus status) {
        return new Player(id, status);
    }
}
