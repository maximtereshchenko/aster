package com.github.maximtereshchenko.aster.core.api.event;

public sealed interface AsterEvent
    permits CommandRejectedEvent,
                SessionEndedEvent,
                SessionStartedEvent,
                TileMarkedEvent,
                TurnStartedEvent {}
