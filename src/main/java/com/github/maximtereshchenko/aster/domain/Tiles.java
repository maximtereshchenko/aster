package com.github.maximtereshchenko.aster.domain;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class Tiles {

    private final Set<MarkedTile> markedTiles;

    private Tiles(Set<MarkedTile> markedTiles) {
        this.markedTiles = markedTiles;
    }

    Tiles() {
        this(Set.of());
    }

    Tiles with(MarkedTile markedTile) {
        var copy = new HashSet<>(markedTiles);
        copy.add(markedTile);
        return new Tiles(copy);
    }

    Optional<UUID> winnerId() {
        return Stream.<Stream<Predicate<MarkedTile>>>of(
                indexed(MarkedTile::row),
                indexed(MarkedTile::column),
                Stream.of(
                    tile -> tile.row() == tile.column(),
                    tile -> tile.row() + tile.column() == 2
                )
            )
                   .flatMap(Function.identity())
                   .map(this::winnerId)
                   .flatMap(Optional::stream)
                   .findAny();
    }

    Optional<UUID> winnerId(Predicate<MarkedTile> predicate) {
        var selected = markedTiles.stream()
                           .filter(predicate)
                           .collect(Collectors.toSet());
        if (selected.size() != 3) {
            return Optional.empty();
        }
        var playerIds = selected.stream()
                            .map(MarkedTile::playerId)
                            .collect(Collectors.toSet());
        if (playerIds.size() != 1) {
            return Optional.empty();
        }
        return Optional.of(playerIds.iterator().next());
    }

    boolean hasFreeTiles() {
        return markedTiles.size() != 9;
    }

    private Stream<Predicate<MarkedTile>> indexed(ToIntFunction<MarkedTile> function) {
        return IntStream.range(0, 3)
                   .mapToObj(index -> tile -> function.applyAsInt(tile) == index);
    }
}
