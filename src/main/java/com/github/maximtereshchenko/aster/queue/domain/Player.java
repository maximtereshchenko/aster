package com.github.maximtereshchenko.aster.queue.domain;

import java.util.UUID;
import java.util.function.Consumer;

record Player(UUID id, Consumer<UUID> sessionIdConsumer) {}
