package com.smartbank.controller;

import com.smartbank.domain.DocumentRecord;
import com.smartbank.domain.DocumentType;
import com.smartbank.domain.LoanApplication;
import com.smartbank.domain.Role;
import com.smartbank.domain.User;
import com.smartbank.dto.DocumentDtos.DocumentResponse;
import com.smartbank.exception.BadRequestException;
import com.smartbank.security.CurrentUserProvider;
import com.smartbank.service.ApplicationService;
import com.smartbank.service.DocumentService;
import com.smartbank.service.DtoMapper;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/applications/{applicationId}/documents")
public class DocumentController {

    private static final Set<DocumentType> ALL_TYPES = Set.of(DocumentType.values());

    private final DocumentService documentService;
    private final ApplicationService applicationService;
    private final CurrentUserProvider currentUserProvider;
    private final DtoMapper mapper;

    public DocumentController(
            DocumentService documentService,
            ApplicationService applicationService,
            CurrentUserProvider currentUserProvider,
            DtoMapper mapper) {
        this.documentService = documentService;
        this.applicationService = applicationService;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    @GetMapping("/required-types")
    public Set<DocumentType> requiredTypes(@PathVariable Long applicationId, Authentication auth) {
        LoanApplication app = loadOwned(applicationId, auth);
        return applicationService.requiredDocumentTypes(app);
    }

    @PostMapping
    public DocumentResponse upload(
            @PathVariable Long applicationId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") DocumentType type,
            @RequestParam("nameOnDocument") String nameOnDocument,
            @RequestParam(value = "expiryDate", required = false) LocalDate expiryDate,
            @RequestParam(value = "issueDate", required = false) LocalDate issueDate,
            Authentication auth) {
        LoanApplication app = loadOwned(applicationId, auth);
        if (!ALL_TYPES.contains(type)) {
            throw new BadRequestException("Unknown document type");
        }
        DocumentRecord doc = documentService.upload(app, file, type, nameOnDocument, expiryDate, issueDate);
        return mapper.toDocumentResponse(doc);
    }

    @GetMapping
    public List<DocumentResponse> list(@PathVariable Long applicationId, Authentication auth) {
        LoanApplication app = loadOwned(applicationId, auth);
        return documentService.list(app).stream().map(mapper::toDocumentResponse).toList();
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
