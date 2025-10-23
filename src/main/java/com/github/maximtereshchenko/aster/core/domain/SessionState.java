package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.port.MarkedTileProjection;
import com.github.maximtereshchenko.aster.core.api.port.SessionStateProjection;
import com.github.maximtereshchenko.aster.core.api.port.SessionStatus;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

record SessionState(
    SessionStatus status,
    List<Player> players,
    Set<MarkedTileProjection> markedTiles
) {

    SessionState {
        players = List.copyOf(players);
        markedTiles = Set.copyOf(markedTiles);
    }

    SessionState(List<UUID> players) {
        this(
            SessionStatus.PENDING, players.stream()
                                       .map(Player::new)
                                       .toList(),
            Set.of()
        );
    }

    SessionState withPlayers(UnaryOperator<Player> operator) {
        return new SessionState(
            status, players.stream()
                        .map(operator)
                        .toList(),
            markedTiles
        );
    }

    SessionState withNonActivePlayer(int index) {
        return withPlayerStatus(players.get(index).id(), PlayerStatus.NON_ACTIVE);
    }

    SessionState withPlayerStatus(UUID id, PlayerStatus status) {
        return withPlayers(player -> {
            if (player.id().equals(id)) {
                return player.withStatus(status);
            }
            return player;
        });
    }

    SessionState withTile(MarkedTileProjection markedTile) {
        var copy = new HashSet<>(markedTiles);
        copy.add(markedTile);
        return new SessionState(status, players, copy);
    }

    SessionState withStatus(SessionStatus status) {
        return new SessionState(status, players, markedTiles);
    }

    boolean allPlayersReady() {
        return players.stream()
                   .allMatch(player -> player.status() == PlayerStatus.READY);
    }

    int activePlayerIndex() {
        for (var i = 0; i < players.size(); i++) {
            if (players.get(i).status() == PlayerStatus.ACTIVE) {
                return i;
            }
        }
        return -1;
    }

    Collection<List<UUID>> tilesGroupedBy(ToIntFunction<MarkedTileProjection> function) {
        return markedTiles.stream()
                   .collect(
                       Collectors.groupingBy(
                           function::applyAsInt,
                           Collectors.mapping(MarkedTileProjection::playerId, Collectors.toList())
                       )
                   )
                   .values();
    }

    List<UUID> tilesFiltered(Predicate<MarkedTileProjection> predicate) {
        return markedTiles.stream()
                   .filter(predicate)
                   .map(MarkedTileProjection::playerId)
                   .toList();
    }

    SessionStateProjection projection() {
        return new SessionStateProjection(status, activePlayerId(), markedTiles);
    }

    private Optional<UUID> activePlayerId() {
        var index = activePlayerIndex();
        if (index == -1) {
            return Optional.empty();
        }
        return Optional.of(players.get(index).id());
    }
}
