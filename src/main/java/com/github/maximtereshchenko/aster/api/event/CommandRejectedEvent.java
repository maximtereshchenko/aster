package com.github.maximtereshchenko.aster.api.event;

import com.github.maximtereshchenko.aster.api.command.AsterCommand;

public record CommandRejectedEvent(AsterCommand asterCommand, String reason)
    implements AsterEvent {}
