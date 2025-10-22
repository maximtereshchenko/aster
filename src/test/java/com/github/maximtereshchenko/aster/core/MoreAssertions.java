package com.github.maximtereshchenko.aster.core;

import org.assertj.core.api.Assertions;

final class MoreAssertions extends Assertions {

    static PlayerAssertions assertThat(Player player) {
        return new PlayerAssertions(player);
    }

    static SessionAssertions assertThat(Session session) {
        return new SessionAssertions(session);
    }
}
