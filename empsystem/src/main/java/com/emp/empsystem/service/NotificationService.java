
package com.emp.empsystem.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.emp.empsystem.entity.Notification;
import com.emp.empsystem.repository.NotificationRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserService userService;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserService userService) {

        this.notificationRepository = notificationRepository;
        this.userService = userService;
    }

    // Create a notification
    public void createNotification(String recipient, String message, Long ticketId) {

        Notification notification = new Notification();

        notification.setRecipient(recipient);
        notification.setMessage(message);
        notification.setTicketId(ticketId);
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    // Notify all Admin users
    public void notifyAdmins(String message, Long ticketId) {

        userService.getAllUsers().stream()
                .filter(user -> "ADMIN".equals(user.getRole()))
                .forEach(user -> createNotification(
                        user.getUsername(),
                        message,
                        ticketId));
    }

    // Get all notifications for a user
    public List<Notification> getNotifications(String username) {
        return notificationRepository
                .findByRecipientOrderByCreatedAtDesc(username);
    }

    // Count unread notifications
    public long getUnreadCount(String username) {
        return notificationRepository
                .countByRecipientAndIsReadFalse(username);
    }

    // Mark a notification as read
    public void markAsRead(Long id, String username) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!username.equals(notification.getRecipient())) {
            throw new RuntimeException("You cannot access this notification.");
        }

        notification.setRead(true);

        notificationRepository.save(notification);
    }
}
