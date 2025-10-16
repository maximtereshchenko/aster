package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterEvent;

import java.util.LinkedHashSet;

record Success(SessionState next, LinkedHashSet<AsterEvent> events) implements Transition {

    Success(SessionState next) {
        this(next, new LinkedHashSet<>());
    }
}
