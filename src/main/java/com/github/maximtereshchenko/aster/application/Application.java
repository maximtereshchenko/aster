package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.port.Approved;
import com.github.maximtereshchenko.aster.core.domain.AsterCoreFacade;
import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;
import com.github.maximtereshchenko.aster.queue.domain.AsterQueueFacade;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.websocket.WsRouting;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

final class Application {

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public static void main(String[] args) {
        new Application().start();
    }

    void start() {
        var asterQueueModule = asterQueueModule();
        startServer(routing(asterQueueModule));
        scheduleCreateSessions(asterQueueModule);
    }

    private AsterQueueFacade asterQueueModule() {
        return new AsterQueueFacade(
            new AsterCoreFacade(((asterCommand, state) -> new Approved()))
        );
    }

    private WsRouting.Builder routing(AsterQueueModule asterQueueModule) {
        var routing = WsRouting.builder();
        new RoutingConfiguration(asterQueueModule).apply(routing);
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
