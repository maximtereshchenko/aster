package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.MarkTileCommand;

import java.util.UUID;

record MarkedTile(UUID playerId, int row, int column) {

    MarkedTile(MarkTileCommand command) {
        this(command.playerId(), command.row(), command.column());
    }
}
