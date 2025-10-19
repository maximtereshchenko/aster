package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;

record CommandRejected(AsterCommand asterCommand, String reason) implements Trigger {}
