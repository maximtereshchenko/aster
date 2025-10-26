package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.command.*;
import com.github.maximtereshchenko.aster.core.api.event.*;
import com.github.maximtereshchenko.aster.core.generated.*;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper
abstract class ProtobufConverter {

    final AsterCommand asterCommand(CommandRequest request, Connection connection) {
        return switch (request.getPayloadCase()) {
            case CONNECTCOMMAND -> connectCommand(request.getConnectCommand(), connection);
            case SUBMITREADINESSCOMMAND ->
                submitReadinessCommand(request.getSubmitReadinessCommand());
            case MARKTILECOMMAND -> markTileCommand(request.getMarkTileCommand());
            case PAYLOAD_NOT_SET -> throw new IllegalArgumentException();
        };
    }

    final CommandRequest commandRequest(AsterCommand asterCommand) {
        var commandRequest = CommandRequest.newBuilder();
        switch (asterCommand) {
            case ConnectCommand connectCommand ->
                commandRequest.setConnectCommand(connectCommandRequest(connectCommand));
            case MarkTileCommand markTileCommand ->
                commandRequest.setMarkTileCommand(markTileCommandRequest(markTileCommand));
            case SubmitReadinessCommand submitReadinessCommand ->
                commandRequest.setSubmitReadinessCommand(
                    submitReadinessCommandRequest(submitReadinessCommand)
                );
        }
        return commandRequest.build();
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

    @AfterMapping
    void winnerId(
        @MappingTarget SessionEndedEventResponse.Builder response,
        SessionEndedEvent event
    ) {
        event.winnerId().map(UUID::toString).ifPresent(response::setWinnerId);
    }

    abstract ConnectCommand connectCommand(
        ConnectCommandRequest request,
        Connection connection
    );

    abstract SubmitReadinessCommand submitReadinessCommand(SubmitReadinessCommandRequest request);

    abstract MarkTileCommand markTileCommand(MarkTileCommandRequest request);

    abstract ConnectCommandRequest connectCommandRequest(ConnectCommand connectCommand);

    abstract MarkTileCommandRequest markTileCommandRequest(MarkTileCommand markTileCommand);

    abstract SubmitReadinessCommandRequest submitReadinessCommandRequest(
        SubmitReadinessCommand submitReadinessCommand
    );

    @Mapping(source = "asterCommand", target = "commandRequest")
    abstract CommandRejectedEventResponse commandRejectedEventResponse(CommandRejectedEvent event);

    @Mapping(target = "winnerId", ignore = true)
    abstract SessionEndedEventResponse sessionEndedEventResponse(SessionEndedEvent event);

    abstract SessionStartedEventResponse sessionStartedEventResponse(SessionStartedEvent event);

    abstract TileMarkedEventResponse tileMarkedEventResponse(TileMarkedEvent event);

    abstract TurnStartedEventResponse turnStartedEventResponse(TurnStartedEvent event);
}
