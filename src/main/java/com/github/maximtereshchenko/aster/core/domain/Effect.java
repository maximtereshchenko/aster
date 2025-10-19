package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.function.Consumer;

interface Effect {

    SessionState state(Trigger trigger, SessionState state, Consumer<Trigger> publisher);
}
