package com.example.authentication_system.developer;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/developers")
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class AdminDeveloperController {

    private final OwnerService service;

    public AdminDeveloperController(OwnerService service) { this.service = service; }

    /** e.g. GET /api/v1/admin/developers?status=PENDING for the approval queue. */
    @GetMapping
    public List<OwnerDtos.View> list(@RequestParam(required = false) OwnerStatus status) {
        return service.list(status);
    }

    @PostMapping("/{subject}/approve")
    public OwnerDtos.View approve(@PathVariable UUID subject) { return service.approve(subject); }

    @PostMapping("/{subject}/suspend")
    public OwnerDtos.View suspend(@PathVariable UUID subject) { return service.suspend(subject); }
}
