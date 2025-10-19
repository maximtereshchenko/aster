package com.github.maximtereshchenko.aster.core.domain;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;

record CommandApproved(AsterCommand asterCommand) implements Trigger {}
