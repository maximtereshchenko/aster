package com.github.maximtereshchenko.aster.core;

import org.assertj.core.api.AbstractAssert;

import static com.github.maximtereshchenko.aster.core.MoreAssertions.assertThat;

final class SessionAssertions extends AbstractAssert<SessionAssertions, Session> {

    SessionAssertions(Session session) {
        super(session, SessionAssertions.class);
    }

    SessionAssertions sentEvents(EventBuilder eventBuilder) {
        var firstPlayer = actual().firstPlayer();
        var secondPlayer = actual().secondPlayer();
        assertThat(firstPlayer).receivedEvents(eventBuilder.build(secondPlayer.id()));
        assertThat(secondPlayer).receivedEvents(eventBuilder.build(firstPlayer.id()));
        return myself;
    }

    void sentNoEvents() {
        assertThat(actual().firstPlayer()).receivedNoEvents();
        assertThat(actual().secondPlayer()).receivedNoEvents();
    }

    void hasDisconnectedPlayers() {
        assertThat(actual().firstPlayer()).isDisconnected();
        assertThat(actual().secondPlayer()).isDisconnected();
    }
}
