package com.example.authentication_system.developer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OwnerRepository extends JpaRepository<Owner, UUID> {
    List<Owner> findByStatus(OwnerStatus status);
}
