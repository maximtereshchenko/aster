package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.CommandRejected;
import com.github.maximtereshchenko.aster.api.SessionStarted;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;
import com.github.maximtereshchenko.aster.api.TurnStarted;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(AsterExtension.class)
final class AsterModuleTests {

    @Nested
    class SubmitReadinessCommandTests {

        @Test
        void givenSinglePlayerReady_whenSubmitReadinessCommand_thenSessionNotStarted(
            Session session
        ) {
            session.firstPlayer().submitReadiness();
            assertThat(session.firstPlayer().events()).isEmpty();
            assertThat(session.secondPlayer().events()).isEmpty();
        }

        @Test
        void givenBothPlayersReady_whenSubmitReadinessCommand_thenSessionStarted(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            assertThat(session.firstPlayer().events())
                .containsExactly(
                    new SessionStarted(session.id(), session.firstPlayer().id()),
                    new TurnStarted(
                        session.id(),
                        session.firstPlayer().id(),
                        session.firstPlayer().id()
                    )
                );
            assertThat(session.secondPlayer().events())
                .containsExactly(
                    new SessionStarted(session.id(), session.secondPlayer().id()),
                    new TurnStarted(
                        session.id(),
                        session.secondPlayer().id(),
                        session.firstPlayer().id()
                    )
                );
        }

        @Test
        void givenSessionStarted_whenSubmitReadinessCommand_thenFailedCommandResponse(
            Session session
        ) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            assertThat(session.firstPlayer().events())
                .containsExactly(
                    new SessionStarted(session.id(), session.firstPlayer().id()),
                    new TurnStarted(
                        session.id(),
                        session.firstPlayer().id(),
                        session.firstPlayer().id()
                    )
                );
            assertThat(session.secondPlayer().events())
                .containsExactly(
                    new SessionStarted(session.id(), session.secondPlayer().id()),
                    new TurnStarted(
                        session.id(),
                        session.secondPlayer().id(),
                        session.firstPlayer().id()
                    ),
                    new CommandRejected(
                        session.id(),
                        session.secondPlayer().id(),
                        new SubmitReadinessCommand(session.id(), session.secondPlayer().id()),
                        "Session is started"
                    )
                );
        }
    }
}
