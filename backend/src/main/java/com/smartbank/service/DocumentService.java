package com.smartbank.service;

import com.smartbank.domain.DocumentRecord;
import com.smartbank.domain.DocumentType;
import com.smartbank.domain.LoanApplication;
import com.smartbank.exception.BadRequestException;
import com.smartbank.repository.DocumentRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/png", "image/jpg");

    @Value("${smartbank.uploads.dir}")
    private String uploadsDir;

    private final DocumentRecordRepository documentRecordRepository;
    private final DocumentVerificationService documentVerificationService;
    private final ApplicationService applicationService;
    private final AuditService auditService;

    public DocumentService(
            DocumentRecordRepository documentRecordRepository,
            DocumentVerificationService documentVerificationService,
            ApplicationService applicationService,
            AuditService auditService) {
        this.documentRecordRepository = documentRecordRepository;
        this.documentVerificationService = documentVerificationService;
        this.applicationService = applicationService;
        this.auditService = auditService;
    }

    public DocumentRecord upload(
            LoanApplication application,
            MultipartFile file,
            DocumentType type,
            String nameOnDocument,
            LocalDate expiryDate,
            LocalDate issueDate) {

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("No file provided");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Unsupported file type. Allowed: PDF, JPG, PNG");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Could not read uploaded file");
        }

        String hash = sha256Hex(bytes);
        Path appDir = Path.of(uploadsDir, "app-" + application.getId());
        try {
            Files.createDirectories(appDir);
            String storedName = UUID.randomUUID() + "-" + sanitize(file.getOriginalFilename());
            Path target = appDir.resolve(storedName);
            Files.write(target, bytes);

            DocumentRecord doc = new DocumentRecord();
            doc.setApplication(application);
            doc.setType(type);
            doc.setOriginalFileName(file.getOriginalFilename());
            doc.setStoredPath(target.toString());
            doc.setContentType(contentType);
            doc.setFileSize(file.getSize());
            doc.setFileHash(hash);
            doc.setNameOnDocument(nameOnDocument);
            doc.setExpiryDate(expiryDate);
            doc.setIssueDate(issueDate);

            documentVerificationService.verify(doc, application.getApplicant().getFullName());
            doc = documentRecordRepository.save(doc);

            auditService.log(application, "DOCUMENT_" + doc.getStatus(),
                    type + " (" + doc.getOriginalFileName() + "): " + doc.getStatus()
                            + (doc.getRejectionReason() != null ? " - " + doc.getRejectionReason() : ""),
                    "SYSTEM");

            applicationService.checkDocumentsComplete(application);
            return doc;
        } catch (IOException e) {
            throw new BadRequestException("Failed to store uploaded file: " + e.getMessage());
        }
    }

    public List<DocumentRecord> list(LoanApplication application) {
        return documentRecordRepository.findByApplicationOrderByUploadedAtDesc(application);
    }

    private String sanitize(String name) {
        if (name == null) {
            return "file";
        }
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String sha256Hex(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
