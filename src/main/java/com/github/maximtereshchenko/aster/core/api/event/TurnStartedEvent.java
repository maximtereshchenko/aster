package com.github.maximtereshchenko.aster.core.api.event;

import java.util.UUID;

public record TurnStartedEvent(UUID playerId) implements AsterEvent {}
