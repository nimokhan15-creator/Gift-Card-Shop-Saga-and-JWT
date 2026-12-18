package az.khazar.giftshop.notificationservice;

import az.khazar.giftshop.notificationservice.entity.Notification;
import az.khazar.giftshop.notificationservice.service.NotificationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<Notification> sendNotification(
            @RequestParam Long orderId,
            @RequestParam String recipient) {

        Notification notification =
                notificationService.sendNotification(orderId, recipient);

        return ResponseEntity.status(HttpStatus.CREATED).body(notification);
    }
}