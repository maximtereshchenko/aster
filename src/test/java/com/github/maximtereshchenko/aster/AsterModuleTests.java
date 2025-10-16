package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.SessionStarted;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(AsterExtension.class)
final class AsterModuleTests {

    @Test
    void givenSinglePlayerReady_thenSessionNotStarted(Session session) {
        session.firstPlayer().submitReadiness();
        assertThat(session.firstPlayer().events()).isEmpty();
        assertThat(session.secondPlayer().events()).isEmpty();
    }

    @Test
    void givenBothPlayersReady_thenSessionStarted(Session session) {
        session.firstPlayer().submitReadiness();
        session.secondPlayer().submitReadiness();
        assertThat(session.firstPlayer().events())
            .containsExactly(new SessionStarted(session.id(), session.firstPlayer().id()));
        assertThat(session.secondPlayer().events())
            .containsExactly(new SessionStarted(session.id(), session.secondPlayer().id()));
    }
}
