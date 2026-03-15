package com.example.project.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class ProfileRabbitMetricsService {

    private final Counter messagesSent;

    public ProfileRabbitMetricsService(MeterRegistry registry) {
        messagesSent = registry.counter("profile.rabbit.messages.sent");
    }

    public void increment() { messagesSent.increment(); }
}