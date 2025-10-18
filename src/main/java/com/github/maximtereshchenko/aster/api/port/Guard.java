package com.github.maximtereshchenko.aster.api.port;

import com.github.maximtereshchenko.aster.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.api.state.SessionState;

public interface Guard {

    Approval approval(AsterCommand asterCommand, SessionState state);
}
