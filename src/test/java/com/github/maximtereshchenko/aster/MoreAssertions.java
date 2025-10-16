package com.github.maximtereshchenko.aster;

import org.assertj.core.api.Assertions;

final class MoreAssertions extends Assertions {

    static PlayerAssertions assertThat(Player player) {
        return new PlayerAssertions(player);
    }
}
