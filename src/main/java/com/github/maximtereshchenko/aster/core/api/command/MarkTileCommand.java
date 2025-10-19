package com.github.maximtereshchenko.aster.core.api.command;

import java.util.UUID;

public record MarkTileCommand(UUID sessionId, UUID playerId, int row, int column)
    implements AsterCommand {}
