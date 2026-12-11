
package com.emp.empsystem.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.emp.empsystem.service.NotificationService;

@Controller
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Display notifications for the logged-in user
    @GetMapping("/notifications")
    public String showNotifications(
            Authentication authentication,
            Model model) {

        String username = authentication.getName();

        model.addAttribute(
                "notifications",
                notificationService.getNotifications(username));

        model.addAttribute(
                "unreadCount",
                notificationService.getUnreadCount(username));

        return "notifications";
    }

    // Mark notification as read
    @PostMapping("/notifications/read")
    public String markAsRead(
            @RequestParam Long id,
            Authentication authentication) {

        notificationService.markAsRead(id, authentication.getName());

        return "redirect:/notifications";
    }
}
