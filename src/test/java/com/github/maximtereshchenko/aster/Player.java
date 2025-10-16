package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.AsterEvent;
import com.github.maximtereshchenko.aster.api.AsterModule;
import com.github.maximtereshchenko.aster.api.MarkTileCommand;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class Player {

    private final UUID sessionId;
    private final UUID id;
    private final AsterModule module;
    private final List<AsterEvent> events;

    private Player(UUID sessionId, UUID id, AsterModule module) {
        this.sessionId = sessionId;
        this.id = id;
        this.module = module;
        this.events = new ArrayList<>();
    }

    static Player from(UUID sessionId, UUID id, AsterModule module) {
        var player = new Player(sessionId, id, module);
        module.subscribe(sessionId, id, player.events::add);
        return player;
    }

    UUID id() {
        return id;
    }

    List<AsterEvent> events() {
        return events;
    }

    void submitReadiness() {
        module.execute(new SubmitReadinessCommand(sessionId, id));
    }

    void markTile(int row, int column) {
        module.execute(new MarkTileCommand(sessionId, id, row, column));
    }
}
