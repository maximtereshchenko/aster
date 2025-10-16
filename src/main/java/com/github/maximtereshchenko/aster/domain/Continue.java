package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterEvent;

import java.util.LinkedHashSet;
import java.util.List;

record Continue(SessionState next, LinkedHashSet<AsterEvent> events) implements Transition {

    Continue(SessionState next) {
        this(next, new LinkedHashSet<>());
    }

    Continue(SessionState next, AsterEvent... asterEvents) {
        this(next, new LinkedHashSet<>(List.of(asterEvents)));
    }
}
