package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public record SessionStarted(UUID sessionId) implements AsterEvent {}
