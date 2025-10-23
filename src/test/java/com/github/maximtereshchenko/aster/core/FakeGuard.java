package com.github.maximtereshchenko.aster.core;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.port.*;

import java.util.function.Predicate;

final class FakeGuard implements Guard {

    private Predicate<AsterCommand> predicate = asterCommand -> true;

    @Override
    public Approval approval(AsterCommand asterCommand, SessionStateProjection state) {
        if (predicate.test(asterCommand)) {
            return new Approved();
        }
        return new Rejected("");
    }

    void reject(Class<? extends AsterCommand> type) {
        predicate = asterCommand -> !type.isInstance(asterCommand);
    }
}
