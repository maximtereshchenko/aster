package com.github.maximtereshchenko.aster.core.api.state;

import java.util.UUID;

public record MarkedTile(int row, int column, UUID playerId) {}
