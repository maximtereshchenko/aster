package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.command.AsterCommand;

record CommandApproved(AsterCommand asterCommand) implements Trigger {}
