package com.github.maximtereshchenko.aster.queue.api;

import java.util.UUID;
import java.util.function.Consumer;

public interface AsterQueueModule {

    void createSessions();

    void queue(UUID playerId, Consumer<UUID> sessionIdConsumer);

    void dequeue(UUID playerId);
}
