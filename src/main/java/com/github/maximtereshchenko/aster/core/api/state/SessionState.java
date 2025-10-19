package com.github.maximtereshchenko.aster.core.api.state;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public record SessionState(
    List<Player> players,
    Set<MarkedTile> markedTiles,
    SessionStatus status
) {

    public SessionState {
        players = List.copyOf(players);
        markedTiles = Set.copyOf(markedTiles);
    }

    public SessionState(List<UUID> players) {
        this(
            players.stream()
                .map(Player::new)
                .toList(),
            Set.of(),
            SessionStatus.PENDING
        );
    }

    public SessionState withPlayers(UnaryOperator<Player> operator) {
        return new SessionState(
            players.stream()
                .map(operator)
                .toList(),
            markedTiles,
            status
        );
    }

    public SessionState withPlayerStatus(int index, PlayerStatus status) {
        return withPlayerStatus(players.get(index).id(), status);
    }

    public SessionState withPlayerStatus(UUID id, PlayerStatus status) {
        return withPlayers(player -> {
            if (player.id().equals(id)) {
                return player.withStatus(status);
            }
            return player;
        });
    }

    public SessionState withTile(MarkedTile markedTile) {
        var copy = new HashSet<>(markedTiles);
        copy.add(markedTile);
        return new SessionState(players, copy, status);
    }

    public SessionState withStatus(SessionStatus status) {
        return new SessionState(players, markedTiles, status);
    }

    public boolean allPlayersReady() {
        return players.stream()
                   .allMatch(player -> player.status() == PlayerStatus.READY);
    }

    public int activePlayerIndex() {
        for (var i = 0; i < players.size(); i++) {
            if (players.get(i).status() == PlayerStatus.ACTIVE) {
                return i;
            }
        }
        throw new IllegalStateException();
    }

    public Collection<List<UUID>> tilesGroupedBy(ToIntFunction<MarkedTile> function) {
        return markedTiles.stream()
                   .collect(
                       Collectors.groupingBy(
                           function::applyAsInt,
                           Collectors.mapping(MarkedTile::playerId, Collectors.toList())
                       )
                   )
                   .values();
    }

    public List<UUID> tilesFiltered(Predicate<MarkedTile> predicate) {
        return markedTiles.stream()
                   .filter(predicate)
                   .map(MarkedTile::playerId)
                   .toList();
    }
}
