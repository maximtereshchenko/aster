package com.github.maximtereshchenko.aster.core;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.core.api.command.ConnectCommand;
import com.github.maximtereshchenko.aster.core.api.command.Connection;
import com.github.maximtereshchenko.aster.core.api.command.MarkTileCommand;
import com.github.maximtereshchenko.aster.core.api.command.SubmitReadinessCommand;
import com.github.maximtereshchenko.aster.core.api.event.AsterEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class Player implements Connection {

    private final UUID sessionId;
    private final UUID id;
    private final AsterCoreModule module;
    private final List<AsterEvent> events;
    private boolean isConnectionClosed = false;

    Player(UUID sessionId, UUID id, AsterCoreModule module) {
        this.sessionId = sessionId;
        this.id = id;
        this.module = module;
        this.events = new ArrayList<>();
    }

    @Override
    public void close() {
        isConnectionClosed = true;
    }

    @Override
    public void accept(AsterEvent asterEvent) {
        events.add(asterEvent);
    }

    UUID id() {
        return id;
    }

    List<AsterEvent> events() {
        return events;
    }

    boolean isConnectionClosed() {
        return isConnectionClosed;
    }

    void connect() {
        module.execute(new ConnectCommand(sessionId, id, this));
    }

    void submitReadiness() {
        module.execute(new SubmitReadinessCommand(sessionId, id));
    }

    void markTile(int row, int column) {
        module.execute(new MarkTileCommand(sessionId, id, row, column));
    }
}
