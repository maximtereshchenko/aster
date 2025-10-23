package com.github.maximtereshchenko.aster.core.api.port;

import java.util.UUID;

public record MarkedTileProjection(int row, int column, UUID playerId) {}
