
package com.JobPortal.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.JobPortal.Entity.Notification;
import com.JobPortal.Entity.User;
import com.JobPortal.Repository.UserRepository;
import com.JobPortal.Service.NotificationService;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    private User getLoggedInUser(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please login first");
        }

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not found");
        }

        return user;
    }

    // Get all notifications of logged-in user
    @GetMapping
    public List<Notification> getMyNotifications(
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return notificationService.getMyNotifications(user.getId());
    }

    // Get unread notifications
    @GetMapping("/unread")
    public List<Notification> getUnreadNotifications(
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return notificationService.getUnreadNotifications(user.getId());
    }

    // Get unread notification count
    @GetMapping("/unread-count")
    public long getUnreadCount(Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return notificationService.getUnreadCount(user.getId());
    }

    // Mark one notification as read
    @PutMapping("/{id}/read")
    public Notification markAsRead(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return notificationService.markAsRead(id, user.getId());
    }

    // Mark all notifications as read
    @PutMapping("/read-all")
    public String markAllAsRead(Authentication authentication) {

        User user = getLoggedInUser(authentication);

        notificationService.markAllAsRead(user.getId());

        return "All notifications marked as read";
    }

    // Delete notification
    @DeleteMapping("/{id}")
    public String deleteNotification(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        notificationService.deleteNotification(id, user.getId());

        return "Notification deleted successfully";
    }
}
