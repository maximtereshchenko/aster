package com.github.maximtereshchenko.aster.core;

import com.github.maximtereshchenko.aster.core.api.event.AsterEvent;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;

final class PlayerAssertions extends AbstractAssert<PlayerAssertions, Player> {

    PlayerAssertions(Player player) {
        super(player, PlayerAssertions.class);
    }

    PlayerAssertions receivedEvents(EventBuilder eventBuilder) {
        receivedEvents(eventBuilder.build(actual().id()));
        return myself;
    }

    void receivedEvents(AsterEvent... events) {
        Assertions.assertThat(actual().events()).containsExactly(events);
    }

    void receivedNoEvents() {
        Assertions.assertThat(actual().events()).isEmpty();
    }

    void isDisconnected() {
        Assertions.assertThat(actual().isConnectionClosed()).isTrue();
    }
}
