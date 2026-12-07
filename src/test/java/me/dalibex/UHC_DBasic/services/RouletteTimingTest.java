package me.dalibex.UHC_DBasic.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RouletteTimingTest {

    @Test void valuesInsideLimitsAreKept() {
        assertEquals(new RouletteTiming(24, 2L, 10L, 40L), RouletteTiming.of(24, 2L, 10L, 40L));
    }

    @Test void valuesAboveMaximumAreClamped() {
        assertEquals(new RouletteTiming(60, 20L, 20L, 100L),
                RouletteTiming.of(500, 999L, 999L, 5000L));
    }

    @Test void valuesBelowMinimumAreClamped() {
        assertEquals(new RouletteTiming(1, 1L, 1L, 0L), RouletteTiming.of(-5, -3L, -1L, -9L));
    }

    @Test void finalDelayIsRaisedToInitialDelay() {
        assertEquals(new RouletteTiming(24, 8L, 8L, 40L), RouletteTiming.of(24, 8L, 3L, 40L));
    }

    @Test void defaultsMatchTheShippedConfig() {
        assertEquals(new RouletteTiming(24, 2L, 10L, 40L), RouletteTiming.defaults());
    }
}
