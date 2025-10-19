package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.function.Consumer;

abstract class SideEffect implements Effect {

    @Override
    public final SessionState state(
        Trigger trigger,
        SessionState state,
        Consumer<Trigger> publisher
    ) {
        onTrigger(trigger, state, publisher);
        return state;
    }

    abstract void onTrigger(Trigger trigger, SessionState state, Consumer<Trigger> publisher);
}
