package com.github.maximtereshchenko.aster.api;

import java.util.UUID;
import java.util.function.Consumer;

public interface AsterModule {

    void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId);

    void onCommand(AsterCommand asterCommand);

    void subscribe(UUID sessionId, UUID playerId, Consumer<AsterEvent> consumer);
}
