package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.port.Approved;
import com.github.maximtereshchenko.aster.core.api.port.Guard;
import com.github.maximtereshchenko.aster.core.api.port.Rejected;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Consumer;
import java.util.stream.Stream;

final class Session {

    private final Guard guard;
    private final Effects effects;
    private final ExecutorService scheduler;
    private SessionState state;

    Session(
        Guard guard,
        List<UUID> playerIds,
        Consumer<Throwable> exceptionHandler,
        Runnable onEnd
    ) {
        this.guard = guard;
        this.effects = new Effects();
        this.scheduler = Executors.newSingleThreadExecutor(threadFactory(exceptionHandler, onEnd));
        this.state = new SessionState(playerIds);
        Stream.of(
                new RegisterBroadcasting(effects),
                new MarkPlayerReady(),
                new MarkTile(),
                new StartSession(),
                new WinCondition(),
                new ChooseActivePlayer(),
                new OnSessionEndSideEffect(onEnd)
            )
            .forEach(effects::register);
    }

    void submit(AsterCommand asterCommand) {
        scheduler.execute(() -> execute(asterCommand));
    }

    private ThreadFactory threadFactory(Consumer<Throwable> exceptionHandler, Runnable onEnd) {
        return Thread.ofVirtual()
                   .uncaughtExceptionHandler((thread, throwable) -> {
                       exceptionHandler.accept(throwable);
                       onEnd.run();
                   })
                   .factory();
    }

    private void execute(AsterCommand asterCommand) {
        state = effects.state(
            switch (guard.approval(asterCommand, state)) {
                case Approved() -> new CommandApproved(asterCommand);
                case Rejected(var reason) -> new CommandRejected(asterCommand, reason);
            },
            state
        );
    }
}
