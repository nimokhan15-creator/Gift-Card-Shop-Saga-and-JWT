package az.khazar.giftshop.notificationservice.service;

import az.khazar.giftshop.notificationservice.entity.Notification;
import az.khazar.giftshop.notificationservice.repository.NotificationRepository;

import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification sendNotification(Long orderId, String recipient) {

        // Check if notification already exists
        var existingNotification =
                notificationRepository.findByOrderId(orderId);

        if (existingNotification.isPresent()) {
            return existingNotification.get();
        }

        // Simulate notification failure for testing
        if (recipient.contains("fail")) {
            throw new RuntimeException("Notification delivery failed");
        }

        // Create and save notification
        Notification notification = new Notification(orderId, recipient);

        return notificationRepository.save(notification);
    }
}