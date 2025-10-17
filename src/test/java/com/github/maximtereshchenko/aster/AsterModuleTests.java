package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.CommandRejected;
import com.github.maximtereshchenko.aster.api.MarkTileCommand;
import com.github.maximtereshchenko.aster.api.SubmitReadinessCommand;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static com.github.maximtereshchenko.aster.MoreAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(AsterExtension.class)
final class AsterModuleTests {

    @Nested
    class SubscribeTests {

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
            assertThatThrownBy(firstPlayer::subscribe)
                .isInstanceOf(IllegalArgumentException.class);
        }
    }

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

        private static Stream<List<List<Integer>>> winConditions() {
            return Stream.of(
                rowWinCondition(0, 2),
                rowWinCondition(1, 0),
                rowWinCondition(2, 1),
                columnWinCondition(0, 2),
                columnWinCondition(1, 0),
                columnWinCondition(2, 1),
                List.of(
                    List.of(0, 0),
                    List.of(1, 0),
                    List.of(1, 1),
                    List.of(2, 1),
                    List.of(2, 2)
                ),
                List.of(
                    List.of(0, 2),
                    List.of(1, 0),
                    List.of(1, 1),
                    List.of(2, 1),
                    List.of(2, 0)
                )
            );
        }

        private static List<List<Integer>> rowWinCondition(
            int firstPlayerRow,
            int secondPlayerRow
        ) {
            return List.of(
                List.of(firstPlayerRow, 0),
                List.of(secondPlayerRow, 0),
                List.of(firstPlayerRow, 1),
                List.of(secondPlayerRow, 1),
                List.of(firstPlayerRow, 2)
            );
        }

        private static List<List<Integer>> columnWinCondition(
            int firstPlayerColumn,
            int secondPlayerColumn
        ) {
            return List.of(
                List.of(0, firstPlayerColumn),
                List.of(0, secondPlayerColumn),
                List.of(1, firstPlayerColumn),
                List.of(1, secondPlayerColumn),
                List.of(2, firstPlayerColumn)
            );
        }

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

        @ParameterizedTest
        @MethodSource("winConditions")
        void givenPlayerWin_thenSessionEnded(List<List<Integer>> tiles, Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted();
            for (var i = 0; i < tiles.size(); i += 2) {
                eventBuilder = markTile(session.firstPlayer(), eventBuilder, tiles.get(i));
                if (i + 1 < tiles.size()) {
                    eventBuilder = markTile(session.secondPlayer(), eventBuilder, tiles.get(i + 1));
                }
            }
            eventBuilder = eventBuilder.withSessionEnded(session.firstPlayer().id());
            assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
            assertThat(session.secondPlayer()).receivedEvents(eventBuilder);
        }

        @Test
        void givenDraw_thenSessionEnded(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            session.firstPlayer().markTile(0, 0);
            session.secondPlayer().markTile(0, 1);
            session.firstPlayer().markTile(0, 2);
            session.secondPlayer().markTile(2, 0);
            session.firstPlayer().markTile(1, 0);
            session.secondPlayer().markTile(1, 2);
            session.firstPlayer().markTile(1, 1);
            session.secondPlayer().markTile(2, 2);
            session.firstPlayer().markTile(2, 1);
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted()
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 0, 0)
                                   .withTurnStarted(session.secondPlayer().id())
                                   .withTileMarked(session.secondPlayer().id(), 0, 1)
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 0, 2)
                                   .withTurnStarted(session.secondPlayer().id())
                                   .withTileMarked(session.secondPlayer().id(), 2, 0)
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 1, 0)
                                   .withTurnStarted(session.secondPlayer().id())
                                   .withTileMarked(session.secondPlayer().id(), 1, 2)
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 1, 1)
                                   .withTurnStarted(session.secondPlayer().id())
                                   .withTileMarked(session.secondPlayer().id(), 2, 2)
                                   .withTurnStarted(session.firstPlayer().id())
                                   .withTileMarked(session.firstPlayer().id(), 2, 1)
                                   .withSessionEnded();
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

        private EventBuilder markTile(
            Player player,
            EventBuilder eventBuilder,
            List<Integer> tile
        ) {
            player.markTile(tile.getFirst(), tile.getLast());
            return eventBuilder.withTurnStarted(player.id())
                       .withTileMarked(
                           player.id(),
                           tile.getFirst(),
                           tile.getLast()
                       );
        }
    }
}
