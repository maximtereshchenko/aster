package com.github.maximtereshchenko.aster.domain;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

final class MarkedTiles {

    private final Set<MarkedTile> all;

    private MarkedTiles(Set<MarkedTile> all) {
        this.all = all;
    }

    MarkedTiles() {
        this(Set.of());
    }

    MarkedTiles with(MarkedTile markedTile) {
        var copy = new HashSet<>(all);
        copy.add(markedTile);
        return new MarkedTiles(copy);
    }

    Optional<UUID> winnerId() {
        return winnerIdFromRow(0)
                   .or(() -> winnerIdFromRow(1))
                   .or(() -> winnerIdFromRow(2))
                   .or(() -> winnerIdFromColumn(0))
                   .or(() -> winnerIdFromColumn(1))
                   .or(() -> winnerIdFromColumn(2))
                   .or(() -> winnerIdFromDiagonal(tile -> tile.row() == tile.column()))
                   .or(() -> winnerIdFromDiagonal(tile -> tile.row() + tile.column() == 3));
    }

    Optional<UUID> winnerIdFromRow(int row) {
        var fromRow = all.stream()
                          .filter(tile -> tile.row() == row)
                          .collect(Collectors.toSet());
        if (fromRow.size() != 3) {
            return Optional.empty();
        }
        var playerIds = fromRow.stream()
                            .map(MarkedTile::playerId)
                            .collect(Collectors.toSet());
        if (playerIds.size() != 1) {
            return Optional.empty();
        }
        return Optional.of(playerIds.iterator().next());
    }

    Optional<UUID> winnerIdFromColumn(int column) {
        var fromColumn = all.stream()
                             .filter(tile -> tile.column() == column)
                             .collect(Collectors.toSet());
        if (fromColumn.size() != 3) {
            return Optional.empty();
        }
        var playerIds = fromColumn.stream()
                            .map(MarkedTile::playerId)
                            .collect(Collectors.toSet());
        if (playerIds.size() != 1) {
            return Optional.empty();
        }
        return Optional.of(playerIds.iterator().next());
    }

    Optional<UUID> winnerIdFromDiagonal(Predicate<MarkedTile> predicate) {
        var fromDiagonal = all.stream()
                               .filter(predicate)
                               .collect(Collectors.toSet());
        if (fromDiagonal.size() != 3) {
            return Optional.empty();
        }
        var playerIds = fromDiagonal.stream()
                            .map(MarkedTile::playerId)
                            .collect(Collectors.toSet());
        if (playerIds.size() != 1) {
            return Optional.empty();
        }
        return Optional.of(playerIds.iterator().next());
    }
}
