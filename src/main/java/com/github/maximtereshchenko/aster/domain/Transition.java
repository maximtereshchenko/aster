package com.github.maximtereshchenko.aster.domain;

sealed interface Transition permits Continue, End {}
