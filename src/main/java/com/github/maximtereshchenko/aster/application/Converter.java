package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.command.ConnectCommand;
import com.github.maximtereshchenko.aster.core.api.command.MarkTileCommand;
import com.github.maximtereshchenko.aster.core.api.command.SubmitReadinessCommand;
import com.github.maximtereshchenko.aster.core.api.event.*;
import com.github.maximtereshchenko.aster.core.generated.*;
import org.mapstruct.Mapper;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

@Mapper
abstract class Converter {

    final AsterCommand asterCommand(CommandRequest request, Consumer<AsterEvent> consumer) {
        return switch (request.getPayloadCase()) {
            case CONNECTCOMMAND -> connectCommand(request.getConnectCommand(), consumer);
            case SUBMITREADINESSCOMMAND ->
                submitReadinessCommand(request.getSubmitReadinessCommand());
            case MARKTILECOMMAND -> markTileCommand(request.getMarkTileCommand());
            case PAYLOAD_NOT_SET -> throw new IllegalArgumentException();
        };
    }

    final EventResponse eventResponse(AsterEvent asterEvent) {
        var eventResponse = EventResponse.newBuilder();
        switch (asterEvent) {
            case CommandRejectedEvent event ->
                eventResponse.setCommandRejectedEvent(commandRejectedEventResponse(event));
            case SessionEndedEvent event ->
                eventResponse.setSessionEndedEvent(sessionEndedEventResponse(event));
            case SessionStartedEvent event ->
                eventResponse.setSessionStartedEvent(sessionStartedEventResponse(event));
            case TileMarkedEvent event ->
                eventResponse.setTileMarkedEvent(tileMarkedEventResponse(event));
            case TurnStartedEvent event ->
                eventResponse.setTurnStartedEvent(turnStartedEventResponse(event));
        }
        return eventResponse.build();
    }

    final String string(Optional<UUID> optional) {
        return optional
                   .map(UUID::toString)
                   .orElse(null);
    }

    abstract ConnectCommand connectCommand(
        ConnectCommandRequest request,
        Consumer<AsterEvent> consumer
    );

    abstract SubmitReadinessCommand submitReadinessCommand(SubmitReadinessCommandRequest request);

    abstract MarkTileCommand markTileCommand(MarkTileCommandRequest request);

    abstract CommandRejectedEventResponse commandRejectedEventResponse(CommandRejectedEvent event);

    abstract SessionEndedEventResponse sessionEndedEventResponse(SessionEndedEvent event);

    abstract SessionStartedEventResponse sessionStartedEventResponse(SessionStartedEvent event);

    abstract TileMarkedEventResponse tileMarkedEventResponse(TileMarkedEvent event);

    abstract TurnStartedEventResponse turnStartedEventResponse(TurnStartedEvent event);
}
