package com.github.maximtereshchenko.aster.queue;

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
}
