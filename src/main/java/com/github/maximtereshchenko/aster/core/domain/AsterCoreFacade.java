package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.port.Guard;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class AsterCoreFacade implements AsterCoreModule {

    private final Guard guard;
    private final Consumer<Throwable> exceptionHandler;
    private final Map<UUID, Session> sessions;

    public AsterCoreFacade(Guard guard, Consumer<Throwable> exceptionHandler) {
        this.guard = guard;
        this.exceptionHandler = exceptionHandler;
        this.sessions = new ConcurrentHashMap<>();
    }

    @Override
    public void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId) {
        sessions.put(
            sessionId,
            new Session(
                guard,
                List.of(firstPlayerId, secondPlayerId),
                exceptionHandler,
                () -> sessions.remove(sessionId)
            )
        );
    }

    @Override
    public void execute(AsterCommand asterCommand) {
        if (!sessions.containsKey(asterCommand.sessionId())) {
            throw new IllegalArgumentException();
        }
        sessions.get(asterCommand.sessionId()).submit(asterCommand);
    }
}
