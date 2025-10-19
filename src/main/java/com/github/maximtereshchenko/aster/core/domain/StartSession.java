package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.state.Player;
import com.github.maximtereshchenko.aster.core.api.state.PlayerStatus;
import com.github.maximtereshchenko.aster.core.api.state.SessionState;
import com.github.maximtereshchenko.aster.core.api.state.SessionStatus;

import java.util.UUID;
import java.util.function.Consumer;

final class StartSession implements Effect {

    @Override
    public SessionState state(Trigger trigger, SessionState state, Consumer<Trigger> publisher) {
        if (trigger instanceof PlayerReady && state.allPlayersReady()) {
            var first = state.players().getFirst().id();
            publisher.accept(new SessionStarted());
            publisher.accept(new TurnStarted(first));
            return state.withPlayers(player -> firstActivePlayer(player, first))
                       .withStatus(SessionStatus.ACTIVE);
        }
        return state;
    }

    private Player firstActivePlayer(Player player, UUID first) {
        if (player.id().equals(first)) {
            return player.withStatus(PlayerStatus.ACTIVE);
        }
        return player.withStatus(PlayerStatus.NON_ACTIVE);
    }
}
