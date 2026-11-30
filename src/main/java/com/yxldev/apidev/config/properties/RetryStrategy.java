package com.yxldev.apidev.config.properties;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Duration;

@AllArgsConstructor
@Getter
public class RetryStrategy {

    private final int maxAttempt;
    private final double jitterFactor;
    private final Duration minInterval;

    /**
     *  The read timeout (after connected)
     */
    private final Duration timeout;
}
