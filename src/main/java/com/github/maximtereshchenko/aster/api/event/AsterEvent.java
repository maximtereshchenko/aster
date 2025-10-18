package com.github.maximtereshchenko.aster.api.event;

public sealed interface AsterEvent
    permits CommandRejectedEvent,
                SessionEndedEvent,
                SessionStartedEvent,
                TileMarkedEvent,
                TurnStartedEvent {}
