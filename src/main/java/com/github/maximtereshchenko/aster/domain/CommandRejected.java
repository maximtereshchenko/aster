package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.command.AsterCommand;

record CommandRejected(AsterCommand asterCommand, String reason) implements Trigger {}
