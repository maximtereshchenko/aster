package com.github.maximtereshchenko.aster.core.api.event;

import java.util.UUID;

public record TileMarkedEvent(UUID playerId, int row, int column) implements AsterEvent {}
