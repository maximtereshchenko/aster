package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;

interface SessionState {

    Transition transition(SubmitReadinessCommand command);
}
