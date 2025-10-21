package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.Identifiers;
import io.helidon.webclient.websocket.WsClient;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpRoute;
import io.helidon.webserver.websocket.WsRouting;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@ServerTest
@Execution(ExecutionMode.SAME_THREAD)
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
    void givenPlayerQueues_thenPlayerQueued(WsClient client) {
        var player = Player.connect(new Identifiers().next(), client);
        player.queue();
        await().untilAsserted(() -> assertThat(QUEUE_MODULE.queue()).containsExactly(player.id()));
    }

    @Test
    void givenPlayerDisconnects_thenPlayerDequeued(WsClient client) {
        var player = Player.connect(new Identifiers().next(), client);
        player.queue();
        player.dequeue();
        await().atLeast(100, TimeUnit.MILLISECONDS)
            .untilAsserted(() -> assertThat(QUEUE_MODULE.queue()).isEmpty());
    }

    @Test
    void givenSessionCreated_thenPlayerReceivedSessionId(WsClient client) {
        var identifiers = new Identifiers();
        var player = Player.connect(identifiers.next(), client);
        player.queue();
        await().until(() -> QUEUE_MODULE.queue().contains(player.id()));
        var sessionId = identifiers.next();
        QUEUE_MODULE.sendSessionId(sessionId);
        await().untilAsserted(() -> assertThat(player.sessionId()).isEqualTo(sessionId));
    }

    private ConditionFactory await() {
        return Awaitility.await().atMost(1, TimeUnit.SECONDS);
    }
}
