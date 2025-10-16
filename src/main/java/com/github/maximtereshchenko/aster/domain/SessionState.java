package com.github.maximtereshchenko.aster.domain;

import java.util.UUID;

interface SessionState {

    Transition whenPlayerReady(UUID playerId);
}
