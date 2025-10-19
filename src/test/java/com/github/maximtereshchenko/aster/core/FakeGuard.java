package com.github.maximtereshchenko.aster.core;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.port.Approval;
import com.github.maximtereshchenko.aster.core.api.port.Approved;
import com.github.maximtereshchenko.aster.core.api.port.Guard;
import com.github.maximtereshchenko.aster.core.api.port.Rejected;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.function.Predicate;

final class FakeGuard implements Guard {

    private Predicate<AsterCommand> predicate = asterCommand -> true;

    @Override
    public Approval approval(AsterCommand asterCommand, SessionState state) {
        if (predicate.test(asterCommand)) {
            return new Approved();
        }
        return new Rejected("");
    }

    void reject(Class<? extends AsterCommand> type) {
        predicate = asterCommand -> !type.isInstance(asterCommand);
    }
}
