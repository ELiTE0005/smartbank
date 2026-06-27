package com.smartbank.service;

import com.smartbank.domain.LoanApplication;
import com.smartbank.domain.Notification;
import com.smartbank.domain.User;
import com.smartbank.repository.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void notify(User recipient, LoanApplication application, String message) {
        notificationRepository.save(new Notification(recipient, application, message));
    }
}
