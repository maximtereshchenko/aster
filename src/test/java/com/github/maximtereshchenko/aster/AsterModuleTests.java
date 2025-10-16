package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.*;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(AsterExtension.class)
final class AsterModuleTests {

    @Nested
    class SubmitReadinessCommandTests {

        @Test
        void givenSinglePlayerReady_thenSessionNotStarted(Session session) {
            session.firstPlayer().submitReadiness();
            assertThat(session.firstPlayer().events()).isEmpty();
            assertThat(session.secondPlayer().events()).isEmpty();
        }

        @Test
        void givenBothPlayersReady_thenSessionStarted(Session session) {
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
        void givenSessionStarted_thenCommandRejected(Session session) {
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

    @Nested
    class MarkTileCommandTests {

        @Test
        void givenPlayerTurn_thenTileMarked(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            session.firstPlayer().markTile(0, 0);
            assertThat(session.firstPlayer().events())
                .containsExactly(
                    new SessionStarted(session.id(), session.firstPlayer().id()),
                    new TurnStarted(
                        session.id(),
                        session.firstPlayer().id(),
                        session.firstPlayer().id()
                    ),
                    new TileMarked(
                        session.id(),
                        session.firstPlayer().id(),
                        session.firstPlayer().id(),
                        0,
                        0
                    ),
                    new TurnStarted(
                        session.id(),
                        session.firstPlayer().id(),
                        session.secondPlayer().id()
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
                    new TileMarked(
                        session.id(),
                        session.secondPlayer().id(),
                        session.firstPlayer().id(),
                        0,
                        0
                    ),
                    new TurnStarted(
                        session.id(),
                        session.secondPlayer().id(),
                        session.secondPlayer().id()
                    )
                );
        }

        @Test
        void givenSessionNotStarted_thenCommandRejected(Session session) {
            session.firstPlayer().markTile(0, 0);
            assertThat(session.firstPlayer().events())
                .containsExactly(
                    new CommandRejected(
                        session.id(),
                        session.firstPlayer().id(),
                        new MarkTileCommand(session.id(), session.firstPlayer().id(), 0, 0),
                        "Session is not started"
                    )
                );
            assertThat(session.secondPlayer().events()).isEmpty();
        }

        @Test
        void givenAnotherPlayerTurn_thenCommandRejected(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            session.secondPlayer().markTile(0, 0);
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
                        new MarkTileCommand(session.id(), session.secondPlayer().id(), 0, 0),
                        "Player is not currently active"
                    )
                );
        }
    }
}
