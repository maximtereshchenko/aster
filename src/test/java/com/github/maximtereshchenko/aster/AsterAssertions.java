package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.AsterEvent;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;

final class AsterAssertions extends AbstractAssert<AsterAssertions, Player> {

    private AsterAssertions(Player player) {
        super(player, AsterAssertions.class);
    }

    static AsterAssertions assertThat(Player player) {
        return new AsterAssertions(player);
    }

    void receivedEvents(EventBuilder eventBuilder) {
        receivedEvents(eventBuilder.build(actual().id()));
    }

    void receivedEvents(AsterEvent... events) {
        Assertions.assertThat(actual().events()).containsExactly(events);
    }

    void receivedNoEvents() {
        Assertions.assertThat(actual().events()).isEmpty();
    }
}
