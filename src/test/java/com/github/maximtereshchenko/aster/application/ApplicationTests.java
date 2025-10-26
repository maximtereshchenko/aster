package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.FakeAsterCoreModule;
import com.github.maximtereshchenko.aster.Identifiers;
import com.github.maximtereshchenko.aster.core.api.command.SubmitReadinessCommand;
import com.github.maximtereshchenko.aster.core.api.event.CommandRejectedEvent;
import com.github.maximtereshchenko.aster.core.api.event.SessionEndedEvent;
import com.github.maximtereshchenko.aster.core.api.event.SessionStartedEvent;
import com.github.maximtereshchenko.aster.core.generated.*;
import io.helidon.webclient.websocket.WsClient;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpRoute;
import io.helidon.webserver.websocket.WsRouting;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.time.Duration;

import static com.github.maximtereshchenko.aster.Waiting.waitUntilAsserted;
import static org.assertj.core.api.Assertions.assertThat;

@ServerTest
@Execution(ExecutionMode.SAME_THREAD)
@ExtendWith(WebsocketExtension.class)
final class ApplicationTests {

    private static final FakeAsterQueueModule QUEUE_MODULE = new FakeAsterQueueModule();
    private static final FakeAsterCoreModule CORE_MODULE = new FakeAsterCoreModule();

    @SetUpRoute
    static void routing(WsRouting.Builder builder) {
        new RoutingConfiguration(QUEUE_MODULE, CORE_MODULE).apply(builder);
    }

    @BeforeEach
    void cleanUp() {
        QUEUE_MODULE.clear();
        CORE_MODULE.clear();
    }

    @Test
    void givenPlayerQueues_thenPlayerQueued(QueuingPlayer player, WsClient client) {
        client.connect("/queue", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        player.queue();
        waitUntilAsserted(() -> assertThat(QUEUE_MODULE.queue()).containsExactly(player.id()));
    }

    @Test
    void givenPlayerDisconnects_thenPlayerDequeued(QueuingPlayer player, WsClient client) {
        client.connect("/queue", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        player.queue();
        player.dequeue();
        waitUntilAsserted(Duration.ofMillis(100), () -> assertThat(QUEUE_MODULE.queue()).isEmpty());
    }

    @Test
    void givenSessionCreated_thenPlayerReceivedSessionId(
        QueuingPlayer player,
        Identifiers identifiers,
        WsClient client
    ) {
        client.connect("/queue", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        player.queue();
        waitUntilAsserted(() -> assertThat(QUEUE_MODULE.queue()).containsExactly(player.id()));
        var sessionId = identifiers.next();
        QUEUE_MODULE.sendSessionId(sessionId);
        waitUntilAsserted(() -> {
            assertThat(player.isConnected()).isFalse();
            assertThat(player.sessionId()).isEqualTo(sessionId);
        });
    }

    @Test
    void givenSession_thenPlayerCommandReceived(
        SessionPlayer player,
        Identifiers identifiers,
        WsClient client
    ) {
        client.connect("/session", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        player.sendConnectCommand(identifiers.next());
        waitUntilAsserted(() -> assertThat(CORE_MODULE.players()).containsExactly(player.id()));
        var opponentId = identifiers.next();
        CORE_MODULE.sendEvent(player.id(), new SessionStartedEvent(opponentId));
        waitUntilAsserted(
            () -> assertThat(player.event())
                      .isEqualTo(
                          EventResponse.newBuilder()
                              .setSessionStartedEvent(
                                  SessionStartedEventResponse.newBuilder()
                                      .setOpponentId(opponentId.toString())
                                      .build()
                              )
                              .build()
                      )
        );
    }

    @Test
    void givenNoWinner_thenSessionEndedEventWithoutWinner(
        SessionPlayer player,
        Identifiers identifiers,
        WsClient client
    ) {
        client.connect("/session", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        player.sendConnectCommand(identifiers.next());
        waitUntilAsserted(() -> assertThat(CORE_MODULE.players()).containsExactly(player.id()));
        CORE_MODULE.sendEvent(player.id(), new SessionEndedEvent());
        waitUntilAsserted(
            () -> assertThat(player.event())
                      .isEqualTo(
                          EventResponse.newBuilder()
                              .setSessionEndedEvent(
                                  SessionEndedEventResponse.newBuilder()
                                      .build()
                              )
                              .build()
                      )
        );
    }

    @Test
    void givenSessionEnded_thenConnectionClosed(
        SessionPlayer player,
        Identifiers identifiers,
        WsClient client
    ) {
        client.connect("/session", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        player.sendConnectCommand(identifiers.next());
        waitUntilAsserted(() -> assertThat(CORE_MODULE.players()).containsExactly(player.id()));
        CORE_MODULE.disconnectPlayers();
        waitUntilAsserted(() -> assertThat(player.isConnected()).isFalse());
    }

    @Test
    void givenCommandRejected_thenCommandRejectedEventContainsCommand(
        SessionPlayer player,
        Identifiers identifiers,
        WsClient client
    ) {
        client.connect("/session", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        var sessionId = identifiers.next();
        player.sendConnectCommand(sessionId);
        waitUntilAsserted(() -> assertThat(CORE_MODULE.players()).containsExactly(player.id()));
        CORE_MODULE.sendEvent(
            player.id(),
            new CommandRejectedEvent(new SubmitReadinessCommand(sessionId, player.id()), "reason")
        );
        waitUntilAsserted(
            () -> assertThat(player.event())
                      .isEqualTo(
                          EventResponse.newBuilder()
                              .setCommandRejectedEvent(
                                  CommandRejectedEventResponse.newBuilder()
                                      .setCommandRequest(
                                          CommandRequest.newBuilder()
                                              .setSubmitReadinessCommand(
                                                  SubmitReadinessCommandRequest.newBuilder()
                                                      .setSessionId(sessionId.toString())
                                                      .setPlayerId(player.id().toString())
                                                      .build()
                                              )
                                              .build()
                                      )
                                      .setReason("reason")
                                      .build()
                              )
                              .build()
                      )
        );
    }
}
