package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.command.ConnectCommand;
import com.github.maximtereshchenko.aster.core.api.event.AsterEvent;

import java.util.*;
import java.util.function.Consumer;

public final class FakeAsterCoreModule implements AsterCoreModule {

    private final Set<UUID> sessions = new HashSet<>();
    private final Map<UUID, Consumer<AsterEvent>> players = new HashMap<>();

    @Override
    public void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId) {
        sessions.add(sessionId);
    }

    @Override
    public void execute(AsterCommand asterCommand) {
        if (asterCommand instanceof ConnectCommand connectCommand) {
            players.put(connectCommand.playerId(), connectCommand.consumer());
        }
    }

    public void clear() {
        sessions.clear();
        players.clear();
    }

    public Set<UUID> sessions() {
        return sessions;
    }

    public Set<UUID> players() {
        return players.keySet();
    }

    public void sendEvent(UUID playerId, AsterEvent asterEvent) {
        players.get(playerId).accept(asterEvent);
    }
}
