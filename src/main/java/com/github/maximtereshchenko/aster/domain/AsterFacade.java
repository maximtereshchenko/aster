package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterCommand;
import com.github.maximtereshchenko.aster.api.AsterEvent;
import com.github.maximtereshchenko.aster.api.AsterModule;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class AsterFacade implements AsterModule {

    private final Map<UUID, Session> sessions = new ConcurrentHashMap<>();

    @Override
    public void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId) {
        sessions.put(
            sessionId,
            new Session(
                new LinkedHashSet<>(List.of(firstPlayerId, secondPlayerId)),
                () -> sessions.remove(secondPlayerId)
            )
        );
    }

    @Override
    public void execute(AsterCommand asterCommand) {
        sessions.get(asterCommand.sessionId()).execute(asterCommand);
    }

    @Override
    public void subscribe(UUID sessionId, UUID playerId, Consumer<AsterEvent> consumer) {
        sessions.get(sessionId).subscribe(playerId, consumer);
    }
}
