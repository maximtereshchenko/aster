package com.github.maximtereshchenko.aster.api.event;

import java.util.UUID;

public record TurnStartedEvent(UUID playerId) implements AsterEvent {}
