package com.github.maximtereshchenko.aster.core.domain;

sealed interface Trigger
    permits CommandApproved,
                CommandRejected,
                PlayerReady,
                SessionEnded,
                SessionStarted,
                TileMarked,
                TurnStarted {}
