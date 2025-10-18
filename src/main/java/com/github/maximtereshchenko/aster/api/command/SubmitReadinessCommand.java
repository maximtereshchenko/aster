package com.github.maximtereshchenko.aster.api.command;

import java.util.UUID;

public record SubmitReadinessCommand(UUID sessionId, UUID playerId) implements AsterCommand {}
