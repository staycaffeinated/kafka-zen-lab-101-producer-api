/*
 * Copyright 2026 [CopyrightOwner]
 */
package acme.labs.adapters.edge.in.rest;

import acme.labs.application.usecases.MessageDeliveryService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * This controller triggers the publishing of fake click events.
 */
@RestController
@RequestMapping("/publish")
@RequiredArgsConstructor
public class MessageDeliveryController {

    private final MessageDeliveryService messageDeliveryService;

    /*
     * The root path
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<@NonNull String> publish() {
        messageDeliveryService.publishMessages();
        return ResponseEntity.ok().build();
    }
}
