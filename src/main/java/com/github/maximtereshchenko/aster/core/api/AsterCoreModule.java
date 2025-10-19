package com.github.maximtereshchenko.aster.core.api;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;

import java.util.UUID;

public interface AsterCoreModule {

    void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId);

    void execute(AsterCommand asterCommand);
}
