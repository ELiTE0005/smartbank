package com.smartbank.service;

import com.smartbank.domain.DocumentRecord;
import com.smartbank.domain.DocumentStatus;
import com.smartbank.domain.DocumentType;
import com.smartbank.repository.DocumentRecordRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

/**
 * Implements the automated validation rules documented in
 * docs/phase1/02-document-verification-rules.md.
 *
 * OCR/expiry-extraction is out of scope for this prototype: the customer declares
 * "name on document" / expiry / issue date at upload time, and these rules validate
 * those declared fields rather than parsing the file content itself.
 */
@Service
public class DocumentVerificationService {

    private static final int MIN_LOAN_TERM_BUFFER_DAYS = 30;
    private static final int ADDRESS_PROOF_MAX_AGE_DAYS = 90;
    private static final double NAME_MATCH_REJECT_BELOW = 70.0;
    private static final double NAME_MATCH_AUTO_PASS_ABOVE = 90.0;

    private final DocumentRecordRepository documentRecordRepository;

    public DocumentVerificationService(DocumentRecordRepository documentRecordRepository) {
        this.documentRecordRepository = documentRecordRepository;
    }

    public void verify(DocumentRecord doc, String applicantFullName) {
        if (doc.getExpiryDate() != null) {
            LocalDate expiryFloor = LocalDate.now().plusDays(MIN_LOAN_TERM_BUFFER_DAYS);
            if (doc.getExpiryDate().isBefore(expiryFloor)) {
                reject(doc, "Document expired or expires within " + MIN_LOAN_TERM_BUFFER_DAYS + " days");
                return;
            }
        }

        double similarity = nameSimilarityPercent(applicantFullName, doc.getNameOnDocument());
        if (similarity < NAME_MATCH_REJECT_BELOW) {
            reject(doc, String.format("Name on document does not match applicant (%.0f%% similarity)", similarity));
            return;
        }
        if (similarity < NAME_MATCH_AUTO_PASS_ABOVE) {
            manualReview(doc, String.format("Name match borderline (%.0f%% similarity) - routed for officer review", similarity));
            return;
        }

        if (doc.getType() == DocumentType.ADDRESS_PROOF) {
            if (doc.getIssueDate() == null) {
                reject(doc, "Address proof missing issue date");
                return;
            }
            if (doc.getIssueDate().isBefore(LocalDate.now().minusDays(ADDRESS_PROOF_MAX_AGE_DAYS))) {
                reject(doc, "Address proof older than 3 months");
                return;
            }
        }

        Optional<DocumentRecord> duplicate = documentRecordRepository
                .findFirstByFileHashAndApplicationNot(doc.getFileHash(), doc.getApplication());
        if (duplicate.isPresent()) {
            manualReview(doc, "Duplicate document hash matches a document on another application - routed for fraud review");
            return;
        }

        markVerified(doc);
    }

    private void markVerified(DocumentRecord doc) {
        doc.setStatus(DocumentStatus.VERIFIED);
        doc.setRejectionReason(null);
    }

    private void reject(DocumentRecord doc, String reason) {
        doc.setStatus(DocumentStatus.REJECTED);
        doc.setRejectionReason(reason);
    }

    private void manualReview(DocumentRecord doc, String reason) {
        doc.setStatus(DocumentStatus.MANUAL_REVIEW);
        doc.setRejectionReason(reason);
    }

    /** Normalized Levenshtein similarity, expressed as a 0-100 percentage. */
    public double nameSimilarityPercent(String a, String b) {
        String na = normalize(a);
        String nb = normalize(b);
        if (na.isEmpty() && nb.isEmpty()) {
            return 100.0;
        }
        int distance = levenshtein(na, nb);
        int maxLen = Math.max(na.length(), nb.length());
        if (maxLen == 0) {
            return 100.0;
        }
        return (1.0 - ((double) distance / maxLen)) * 100.0;
    }

    private String normalize(String s) {
        if (s == null) {
            return "";
        }
        return s.toUpperCase(Locale.ROOT).replaceAll("[^A-Z ]", "").replaceAll("\\s+", " ").trim();
    }

    private int levenshtein(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) {
            for (int j = 0; j <= b.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                    dp[i][j] = Math.min(
                            dp[i - 1][j - 1] + cost,
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1));
                }
            }
        }
        return dp[a.length()][b.length()];
    }
}
