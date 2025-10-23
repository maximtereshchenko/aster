package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.command.ConnectCommand;
import com.github.maximtereshchenko.aster.core.api.command.MarkTileCommand;
import com.github.maximtereshchenko.aster.core.api.command.SubmitReadinessCommand;
import com.github.maximtereshchenko.aster.core.api.port.SessionStateProjection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Optional;
import java.util.UUID;

@Mapper
abstract class JavaScriptConverter {

    final JavaScriptCommand javaScriptCommand(AsterCommand asterCommand) {
        return switch (asterCommand) {
            case ConnectCommand connectCommand -> javaScriptCommand(connectCommand);
            case MarkTileCommand markTileCommand -> javaScriptCommand(markTileCommand);
            case SubmitReadinessCommand submitReadinessCommand ->
                javaScriptCommand(submitReadinessCommand);
        };
    }

    final String type(AsterCommand asterCommand) {
        return asterCommand.getClass().getSimpleName();
    }

    final String activePlayerId(Optional<UUID> activePlayerId) {
        return activePlayerId.map(UUID::toString).orElse(null);
    }

    @Mapping(source = ".", target = "type")
    abstract JavaScriptCommand javaScriptCommand(ConnectCommand connectCommand);

    @Mapping(source = ".", target = "type")
    abstract JavaScriptCommand javaScriptCommand(MarkTileCommand markTileCommand);

    @Mapping(source = ".", target = "type")
    abstract JavaScriptCommand javaScriptCommand(SubmitReadinessCommand submitReadinessCommand);

    abstract JavaScriptState javaScriptState(SessionStateProjection sessionStateProjection);
}
