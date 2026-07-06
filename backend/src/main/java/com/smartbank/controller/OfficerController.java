package com.smartbank.controller;

import com.smartbank.domain.ApplicationStatus;
import com.smartbank.domain.LoanApplication;
import com.smartbank.domain.User;
import com.smartbank.dto.ApplicationDtos.*;
import com.smartbank.dto.AuditDtos.AuditLogResponse;
import com.smartbank.dto.InquiryDtos.InquiryResponse;
import com.smartbank.dto.InquiryDtos.InquiryResponseRequest;
import com.smartbank.security.CurrentUserProvider;
import com.smartbank.service.ApplicationService;
import com.smartbank.service.AuditService;
import com.smartbank.service.DocumentService;
import com.smartbank.service.DtoMapper;
import com.smartbank.service.InquiryService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/officer")
public class OfficerController {

    private final ApplicationService applicationService;
    private final AuditService auditService;
    private final DocumentService documentService;
    private final InquiryService inquiryService;
    private final CurrentUserProvider currentUserProvider;
    private final DtoMapper mapper;

    public OfficerController(
            ApplicationService applicationService,
            AuditService auditService,
            DocumentService documentService,
            InquiryService inquiryService,
            CurrentUserProvider currentUserProvider,
            DtoMapper mapper) {
        this.applicationService = applicationService;
        this.auditService = auditService;
        this.documentService = documentService;
        this.inquiryService = inquiryService;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    @GetMapping("/queue")
    public List<ApplicationQueueRow> queue(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search) {
        List<LoanApplication> apps;
        if (search != null && !search.isBlank()) {
            apps = applicationService.searchQueue(search);
        } else if (status != null) {
            apps = applicationService.getQueueByStatus(status);
        } else {
            apps = applicationService.getQueue();
        }
        return apps.stream()
                .map(app -> mapper.toQueueRow(app, documentService.list(app)))
                .toList();
    }

    @GetMapping("/applications/{id}")
    public ApplicationResponse get(@PathVariable Long id) {
        return mapper.toApplicationResponse(applicationService.getOrThrow(id));
    }

    @PostMapping("/applications/{id}/decision")
    public ApplicationResponse decide(@PathVariable Long id, @Valid @RequestBody OfficerDecisionRequest request, Authentication auth) {
        User officer = currentUserProvider.get(auth);
        LoanApplication app = applicationService.officerDecide(id, officer, request);
        return mapper.toApplicationResponse(app);
    }

    @PostMapping("/applications/{id}/disburse")
    public ApplicationResponse disburse(@PathVariable Long id, Authentication auth) {
        User officer = currentUserProvider.get(auth);
        LoanApplication app = applicationService.markDisbursed(id, officer);
        return mapper.toApplicationResponse(app);
    }

    @PostMapping("/applications/{id}/escalate")
    public ApplicationResponse escalate(@PathVariable Long id, Authentication auth) {
        User officer = currentUserProvider.get(auth);
        LoanApplication app = applicationService.escalate(id, officer);
        return mapper.toApplicationResponse(app);
    }

    @GetMapping("/analytics/turnaround")
    public List<TurnaroundStage> turnaround() {
        return applicationService.getTurnaroundAnalytics();
    }

    @GetMapping("/analytics/summary")
    public AnalyticsSummary summary() {
        return applicationService.getAnalyticsSummary();
    }

    @GetMapping("/applications/{id}/audit")
    public List<AuditLogResponse> auditTrail(@PathVariable Long id) {
        LoanApplication app = applicationService.getOrThrow(id);
        return auditService.getForApplication(app).stream()
                .map(mapper::toAuditLogResponse)
                .toList();
    }

    @GetMapping("/inquiries")
    public List<InquiryResponse> openInquiries() {
        return inquiryService.listAllOpen().stream().map(mapper::toInquiryResponse).toList();
    }

    @PostMapping("/inquiries/{id}/respond")
    public InquiryResponse respond(@PathVariable Long id, @Valid @RequestBody InquiryResponseRequest request, Authentication auth) {
        User officer = currentUserProvider.get(auth);
        return mapper.toInquiryResponse(inquiryService.respond(id, officer, request.response()));
    }
}
