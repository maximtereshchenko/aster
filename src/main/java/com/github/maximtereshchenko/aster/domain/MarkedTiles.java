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
        return Stream.<Stream<Predicate<MarkedTile>>>of(
                indexed(MarkedTile::row),
                indexed(MarkedTile::column),
                Stream.of(
                    tile -> tile.row() == tile.column(),
                    tile -> tile.row() + tile.column() == 3
                )
            )
                   .flatMap(Function.identity())
                   .map(this::winnerId)
                   .flatMap(Optional::stream)
                   .findAny();
    }

    Optional<UUID> winnerId(Predicate<MarkedTile> predicate) {
        var selected = all.stream()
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

    private Stream<Predicate<MarkedTile>> indexed(ToIntFunction<MarkedTile> function) {
        return IntStream.range(0, 3)
                   .mapToObj(index -> tile -> function.applyAsInt(tile) == index);
    }
}
