package com.smartbank.controller;

import com.smartbank.domain.LoanApplication;
import com.smartbank.domain.Role;
import com.smartbank.domain.User;
import com.smartbank.dto.ApplicationDtos.*;
import com.smartbank.dto.AuditDtos.AuditLogResponse;
import com.smartbank.exception.BadRequestException;
import com.smartbank.security.CurrentUserProvider;
import com.smartbank.service.ApplicationService;
import com.smartbank.service.AuditService;
import com.smartbank.service.DtoMapper;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;
    private final DtoMapper mapper;

    public ApplicationController(
            ApplicationService applicationService,
            AuditService auditService,
            CurrentUserProvider currentUserProvider,
            DtoMapper mapper) {
        this.applicationService = applicationService;
        this.auditService = auditService;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    @PostMapping
    public ApplicationResponse create(@Valid @RequestBody ApplicationCreateRequest request, Authentication auth) {
        User user = currentUserProvider.get(auth);
        requireCustomer(user);
        LoanApplication app = applicationService.createApplication(user, request);
        return mapper.toApplicationResponse(app);
    }

    @GetMapping
    public List<ApplicationResponse> mine(Authentication auth) {
        User user = currentUserProvider.get(auth);
        requireCustomer(user);
        return applicationService.getForApplicant(user).stream().map(mapper::toApplicationResponse).toList();
    }

    @GetMapping("/{id}")
    public ApplicationResponse get(@PathVariable Long id, Authentication auth) {
        User user = currentUserProvider.get(auth);
        LoanApplication app = applicationService.getOrThrow(id);
        requireOwnerOrOfficer(app, user);
        return mapper.toApplicationResponse(app);
    }

    @PostMapping("/{id}/offer/respond")
    public ApplicationResponse respondToOffer(@PathVariable Long id, @Valid @RequestBody OfferActionRequest request, Authentication auth) {
        User user = currentUserProvider.get(auth);
        requireCustomer(user);
        LoanApplication app = applicationService.respondToOffer(id, user, request.accept());
        return mapper.toApplicationResponse(app);
    }

    @GetMapping("/{id}/audit")
    public List<AuditLogResponse> auditTrail(@PathVariable Long id, Authentication auth) {
        User user = currentUserProvider.get(auth);
        LoanApplication app = applicationService.getOrThrow(id);
        requireOwnerOrOfficer(app, user);
        return auditService.getForApplication(app).stream()
                .map(mapper::toAuditLogResponse)
                .toList();
    }

    private void requireCustomer(User user) {
        if (user.getRole() != Role.CUSTOMER) {
            throw new BadRequestException("Only customers can perform this action");
        }
    }

    private void requireOwnerOrOfficer(LoanApplication app, User user) {
        if (user.getRole() == Role.OFFICER) {
            return;
        }
        if (!app.getApplicant().getId().equals(user.getId())) {
            throw new BadRequestException("Not your application");
        }
    }
}
