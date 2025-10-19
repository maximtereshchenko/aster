package com.github.maximtereshchenko.aster.core.api.port;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

public interface Guard {

    Approval approval(AsterCommand asterCommand, SessionState state);
}
