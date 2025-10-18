package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.command.MarkTileCommand;
import com.github.maximtereshchenko.aster.api.state.MarkedTile;
import com.github.maximtereshchenko.aster.api.state.SessionState;

import java.util.function.Consumer;

final class MarkTile implements Effect {

    @Override
    public SessionState state(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (trigger instanceof CommandApproved(var command) &&
                command instanceof MarkTileCommand markTileCommand) {
            publisher.accept(new TileMarked(markTileCommand));
            return state.withTile(
                new MarkedTile(
                    markTileCommand.row(),
                    markTileCommand.column(),
                    markTileCommand.playerId()
                )
            );
        }
        return state;
    }
}
