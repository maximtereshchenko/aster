package com.github.maximtereshchenko.aster.core.api.command;

import java.util.UUID;

public sealed interface AsterCommand permits ConnectCommand, MarkTileCommand,
                                                 SubmitReadinessCommand {

    UUID sessionId();

    UUID playerId();
}
