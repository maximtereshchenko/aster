package com.github.maximtereshchenko.aster.core.api.command;

import com.github.maximtereshchenko.aster.core.api.event.AsterEvent;

import java.util.function.Consumer;

public interface Connection extends Consumer<AsterEvent> {

    void close();
}
