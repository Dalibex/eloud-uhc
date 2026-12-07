package me.dalibex.UHC_DBasic.services;

/** Validated roulette timing, with every value clamped to a safe range. */
record RouletteTiming(int steps, long initialDelay, long finalDelay, long resultHold) {

    static final int DEFAULT_STEPS = 24;
    static final long DEFAULT_INITIAL_DELAY = 2L;
    static final long DEFAULT_FINAL_DELAY = 10L;
    static final long DEFAULT_RESULT_HOLD = 40L;
    static final int MAX_STEPS = 60;
    static final long MAX_DELAY_TICKS = 20L;
    static final long MAX_RESULT_HOLD_TICKS = 100L;

    static RouletteTiming defaults() {
        return new RouletteTiming(DEFAULT_STEPS, DEFAULT_INITIAL_DELAY,
                DEFAULT_FINAL_DELAY, DEFAULT_RESULT_HOLD);
    }

    static RouletteTiming of(int steps, long initialDelay, long finalDelay, long resultHold) {
        long initial = clamp(initialDelay, 1L, MAX_DELAY_TICKS);
        return new RouletteTiming(
                (int) clamp(steps, 1L, MAX_STEPS),
                initial,
                clamp(finalDelay, initial, MAX_DELAY_TICKS),
                clamp(resultHold, 0L, MAX_RESULT_HOLD_TICKS));
    }

    private static long clamp(long value, long minimum, long maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
