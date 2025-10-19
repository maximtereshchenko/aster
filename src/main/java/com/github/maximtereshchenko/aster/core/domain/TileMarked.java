package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.MarkTileCommand;

import java.util.UUID;

record TileMarked(int row, int column, UUID playerId) implements Trigger {

    TileMarked(MarkTileCommand command) {
        this(command.row(), command.column(), command.playerId());
    }
}
