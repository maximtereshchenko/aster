package com.github.maximtereshchenko.aster.api;

import com.github.maximtereshchenko.aster.api.command.AsterCommand;

import java.util.UUID;

public interface AsterModule {

    void createSession(UUID sessionId, UUID firstPlayerId, UUID secondPlayerId);

    void execute(AsterCommand asterCommand);
}
