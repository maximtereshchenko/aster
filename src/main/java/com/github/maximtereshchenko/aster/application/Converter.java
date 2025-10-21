package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.command.*;
import com.github.maximtereshchenko.aster.core.api.event.*;
import com.github.maximtereshchenko.aster.core.generated.*;
import org.mapstruct.Mapper;

import java.util.Optional;
import java.util.UUID;

@Mapper
abstract class Converter {

    final AsterCommand asterCommand(CommandRequest request, Connection connection) {
        return switch (request.getPayloadCase()) {
            case CONNECTCOMMAND -> connectCommand(request.getConnectCommand(), connection);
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
        Connection connection
    );

    abstract SubmitReadinessCommand submitReadinessCommand(SubmitReadinessCommandRequest request);

    abstract MarkTileCommand markTileCommand(MarkTileCommandRequest request);

    abstract CommandRejectedEventResponse commandRejectedEventResponse(CommandRejectedEvent event);

    abstract SessionEndedEventResponse sessionEndedEventResponse(SessionEndedEvent event);

    abstract SessionStartedEventResponse sessionStartedEventResponse(SessionStartedEvent event);

    abstract TileMarkedEventResponse tileMarkedEventResponse(TileMarkedEvent event);

    abstract TurnStartedEventResponse turnStartedEventResponse(TurnStartedEvent event);
}
