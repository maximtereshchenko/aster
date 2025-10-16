package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public record CommandRejected(
    UUID sessionId,
    UUID playerId,
    AsterCommand asterCommand,
    String reason
) implements AsterEvent {}
