/*
 * Copyright 2026 [CopyrightOwner]
 */
package acme.labs.adapters.edge.inbound.rest;

import acme.labs.application.usecases.MessageDeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * This controller triggers the publishing of fake click events.
 */
@RestController
@RequestMapping("/publish")
@RequiredArgsConstructor
@Slf4j
public class MessageDeliveryController {

    private final MessageDeliveryService messageDeliveryService;

    @Operation(summary = "Publish fake click events")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Publish some events")})
    @PostMapping(value = "")
    public ResponseEntity<@NonNull Void> publish() {
        messageDeliveryService.publishMessages();
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Publish events for N seconds")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Publish some events")})
    @PostMapping(value = "/for-seconds/{seconds}")
    public ResponseEntity<@NonNull Void> publishForNSeconds(@PathVariable int seconds) {
        if (seconds <= 0) {
            log.info("===> Invalid seconds value: {}", seconds);
            return ResponseEntity.badRequest().build();
        }
        messageDeliveryService.publishMessagesForNSeconds(seconds);
        return ResponseEntity.ok().build();
    }
}
