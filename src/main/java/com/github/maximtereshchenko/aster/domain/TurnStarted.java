package com.github.maximtereshchenko.aster.domain;

import java.util.UUID;

record TurnStarted(UUID playerId) implements Trigger {}
