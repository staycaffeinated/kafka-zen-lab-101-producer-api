/*
 * Copyright 2026 [CopyrightOwner]
 */
package acme.labs.adapters.edge.inbound.rest;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The default implementation of this controller merely returns Http:200 responses to GET requests.
 */
@RestController
@RequestMapping("/")
public class RootController {

    /*
     * The root path
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getHome() {
        return ResponseEntity.ok().build();
    }
}
