package com.example.project.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class ProfilePerformanceMetricsService {

    private final Timer createProfileTimer;
    private final Timer updateProfileTimer;
    private final Timer getProfileTimer;

    public ProfilePerformanceMetricsService(MeterRegistry registry) {
        createProfileTimer = registry.timer("profile.create.duration");
        updateProfileTimer = registry.timer("profile.update.duration");
        getProfileTimer    = registry.timer("profile.get.duration");
    }

    public Timer createProfileTimer() { return createProfileTimer; }
    public Timer updateProfileTimer() { return updateProfileTimer; }
    public Timer getProfileTimer()    { return getProfileTimer; }
}