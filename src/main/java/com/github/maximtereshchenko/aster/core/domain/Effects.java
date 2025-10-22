package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.state.SessionState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

final class Effects {

    private final List<Effect> registered = new ArrayList<>();

    SessionState state(Trigger event, SessionState state) {
        var current = state;
        var queue = new ArrayDeque<Trigger>();
        queue.add(event);
        while (!queue.isEmpty()) {
            var next = queue.remove();
            for (Effect effect : List.copyOf(registered)) {
                current = effect.state(next, current, queue::add);
            }
        }
        return current;
    }

    void register(Effect effect) {
        registered.add(effect);
    }
}
