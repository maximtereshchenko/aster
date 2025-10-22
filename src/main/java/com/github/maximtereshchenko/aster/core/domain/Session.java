package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.port.Approved;
import com.github.maximtereshchenko.aster.core.api.port.Guard;
import com.github.maximtereshchenko.aster.core.api.port.Rejected;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.stream.Stream;

final class Session {

    private final Guard guard;
    private final Effects effects;
    private final ScheduledExecutorService scheduler;
    private SessionState state;

    Session(
        Guard guard,
        List<UUID> playerIds,
        RemoveEndedSession removeEndedSession
    ) {
        this.guard = guard;
        this.effects = new Effects();
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.state = new SessionState(playerIds);
        Stream.of(
                new RegisterBroadcasting(effects),
                new MarkPlayerReady(),
                new MarkTile(),
                new StartSession(),
                new WinCondition(),
                new ChooseActivePlayer(),
                removeEndedSession
            )
            .forEach(effects::register);
    }

    void submit(AsterCommand asterCommand) {
        scheduler.submit(() -> execute(asterCommand));
    }

    private void execute(AsterCommand asterCommand) {
        //TODO Exceptions
        state = effects.state(
            switch (guard.approval(asterCommand, state)) {
                case Approved() -> new CommandApproved(asterCommand);
                case Rejected(var reason) -> new CommandRejected(asterCommand, reason);
            },
            state
        );
    }
}
