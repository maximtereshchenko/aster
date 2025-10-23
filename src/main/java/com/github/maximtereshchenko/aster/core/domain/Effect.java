package com.github.maximtereshchenko.aster.core.domain;

import java.util.function.Consumer;

interface Effect {

    SessionState state(Trigger trigger, SessionState state, Consumer<Trigger> publisher);
}
