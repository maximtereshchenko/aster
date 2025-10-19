package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

final class RemoveEndedSession extends SideEffect {

    private final UUID sessionsId;
    private final Map<UUID, Session> sessions;

    RemoveEndedSession(UUID sessionsId, Map<UUID, Session> sessions) {
        this.sessionsId = sessionsId;
        this.sessions = sessions;
    }

    @Override
    void onTrigger(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (trigger instanceof SessionEnded) {
            sessions.remove(sessionsId);
        }
    }
}
