package com.example.authentication_system.developer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

/** Public API of the developer module. Other modules call requireApproved(...) and listen to the status event. */
@Service
public class OwnerService {

    private final OwnerRepository profiles;
    private final ApplicationEventPublisher events;
    private final boolean autoApprove;

    public OwnerService(OwnerRepository profiles, ApplicationEventPublisher events,
                            @Value("${argus.developer.auto-approve:true}") boolean autoApprove) {
        this.profiles = profiles;
        this.events = events;
        this.autoApprove = autoApprove;
    }

    /** Any signed-in user may enroll. With auto-approve off, they wait as PENDING for an admin. */
    @Transactional
    public OwnerDtos.View enroll(UUID subject, OwnerDtos.Enroll request) {
        if (!request.acceptTerms()) throw new IllegalArgumentException("You must accept the developer terms.");
        if (profiles.existsById(subject)) throw new IllegalStateException("You are already enrolled as a developer.");
        OwnerStatus initial = autoApprove ? OwnerStatus.APPROVED : OwnerStatus.PENDING;
        return view(profiles.save(new Owner(subject, request.organizationName().trim(), initial)));
    }

    @Transactional(readOnly = true)
    public Optional<OwnerDtos.View> find(UUID subject) {
        return profiles.findById(subject).map(OwnerService::view);
    }

    /** Guard for operations that need a developer. Throws DeveloperRequiredException otherwise. */
    @Transactional(readOnly = true)
    public void requireApproved(String subject) {
        OwnerStatus status = statusOf(subject);
        if (status != OwnerStatus.APPROVED) throw new DeveloperRequiredException(status);
    }

    @Transactional(readOnly = true)
    public List<OwnerDtos.View> list(OwnerStatus status) {
        return (status == null ? profiles.findAll() : profiles.findByStatus(status))
                .stream().map(OwnerService::view).toList();
    }

    /** Operator action. */
    @Transactional
    public OwnerDtos.View approve(UUID subject) {
        Owner p = load(subject);
        p.approve();
        profiles.save(p);
        events.publishEvent(new DeveloperStatusChangedEvent(subject, p.getStatus()));
        return view(p);
    }

    /** Operator action. Listeners disable the developer's applications. */
    @Transactional
    public OwnerDtos.View suspend(UUID subject) {
        Owner p = load(subject);
        p.suspend();
        profiles.save(p);
        events.publishEvent(new DeveloperStatusChangedEvent(subject, p.getStatus()));
        return view(p);
    }

    private OwnerStatus statusOf(String subject) {
        try {
            return profiles.findById(UUID.fromString(subject)).map(Owner::getStatus).orElse(null);
        } catch (IllegalArgumentException notAUuid) {
            return null;
        }
    }

    private Owner load(UUID subject) {
        return profiles.findById(subject).orElseThrow(() -> new NoSuchElementException("Developer not found."));
    }

    private static OwnerDtos.View view(Owner p) {
        return new OwnerDtos.View(p.getSubject(), p.getOrganizationName(), p.getStatus(),
                p.getTermsAcceptedAt(), p.getCreatedAt());
    }
}
