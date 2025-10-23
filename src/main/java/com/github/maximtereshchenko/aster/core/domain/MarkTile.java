package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.MarkTileCommand;
import com.github.maximtereshchenko.aster.core.api.port.MarkedTileProjection;

import java.util.function.Consumer;

final class MarkTile implements Effect {

    @Override
    public SessionState state(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (trigger instanceof CommandApproved(var command) &&
                command instanceof MarkTileCommand markTileCommand) {
            publisher.accept(new TileMarked(markTileCommand));
            return state.withTile(
                new MarkedTileProjection(
                    markTileCommand.row(),
                    markTileCommand.column(),
                    markTileCommand.playerId()
                )
            );
        }
        return state;
    }
}
