package com.example.project.metrics;


import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class ProfileApiMetricsService {

    private final Counter createProfileRequests;
    private final Counter updateProfileRequests;
    private final Counter deleteProfileRequests;
    private final Counter getProfileRequests;
    private final Counter uploadAvatarRequests;

    public ProfileApiMetricsService(MeterRegistry registry) {
        createProfileRequests = registry.counter("profile.api.create.requests");
        updateProfileRequests = registry.counter("profile.api.update.requests");
        deleteProfileRequests = registry.counter("profile.api.delete.requests");
        getProfileRequests    = registry.counter("profile.api.get.requests");
        uploadAvatarRequests  = registry.counter("profile.api.avatar.upload.requests");
    }

    public void createRequest()      { createProfileRequests.increment(); }
    public void updateRequest()      { updateProfileRequests.increment(); }
    public void deleteRequest()      { deleteProfileRequests.increment(); }
    public void getRequest()         { getProfileRequests.increment(); }
    public void uploadAvatarRequest(){ uploadAvatarRequests.increment(); }
}