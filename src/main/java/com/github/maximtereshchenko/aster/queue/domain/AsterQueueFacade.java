package com.github.maximtereshchenko.aster.queue.domain;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;

import java.util.UUID;
import java.util.function.Consumer;

public final class AsterQueueFacade implements AsterQueueModule {

    private final AsterCoreModule asterCoreModule;

    public AsterQueueFacade(AsterCoreModule asterCoreModule) {
        this.asterCoreModule = asterCoreModule;
    }

    @Override
    public void createSessions() {

    }

    @Override
    public void queue(UUID playerId, Consumer<UUID> sessionIdConsumer) {
        
    }
}
