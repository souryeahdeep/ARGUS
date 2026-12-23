package com.example.authentication_system.developer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/** "Become a developer" for the signed-in user. Requires a bearer token with the management scope. */
@RestController
@RequestMapping("/api/v1/me/developer")
public class OwnerController {

    private final OwnerService service;

    public OwnerController(OwnerService service) { this.service = service; }

    /** 404 means "not a developer": an ordinary end user. */
    @GetMapping
    public ResponseEntity<OwnerDtos.View> get(Authentication auth) {
        return service.find(UUID.fromString(auth.getName()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<OwnerDtos.View> enroll(@Valid @RequestBody OwnerDtos.Enroll request,
                                                     Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.enroll(UUID.fromString(auth.getName()), request));
    }
}
