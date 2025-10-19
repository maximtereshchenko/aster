package com.github.maximtereshchenko.aster.core.api.event;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;

public record CommandRejectedEvent(AsterCommand asterCommand, String reason)
    implements AsterEvent {}
