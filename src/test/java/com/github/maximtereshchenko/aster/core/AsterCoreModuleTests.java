package com.github.maximtereshchenko.aster.core;

import com.github.maximtereshchenko.aster.core.api.command.MarkTileCommand;
import com.github.maximtereshchenko.aster.core.api.event.CommandRejectedEvent;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionFactory;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static com.github.maximtereshchenko.aster.core.MoreAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(AsterCoreExtension.class)
final class AsterCoreModuleTests {

    private ConditionFactory await() {
        return Awaitility.await().atMost(1, TimeUnit.SECONDS);
    }

    @Nested
    class ExceptionalTests {

        @Test
        void givenSessionEnded_whenSendCommand_thenExceptionThrown(Session session) {
            var firstPlayer = session.firstPlayer();
            firstPlayer.submitReadiness();
            session.secondPlayer().submitReadiness();
            firstPlayer.markTile(0, 0);
            session.secondPlayer().markTile(1, 0);
            firstPlayer.markTile(0, 1);
            session.secondPlayer().markTile(1, 1);
            firstPlayer.markTile(0, 2);
            await().untilAsserted(
                () -> assertThatThrownBy(firstPlayer::connect)
                          .isInstanceOf(IllegalArgumentException.class)
            );
        }

        @Test
        void givenGuardRejectsCommand_thenCommandRejected(Session session, FakeGuard guard) {
            guard.reject(MarkTileCommand.class);
            session.firstPlayer().markTile(0, 0);
            await().untilAsserted(() -> {
                assertThat(session.firstPlayer())
                    .receivedEvents(
                        new CommandRejectedEvent(
                            new MarkTileCommand(session.id(), session.firstPlayer().id(), 0, 0),
                            ""
                        )
                    );
                assertThat(session.secondPlayer()).receivedNoEvents();
            });
        }
    }

    @Nested
    class SubmitReadinessCommandTests {

        @Test
        void givenSinglePlayerReady_thenSessionNotStarted(Session session) {
            session.firstPlayer().submitReadiness();
            await().atLeast(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    assertThat(session.firstPlayer()).receivedNoEvents();
                    assertThat(session.secondPlayer()).receivedNoEvents();
                });
        }

        @Test
        void givenBothPlayersReady_thenSessionStarted(Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted()
                                   .withTurnStarted(session.firstPlayer().id());
            await().untilAsserted(() -> {
                assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
                assertThat(session.secondPlayer()).receivedEvents(eventBuilder);
            });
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
            await().untilAsserted(() -> {
                assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
                assertThat(session.secondPlayer()).receivedEvents(eventBuilder);
            });
        }

        @ParameterizedTest
        @MethodSource("winConditions")
        void givenPlayerWin_thenSessionEnded(List<List<Integer>> tiles, Session session) {
            session.firstPlayer().submitReadiness();
            session.secondPlayer().submitReadiness();
            var eventBuilder = eventBuilder(tiles, session);
            await().untilAsserted(() -> {
                assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
                assertThat(session.secondPlayer()).receivedEvents(eventBuilder);
            });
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
            await().untilAsserted(() -> {
                assertThat(session.firstPlayer()).receivedEvents(eventBuilder);
                assertThat(session.secondPlayer()).receivedEvents(eventBuilder);
            });
        }

        private EventBuilder eventBuilder(List<List<Integer>> tiles, Session session) {
            var eventBuilder = new EventBuilder(session.id())
                                   .withSessionStarted();
            for (var i = 0; i < tiles.size(); i += 2) {
                eventBuilder = markTile(session.firstPlayer(), eventBuilder, tiles.get(i));
                if (i + 1 < tiles.size()) {
                    eventBuilder = markTile(session.secondPlayer(), eventBuilder, tiles.get(i + 1));
                }
            }
            eventBuilder = eventBuilder.withSessionEnded(session.firstPlayer().id());
            return eventBuilder;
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
