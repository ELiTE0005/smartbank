package com.smartbank.service;

import com.smartbank.domain.Inquiry;
import com.smartbank.domain.LoanApplication;
import com.smartbank.domain.User;
import com.smartbank.exception.ResourceNotFoundException;
import com.smartbank.repository.InquiryRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class InquiryService {

    private final InquiryRepository inquiryRepository;
    private final NotificationService notificationService;

    public InquiryService(InquiryRepository inquiryRepository, NotificationService notificationService) {
        this.inquiryRepository = inquiryRepository;
        this.notificationService = notificationService;
    }

    public Inquiry create(LoanApplication application, String topic, String message) {
        Inquiry inquiry = new Inquiry();
        inquiry.setApplication(application);
        inquiry.setTopic(topic);
        inquiry.setMessage(message);
        return inquiryRepository.save(inquiry);
    }

    public Inquiry respond(Long inquiryId, User officer, String response) {
        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry " + inquiryId + " not found"));
        inquiry.setResponse(response);
        inquiry.setAnswered(true);
        inquiry.setRespondedAt(Instant.now());
        inquiry.setRespondedBy(officer);
        inquiry = inquiryRepository.save(inquiry);
        notificationService.notify(inquiry.getApplication().getApplicant(), inquiry.getApplication(),
                "Your inquiry \"" + inquiry.getTopic() + "\" was answered.");
        return inquiry;
    }

    public List<Inquiry> list(LoanApplication application) {
        return inquiryRepository.findByApplicationOrderByCreatedAtDesc(application);
    }

    public List<Inquiry> listAllOpen() {
        return inquiryRepository.findAll().stream().filter(i -> !i.getAnswered()).toList();
    }
}
