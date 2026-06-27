package com.smartbank.service;

import com.smartbank.domain.DocumentRecord;
import com.smartbank.domain.DocumentStatus;
import com.smartbank.domain.DocumentType;
import com.smartbank.domain.LoanApplication;
import com.smartbank.repository.DocumentRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentVerificationServiceTest {

    @Mock
    private DocumentRecordRepository documentRecordRepository;

    private DocumentVerificationService service;

    @BeforeEach
    void setUp() {
        service = new DocumentVerificationService(documentRecordRepository);
    }

    private DocumentRecord doc(DocumentType type, String nameOnDocument) {
        DocumentRecord doc = new DocumentRecord();
        doc.setApplication(new LoanApplication());
        doc.setType(type);
        doc.setFileHash("hash-1");
        doc.setNameOnDocument(nameOnDocument);
        return doc;
    }

    @Test
    void exactNameMatchAndNoOtherIssuesIsVerified() {
        when(documentRecordRepository.findFirstByFileHashAndApplicationNot(any(), any())).thenReturn(Optional.empty());
        DocumentRecord doc = doc(DocumentType.ID_PROOF, "ARJUN SHARMA");
        doc.setExpiryDate(LocalDate.now().plusYears(2));

        service.verify(doc, "Arjun Sharma");

        assertThat(doc.getStatus()).isEqualTo(DocumentStatus.VERIFIED);
    }

    @Test
    void completelyDifferentNameIsRejected() {
        DocumentRecord doc = doc(DocumentType.ID_PROOF, "RAHUL VERMA");

        service.verify(doc, "Arjun Sharma");

        assertThat(doc.getStatus()).isEqualTo(DocumentStatus.REJECTED);
        assertThat(doc.getRejectionReason()).contains("does not match");
    }

    @Test
    void expiredDocumentIsRejected() {
        DocumentRecord doc = doc(DocumentType.ID_PROOF, "Arjun Sharma");
        doc.setExpiryDate(LocalDate.now().minusDays(5));

        service.verify(doc, "Arjun Sharma");

        assertThat(doc.getStatus()).isEqualTo(DocumentStatus.REJECTED);
        assertThat(doc.getRejectionReason()).contains("expired");
    }

    @Test
    void staleAddressProofIsRejected() {
        DocumentRecord doc = doc(DocumentType.ADDRESS_PROOF, "Arjun Sharma");
        doc.setIssueDate(LocalDate.now().minusDays(200));

        service.verify(doc, "Arjun Sharma");

        assertThat(doc.getStatus()).isEqualTo(DocumentStatus.REJECTED);
        assertThat(doc.getRejectionReason()).contains("3 months");
    }

    @Test
    void duplicateHashAcrossApplicationsRoutesToManualReview() {
        DocumentRecord existing = new DocumentRecord();
        when(documentRecordRepository.findFirstByFileHashAndApplicationNot(any(), any())).thenReturn(Optional.of(existing));
        DocumentRecord doc = doc(DocumentType.ID_PROOF, "Arjun Sharma");

        service.verify(doc, "Arjun Sharma");

        assertThat(doc.getStatus()).isEqualTo(DocumentStatus.MANUAL_REVIEW);
        assertThat(doc.getRejectionReason()).contains("Duplicate");
    }

    @Test
    void nameSimilarityIsCaseAndWhitespaceInsensitive() {
        double similarity = service.nameSimilarityPercent("Arjun  Sharma", "arjun sharma");
        assertThat(similarity).isEqualTo(100.0);
    }
}
