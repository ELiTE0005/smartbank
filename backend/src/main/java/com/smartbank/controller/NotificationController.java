package com.smartbank.controller;

import com.smartbank.domain.Notification;
import com.smartbank.domain.User;
import com.smartbank.dto.NotificationDtos.NotificationResponse;
import com.smartbank.exception.ResourceNotFoundException;
import com.smartbank.repository.NotificationRepository;
import com.smartbank.security.CurrentUserProvider;
import com.smartbank.service.DtoMapper;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final CurrentUserProvider currentUserProvider;
    private final DtoMapper mapper;

    public NotificationController(NotificationRepository notificationRepository, CurrentUserProvider currentUserProvider, DtoMapper mapper) {
        this.notificationRepository = notificationRepository;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    @GetMapping
    public List<NotificationResponse> mine(Authentication auth) {
        User user = currentUserProvider.get(auth);
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(user).stream()
                .map(mapper::toNotificationResponse)
                .toList();
    }

    @PostMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id, Authentication auth) {
        User user = currentUserProvider.get(auth);
        Notification n = notificationRepository.findById(id)
                .filter(notif -> notif.getRecipient().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        n.setRead(true);
        return mapper.toNotificationResponse(notificationRepository.save(n));
    }

    @PostMapping("/read-all")
    public List<NotificationResponse> markAllRead(Authentication auth) {
        User user = currentUserProvider.get(auth);
        List<Notification> unread = notificationRepository.findByRecipientOrderByCreatedAtDesc(user)
                .stream().filter(n -> !n.getRead()).toList();
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(user)
                .stream().map(mapper::toNotificationResponse).toList();
    }
}
