package com.github.maximtereshchenko.aster.core.api.command;

import java.util.UUID;

public record ConnectCommand(UUID sessionId, UUID playerId, Connection connection)
    implements AsterCommand {}
