package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterEvent;

import java.util.LinkedHashSet;
import java.util.List;

record Transition(SessionState next, LinkedHashSet<AsterEvent> events) {

    Transition(SessionState next) {
        this(next, new LinkedHashSet<>());
    }

    Transition(SessionState next, AsterEvent... asterEvents) {
        this(next, new LinkedHashSet<>(List.of(asterEvents)));
    }
}
