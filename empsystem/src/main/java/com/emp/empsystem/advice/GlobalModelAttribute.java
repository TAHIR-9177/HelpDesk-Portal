
package com.emp.empsystem.advice;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.emp.empsystem.service.NotificationService;

@ControllerAdvice
public class GlobalModelAttribute {

    private final NotificationService notificationService;

    public GlobalModelAttribute(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @ModelAttribute("unreadCount")
    public long getUnreadCount(Authentication authentication) {

        if (authentication == null) {
            return 0;
        }

        return notificationService.getUnreadCount(
            authentication.getName()
        );
    }
}
