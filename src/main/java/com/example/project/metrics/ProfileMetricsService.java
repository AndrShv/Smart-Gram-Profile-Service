package com.example.project.metrics;


import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class ProfileMetricsService {

    private final Counter profileCreated;
    private final Counter profileUpdated;
    private final Counter profileDeleted;
    private final Counter profileAlreadyExisted;

    public ProfileMetricsService(MeterRegistry registry) {
        profileCreated = Counter.builder("profile.created.total")
                .description("Total profiles created")
                .register(registry);

        profileUpdated = Counter.builder("profile.updated.total")
                .description("Total profiles updated")
                .register(registry);

        profileDeleted = Counter.builder("profile.deleted.total")
                .description("Total profiles deleted")
                .register(registry);

        profileAlreadyExisted = Counter.builder("profile.already.existed.total")
                .description("Profile already existed attempts")
                .register(registry);
    }

    public void incrementCreated()       { profileCreated.increment(); }
    public void incrementUpdated()       { profileUpdated.increment(); }
    public void incrementDeleted()       { profileDeleted.increment(); }
    public void incrementAlreadyExisted(){ profileAlreadyExisted.increment(); }
}
