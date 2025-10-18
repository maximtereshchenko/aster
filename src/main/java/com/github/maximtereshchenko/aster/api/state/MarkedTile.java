package com.github.maximtereshchenko.aster.api.state;

import java.util.UUID;

public record MarkedTile(int row, int column, UUID playerId) {}
