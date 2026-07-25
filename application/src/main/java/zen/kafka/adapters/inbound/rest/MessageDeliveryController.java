/*
 * Copyright 2026 Acme Labs
 */
package zen.kafka.adapters.inbound.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zen.kafka.application.port.in.MessageDeliveryUseCase;

/**
 * This controller triggers the publishing of fake click events.
 */
@Validated
@RestController
@RequestMapping("/publish")
@RequiredArgsConstructor
@Slf4j
public class MessageDeliveryController {

    private final MessageDeliveryUseCase messageDeliveryUseCase;

    @Operation(summary = "Publish fake click events")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Publish some events")})
    @PostMapping(value = "")
    public ResponseEntity<@NonNull Void> publish() {
        messageDeliveryUseCase.publishMessages();
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Publish events for N seconds")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Publish some events")})
    @PostMapping(value = "/for-seconds/{seconds}")
    public ResponseEntity<@NonNull Void> publishForNSeconds(
            @PathVariable @Min(value = 1, message = "seconds must be >= 1") int seconds) {
        messageDeliveryUseCase.publishMessagesForNSeconds(seconds);
        return ResponseEntity.ok().build();
    }
}
