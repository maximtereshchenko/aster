package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.ConnectCommand;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.function.Consumer;

final class RegisterBroadcasting extends SideEffect {

    private final Effects effects;

    RegisterBroadcasting(Effects effects) {
        this.effects = effects;
    }

    @Override
    void onTrigger(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (trigger instanceof CommandApproved(var command) &&
                command instanceof ConnectCommand connectCommand) {
            effects.register(
                new Broadcasting(connectCommand.playerId(), connectCommand.connection())
            );
        }
    }
}
