package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.state.PlayerStatus;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;
import com.github.maximtereshchenko.aster.core.api.state.SessionStatus;

import java.util.function.Consumer;

final class ChooseActivePlayer implements Effect {

    @Override
    public SessionState state(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (!(trigger instanceof TileMarked)) {
            return state;
        }
        if (state.status() != SessionStatus.ACTIVE) {
            return state;
        }
        var activePlayerIndex = state.activePlayerIndex();
        var nextActivePlayerId = state.players()
                                     .get(nextActivePlayerIndex(state, activePlayerIndex))
                                     .id();
        publisher.accept(new TurnStarted(nextActivePlayerId));
        return state.withPlayerStatus(activePlayerIndex, PlayerStatus.NON_ACTIVE)
                   .withPlayerStatus(nextActivePlayerId, PlayerStatus.ACTIVE);
    }

    private int nextActivePlayerIndex(SessionState state, int activePlayerIndex) {
        var index = activePlayerIndex + 1;
        if (index == state.players().size()) {
            return 0;
        }
        return index;
    }
}
