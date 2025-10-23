package com.github.maximtereshchenko.aster.core.api.port;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;

public interface Guard {

    Approval approval(AsterCommand asterCommand, SessionStateProjection state);
}
