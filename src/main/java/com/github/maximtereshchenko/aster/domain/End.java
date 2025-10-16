package com.github.maximtereshchenko.aster.domain;

import com.github.maximtereshchenko.aster.api.AsterEvent;

import java.util.LinkedHashSet;

record End(LinkedHashSet<AsterEvent> events) implements Transition {}
