package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.function.Consumer;

final class OnSessionEndSideEffect extends SideEffect {

    private final Runnable onEnd;

    OnSessionEndSideEffect(Runnable onEnd) {
        this.onEnd = onEnd;
    }

    @Override
    void onTrigger(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (trigger instanceof SessionEnded) {
            onEnd.run();
        }
    }
}
