package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.command.ConnectCommand;
import com.github.maximtereshchenko.aster.core.api.command.Connection;
import com.github.maximtereshchenko.aster.core.api.event.AsterEvent;

import java.util.*;

public final class FakeAsterCoreModule implements AsterCoreModule {

    private final Set<UUID> sessions = new HashSet<>();
    private final Map<UUID, Connection> players = new HashMap<>();

    @Override
    public void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId) {
        sessions.add(sessionId);
    }

    @Override
    public void execute(AsterCommand asterCommand) {
        if (asterCommand instanceof ConnectCommand connectCommand) {
            players.put(connectCommand.playerId(), connectCommand.connection());
        }
    }

    public Set<UUID> sessions() {
        return sessions;
    }

    public Set<UUID> players() {
        return players.keySet();
    }

    public void clear() {
        sessions.clear();
        players.clear();
    }

    public void sendEvent(UUID playerId, AsterEvent asterEvent) {
        players.get(playerId).accept(asterEvent);
    }

    public void disconnectPlayers() {
        players.values().forEach(Connection::close);
    }
}
