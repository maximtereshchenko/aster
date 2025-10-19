package com.github.maximtereshchenko.aster.queue;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

final class FakeAsterCoreModule implements AsterCoreModule {

    private final Set<UUID> sessions = new HashSet<>();

    @Override
    public void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId) {
        sessions.add(sessionId);
    }

    @Override
    public void execute(AsterCommand asterCommand) {
        throw new UnsupportedOperationException();
    }

    Set<UUID> sessions() {
        return sessions;
    }
}
