package com.github.maximtereshchenko.aster.core.api.command;

import com.github.maximtereshchenko.aster.core.api.event.AsterEvent;

import java.util.UUID;
import java.util.function.Consumer;

public record ConnectCommand(UUID sessionId, UUID playerId, Consumer<AsterEvent> consumer)
    implements AsterCommand {}
