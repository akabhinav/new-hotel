package com.hotel.reservation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

@Configuration
@EnableRetry
public class RetryConfig {
    // Retry is enabled for handling OptimisticLockException
    // Configuration is done via @Retryable annotations in service methods
}
