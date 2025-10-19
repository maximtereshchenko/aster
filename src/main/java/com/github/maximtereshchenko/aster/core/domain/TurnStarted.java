package com.github.maximtereshchenko.aster.core.domain;

import java.util.UUID;

record TurnStarted(UUID playerId) implements Trigger {}
