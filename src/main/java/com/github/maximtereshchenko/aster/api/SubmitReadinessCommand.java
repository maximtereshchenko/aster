package com.github.maximtereshchenko.aster.api;

import java.util.UUID;

public record SubmitReadinessCommand(UUID sessionId, UUID playerId) implements AsterCommand {}
