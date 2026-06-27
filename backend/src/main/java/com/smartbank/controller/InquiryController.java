package com.smartbank.controller;

import com.smartbank.domain.LoanApplication;
import com.smartbank.domain.Role;
import com.smartbank.domain.User;
import com.smartbank.dto.InquiryDtos.InquiryCreateRequest;
import com.smartbank.dto.InquiryDtos.InquiryResponse;
import com.smartbank.exception.BadRequestException;
import com.smartbank.security.CurrentUserProvider;
import com.smartbank.service.ApplicationService;
import com.smartbank.service.DtoMapper;
import com.smartbank.service.InquiryService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications/{applicationId}/inquiries")
public class InquiryController {

    private final InquiryService inquiryService;
    private final ApplicationService applicationService;
    private final CurrentUserProvider currentUserProvider;
    private final DtoMapper mapper;

    public InquiryController(
            InquiryService inquiryService,
            ApplicationService applicationService,
            CurrentUserProvider currentUserProvider,
            DtoMapper mapper) {
        this.inquiryService = inquiryService;
        this.applicationService = applicationService;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    @PostMapping
    public InquiryResponse create(@PathVariable Long applicationId, @Valid @RequestBody InquiryCreateRequest request, Authentication auth) {
        LoanApplication app = loadOwned(applicationId, auth);
        return mapper.toInquiryResponse(inquiryService.create(app, request.topic(), request.message()));
    }

    @GetMapping
    public List<InquiryResponse> list(@PathVariable Long applicationId, Authentication auth) {
        LoanApplication app = loadOwned(applicationId, auth);
        return inquiryService.list(app).stream().map(mapper::toInquiryResponse).toList();
    }

    private LoanApplication loadOwned(Long applicationId, Authentication auth) {
        User user = currentUserProvider.get(auth);
        LoanApplication app = applicationService.getOrThrow(applicationId);
        if (user.getRole() != Role.OFFICER && !app.getApplicant().getId().equals(user.getId())) {
            throw new BadRequestException("Not your application");
        }
        return app;
    }
}
