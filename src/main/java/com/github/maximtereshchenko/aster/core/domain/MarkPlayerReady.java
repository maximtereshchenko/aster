package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.SubmitReadinessCommand;
import com.github.maximtereshchenko.aster.core.api.state.PlayerStatus;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.function.Consumer;

final class MarkPlayerReady implements Effect {

    @Override
    public SessionState state(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (trigger instanceof CommandApproved(var command) &&
                command instanceof SubmitReadinessCommand submitReadinessCommand) {
            publisher.accept(new PlayerReady(submitReadinessCommand));
            return state.withPlayerStatus(submitReadinessCommand.playerId(), PlayerStatus.READY);
        }
        return state;
    }
}
