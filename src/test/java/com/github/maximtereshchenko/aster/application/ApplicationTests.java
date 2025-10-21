package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.Identifiers;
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

    @SetUpRoute
    static void routing(WsRouting.Builder builder) {
        new RoutingConfiguration(QUEUE_MODULE).apply(builder);
    }

    @BeforeEach
    void cleanUp() {
        QUEUE_MODULE.clear();
    }

    @Test
    void givenPlayerQueues_thenPlayerQueued(Player player, WsClient client) {
        client.connect("/queue", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        player.queue();
        waitUntilAsserted(() -> assertThat(QUEUE_MODULE.queue()).containsExactly(player.id()));
    }

    @Test
    void givenPlayerDisconnects_thenPlayerDequeued(Player player, WsClient client) {
        client.connect("/queue", player);
        waitUntilAsserted(() -> assertThat(player.isConnected()).isTrue());
        player.queue();
        player.dequeue();
        waitUntilAsserted(Duration.ofMillis(100), () -> assertThat(QUEUE_MODULE.queue()).isEmpty());
    }

    @Test
    void givenSessionCreated_thenPlayerReceivedSessionId(
        Player player,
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
}
