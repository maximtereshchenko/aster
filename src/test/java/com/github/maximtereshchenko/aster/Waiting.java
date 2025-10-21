package com.github.maximtereshchenko.aster;

import org.awaitility.Awaitility;
import org.awaitility.core.ConditionFactory;
import org.awaitility.core.ThrowingRunnable;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

public final class Waiting {

    public static void waitUntil(Callable<Boolean> condition) {
        await(Duration.ZERO).until(condition);
    }

    public static void waitUntilAsserted(ThrowingRunnable assertion) {
        waitUntilAsserted(Duration.ZERO, assertion);
    }

    public static void waitUntilAsserted(Duration delay, ThrowingRunnable assertion) {
        await(delay).untilAsserted(assertion);
    }

    private static ConditionFactory await(Duration delay) {
        return Awaitility.await().atLeast(delay).atMost(1, TimeUnit.SECONDS);
    }
}
