package com.github.maximtereshchenko.aster.core;

import java.util.UUID;

record Session(UUID id, Player firstPlayer, Player secondPlayer) {}
