package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;
import io.helidon.webserver.websocket.WsRouting;

final class RoutingConfiguration {

    private final AsterQueueModule asterQueueModule;
    private final AsterCoreModule asterCoreModule;

    RoutingConfiguration(AsterQueueModule asterQueueModule, AsterCoreModule asterCoreModule) {
        this.asterQueueModule = asterQueueModule;
        this.asterCoreModule = asterCoreModule;
    }

    void apply(WsRouting.Builder builder) {
        builder.endpoint("/queue", new QueueListener(asterQueueModule))
            .endpoint(
                "/session",
                new SessionListener(asterCoreModule, new ProtobufConverterImpl())
            );
    }
}
