package com.github.maximtereshchenko.aster.core.api.port;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public record SessionStateProjection(
    SessionStatus status,
    Optional<UUID> activePlayerId,
    Set<MarkedTileProjection> markedTiles
) {}
