package com.github.maximtereshchenko.aster.core.api.event;

import java.util.UUID;

public record SessionStartedEvent(UUID opponentId) implements AsterEvent {}
