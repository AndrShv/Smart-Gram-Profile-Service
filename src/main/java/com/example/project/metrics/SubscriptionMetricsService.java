package com.example.project.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionMetricsService {

    private final Counter subscribed;
    private final Counter unsubscribed;
    private final Counter alreadySubscribed;

    public SubscriptionMetricsService(MeterRegistry registry) {
        subscribed = Counter.builder("subscription.subscribed.total")
                .description("Total subscribe actions")
                .register(registry);

        unsubscribed = Counter.builder("subscription.unsubscribed.total")
                .description("Total unsubscribe actions")
                .register(registry);

        alreadySubscribed = Counter.builder("subscription.already.subscribed.total")
                .description("Already subscribed attempts")
                .register(registry);
    }

    public void incrementSubscribed()        { subscribed.increment(); }
    public void incrementUnsubscribed()      { unsubscribed.increment(); }
    public void incrementAlreadySubscribed() { alreadySubscribed.increment(); }
}
