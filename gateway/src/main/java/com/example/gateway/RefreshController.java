package com.example.gateway;

import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/actuator")
public class RefreshController {

    private final ApplicationEventPublisher publisher;

    public RefreshController(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @PostMapping("/refresh-routes")
    public String refreshRoutes() {
        publisher.publishEvent(new RefreshRoutesEvent(this));
        return "routes-refreshed";
    }
}
