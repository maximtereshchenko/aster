package com.github.maximtereshchenko.aster;

import java.util.UUID;

record Session(UUID id, Player firstPlayer, Player secondPlayer) {}
