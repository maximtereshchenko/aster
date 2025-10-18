package com.github.maximtereshchenko.aster.domain;

sealed interface Trigger
    permits CommandApproved,
                CommandRejected,
                PlayerReady,
                SessionEnded,
                SessionStarted,
                TileMarked,
                TurnStarted {}
