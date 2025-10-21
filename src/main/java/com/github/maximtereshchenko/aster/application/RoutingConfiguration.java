package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;
import io.helidon.webserver.websocket.WsRouting;

final class RoutingConfiguration {

    private final AsterQueueModule asterQueueModule;

    RoutingConfiguration(AsterQueueModule asterQueueModule) {
        this.asterQueueModule = asterQueueModule;
    }

    void apply(WsRouting.Builder builder) {
        builder.endpoint("/queue", new QueueListener(asterQueueModule));
    }
}
