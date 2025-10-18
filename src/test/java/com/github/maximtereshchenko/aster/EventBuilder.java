package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.api.event.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

final class EventBuilder {

    private final UUID sessionId;
    private final List<Function<UUID, AsterEvent>> events;

    private EventBuilder(UUID sessionId, List<Function<UUID, AsterEvent>> events) {
        this.sessionId = sessionId;
        this.events = events;
    }

    EventBuilder(UUID sessionId) {
        this(sessionId, List.of());
    }

    EventBuilder withSessionStarted() {
        return with(playerId -> new SessionStartedEvent());
    }

    EventBuilder withTurnStarted(UUID activePlayerId) {
        return with(playerId -> new TurnStartedEvent(activePlayerId));
    }

    EventBuilder withCommandRejected(AsterCommand asterCommand, String reason) {
        return with(playerId -> new CommandRejectedEvent(asterCommand, reason));
    }

    EventBuilder withTileMarked(UUID actorId, int row, int column) {
        return with(playerId -> new TileMarkedEvent(actorId, row, column));
    }

    EventBuilder withSessionEnded(UUID winnerId) {
        return with(playerId -> new SessionEndedEvent(winnerId));
    }

    EventBuilder withSessionEnded() {
        return with(playerId -> new SessionEndedEvent());
    }

    AsterEvent[] build(UUID playerId) {
        return events.stream()
                   .map(event -> event.apply(playerId))
                   .toArray(AsterEvent[]::new);
    }

    private EventBuilder with(Function<UUID, AsterEvent> event) {
        var copy = new ArrayList<>(events);
        copy.add(event);
        return new EventBuilder(sessionId, copy);
    }
}
