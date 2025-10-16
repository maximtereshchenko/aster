package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterCommand;
import com.github.maximtereshchenko.aster.api.AsterEvent;
import com.github.maximtereshchenko.aster.api.AsterModule;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public final class AsterFacade implements AsterModule {

    private final Map<UUID, Session> sessions = new HashMap<>();

    @Override
    public void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId) {
        sessions.put(sessionId, new Session(sessionId, firstPlayerId, secondPlayerId));
    }

    @Override
    public void onCommand(AsterCommand asterCommand) {
        switch (asterCommand) {
            case SubmitReadinessCommand command ->
                sessions.get(command.sessionId()).submitReadiness(command.playerId());
        }
    }

    @Override
    public void subscribe(UUID sessionId, UUID playerId, Consumer<AsterEvent> consumer) {
        sessions.get(sessionId).subscribe(playerId, consumer);
    }
}
