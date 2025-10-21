package com.github.maximtereshchenko.aster.queue;

import com.github.maximtereshchenko.aster.FakeAsterCoreModule;
import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(AsterQueueExtension.class)
final class AsterQueueModuleTests {

    @Test
    void givenNoPlayers_thenNoSessions(
        AsterQueueModule module,
        FakeAsterCoreModule asterCoreModule
    ) {
        module.createSessions();
        assertThat(asterCoreModule.sessions()).isEmpty();
    }

    @Test
    void givenSinglePlayer_thenNoSessions(
        AsterQueueModule module,
        Player player,
        FakeAsterCoreModule asterCoreModule
    ) {
        player.queue(module);
        module.createSessions();
        assertThat(asterCoreModule.sessions()).isEmpty();
        assertThat(player.sessionId()).isEmpty();
    }

    @Test
    void givenTwoPlayers_thenSingleSession(
        AsterQueueModule module,
        Player first,
        Player second,
        FakeAsterCoreModule asterCoreModule
    ) {
        first.queue(module);
        second.queue(module);
        module.createSessions();
        assertThat(asterCoreModule.sessions()).hasSize(1);
        assertThat(first.sessionId()).isEqualTo(second.sessionId())
            .get()
            .isIn(asterCoreModule.sessions());
    }

    @Test
    void givenSessionCreated_thenPlayersRemovedFromQueue(
        AsterQueueModule module,
        Player first,
        Player second,
        FakeAsterCoreModule asterCoreModule
    ) {
        first.queue(module);
        second.queue(module);
        module.createSessions();
        module.createSessions();
        assertThat(asterCoreModule.sessions()).hasSize(1);
        assertThat(first.sessionId()).isEqualTo(second.sessionId())
            .get()
            .isIn(asterCoreModule.sessions());
    }

    @Test
    void givenThreePlayers_thenSingleSession(
        AsterQueueModule module,
        Player first,
        Player second,
        Player third,
        FakeAsterCoreModule asterCoreModule
    ) {
        first.queue(module);
        second.queue(module);
        third.queue(module);
        module.createSessions();
        assertThat(asterCoreModule.sessions()).hasSize(1);
        assertThat(first.sessionId()).isEqualTo(second.sessionId())
            .get()
            .isIn(asterCoreModule.sessions());
        assertThat(third.sessionId()).isEmpty();
    }

    @Test
    void givenFourPlayers_thenTwoSessions(
        AsterQueueModule module,
        Player first,
        Player second,
        Player third,
        Player fourth,
        FakeAsterCoreModule asterCoreModule
    ) {
        first.queue(module);
        second.queue(module);
        third.queue(module);
        fourth.queue(module);
        module.createSessions();
        assertThat(asterCoreModule.sessions()).hasSize(2);
        assertThat(first.sessionId()).isEqualTo(second.sessionId())
            .get()
            .isIn(asterCoreModule.sessions());
        assertThat(third.sessionId()).isEqualTo(fourth.sessionId())
            .get()
            .isIn(asterCoreModule.sessions());
    }

    @Test
    void givenPlayerDeque_thenPlayerRemoved(
        AsterQueueModule module,
        Player first,
        Player second,
        Player third,
        FakeAsterCoreModule asterCoreModule
    ) {
        first.queue(module);
        second.queue(module);
        third.queue(module);
        second.deque(module);
        module.createSessions();
        assertThat(asterCoreModule.sessions()).hasSize(1);
        assertThat(first.sessionId()).isEqualTo(third.sessionId())
            .get()
            .isIn(asterCoreModule.sessions());
    }
}
