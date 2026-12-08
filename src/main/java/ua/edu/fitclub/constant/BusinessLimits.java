package ua.edu.fitclub.constant;

import java.time.Duration;

public final class BusinessLimits {
    public static final Duration ENROLLMENT_CUTOFF = Duration.ofHours(2);
    public static final int EXPRESSION_CACHE_SIZE = 256;

    private BusinessLimits() {}
}
