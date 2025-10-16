package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.CommandRejected;
import com.github.maximtereshchenko.aster.api.MarkTileCommand;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static com.github.maximtereshchenko.aster.MoreAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(AsterExtension.class)
final class AsterModuleTests {

    @Nested
    class SubmitReadinessCommandTests {

        @Test
        void givenSinglePlayerReady_thenSessionNotStarted(Session session) {
            session.firstPlayer().submitReadiness();
            assertThat(session.firstPlayer()).receivedNoEvents();
            assertThat(session.secondPlayer()).receivedNoEvents();
        }

        @Test
        void givenBothPlayersReady_thenSessionStarted(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted()
                                   .withTurnStarted(session.firstPlayer().id());
            assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
            assertThat(session.secondPlayer()).receivedEvents(eventBuilder);
        }

        @Test
        void givenSessionStarted_thenCommandRejected(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted()
                                   .withTurnStarted(session.firstPlayer().id());
            assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
            assertThat(session.secondPlayer())
                .receivedEvents(
                    eventBuilder.withCommandRejected(
                        new SubmitReadinessCommand(session.id(), session.secondPlayer().id()),
                        "Session is started"
                    )
                );
        }

        @Test
        void givenSessionEnded_thenExceptionThrown(Session session) {
            var firstPlayer = session.firstPlayer();
            firstPlayer.submitReadiness();
            session.secondPlayer().submitReadiness();
            firstPlayer.markTile(0, 0);
            session.secondPlayer().markTile(1, 0);
            firstPlayer.markTile(0, 1);
            session.secondPlayer().markTile(1, 1);
            firstPlayer.markTile(0, 2);
            assertThatThrownBy(firstPlayer::submitReadiness)
                .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class MarkTileCommandTests {

        @Test
        void givenPlayerTurn_thenTileMarked(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            session.firstPlayer().markTile(0, 0);
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted()
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 0, 0)
                                   .withTurnStarted(session.secondPlayer().id());
            assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
            assertThat(session.secondPlayer()).receivedEvents(eventBuilder);
        }

        @Test
        void givenSessionNotStarted_thenCommandRejected(Session session) {
            session.firstPlayer().markTile(0, 0);
            assertThat(session.firstPlayer())
                .receivedEvents(
                    new CommandRejected(
                        session.id(),
                        session.firstPlayer().id(),
                        new MarkTileCommand(session.id(), session.firstPlayer().id(), 0, 0),
                        "Session is not started"
                    )
                );
            assertThat(session.secondPlayer()).receivedNoEvents();
        }

        @Test
        void givenAnotherPlayerTurn_thenCommandRejected(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            session.secondPlayer().markTile(0, 0);
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted()
                                   .withTurnStarted(session.firstPlayer().id());
            assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
            assertThat(session.secondPlayer())
                .receivedEvents(
                    eventBuilder.withCommandRejected(
                        new MarkTileCommand(session.id(), session.secondPlayer().id(), 0, 0),
                        "Player is not currently active"
                    )
                );
        }

        @Test
        void givenPlayerWin_thenSessionEnded(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            session.firstPlayer().markTile(0, 0);
            session.secondPlayer().markTile(1, 0);
            session.firstPlayer().markTile(0, 1);
            session.secondPlayer().markTile(1, 1);
            session.firstPlayer().markTile(0, 2);
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted()
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 0, 0)
                                   .withTurnStarted(session.secondPlayer().id())
                                   .withTileMarked(session.secondPlayer().id(), 1, 0)
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 0, 1)
                                   .withTurnStarted(session.secondPlayer().id())
                                   .withTileMarked(session.secondPlayer().id(), 1, 1)
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 0, 2)
                                   .withSessionEnded(session.firstPlayer().id());
            assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
            assertThat(session.secondPlayer()).receivedEvents(eventBuilder);
        }

        @Test
        void givenSessionEnded_thenExceptionThrown(Session session) {
            var secondPlayer = session.secondPlayer();
            session.firstPlayer().submitReadiness();
            secondPlayer.submitReadiness();
            session.firstPlayer().markTile(0, 0);
            secondPlayer.markTile(1, 0);
            session.firstPlayer().markTile(0, 1);
            secondPlayer.markTile(1, 1);
            session.firstPlayer().markTile(0, 2);
            assertThatThrownBy(() -> secondPlayer.markTile(0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
