package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.state.MarkedTile;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;
import com.github.maximtereshchenko.aster.core.api.state.SessionStatus;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

final class WinCondition implements Effect {

    @Override
    public SessionState state(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (!(trigger instanceof TileMarked tileMarked)) {
            return state;
        }
        if (isWinner(state, tileMarked.playerId())) {
            publisher.accept(new SessionEnded(tileMarked.playerId()));
            return state.withStatus(SessionStatus.ENDED);
        }
        if (state.markedTiles().size() == 9) {
            publisher.accept(new SessionEnded());
            return state.withStatus(SessionStatus.ENDED);
        }
        return state;
    }

    private boolean isWinner(SessionState state, UUID playerId) {
        return anyGroupMarked(state, MarkedTile::row, playerId) ||
                   anyGroupMarked(state, MarkedTile::column, playerId) ||
                   allMarked(
                       state.tilesFiltered(markedTile -> markedTile.row() == markedTile.column()),
                       playerId
                   ) ||
                   allMarked(
                       state.tilesFiltered(
                           markedTile -> markedTile.row() + markedTile.column() == 2
                       ),
                       playerId
                   );
    }

    private boolean anyGroupMarked(
        SessionState state,
        ToIntFunction<MarkedTile> function,
        UUID playerId
    ) {
        return state.tilesGroupedBy(function)
                   .stream()
                   .anyMatch(group -> allMarked(group, playerId));
    }

    private boolean allMarked(List<UUID> tiles, UUID playerId) {
        return tiles.stream()
                   .filter(playerId::equals)
                   .count() == 3;
    }
}
