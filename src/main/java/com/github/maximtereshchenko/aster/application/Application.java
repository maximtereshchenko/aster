package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.core.domain.AsterCoreFacade;
import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;
import com.github.maximtereshchenko.aster.queue.domain.AsterQueueFacade;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.websocket.WsRouting;
import org.graalvm.polyglot.Source;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

final class Application {

    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public static void main(String[] args) throws IOException {
        new Application().start();
    }

    void start() throws IOException {
        var asterCoreModule = new AsterCoreFacade(
            JavaScriptGuard.from(
                Source.newBuilder(
                        "js",
                        Paths.get("command-validation", "sync-approval.js")
                            .toUri()
                            .toURL()
                    )
                    .build(),
                new JavaScriptConverterImpl()
            ),
            throwable -> LOGGER.error("Unexpected error in session", throwable)
        );
        var asterQueueModule = new AsterQueueFacade(asterCoreModule);
        startServer(routing(asterQueueModule, asterCoreModule));
        scheduleCreateSessions(asterQueueModule);
    }

    private WsRouting.Builder routing(
        AsterQueueModule asterQueueModule,
        AsterCoreModule asterCoreModule
    ) {
        var routing = WsRouting.builder();
        new RoutingConfiguration(asterQueueModule, asterCoreModule).apply(routing);
        return routing;
    }

    private void startServer(WsRouting.Builder routing) {
        WebServer.builder()
            .port(8080)
            .addRouting(routing)
            .build()
            .start();
    }

    private void scheduleCreateSessions(AsterQueueModule asterQueueModule) {
        scheduler.scheduleAtFixedRate(
            asterQueueModule::createSessions,
            0,
            5,
            TimeUnit.SECONDS
        );
    }
}
