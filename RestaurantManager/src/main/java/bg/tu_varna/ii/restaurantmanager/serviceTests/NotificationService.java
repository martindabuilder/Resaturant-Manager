package bg.tu_varna.ii.restaurantmanager.serviceTests;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Notification;
import bg.tu_varna.ii.restaurantmanager.model.entity.Reservation;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.NotificationType;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ReservationStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.NotificationRepository;
import bg.tu_varna.ii.restaurantmanager.repository.ReservationRepository;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;


import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository, ReservationRepository reservationRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Notification createNotification(Long recipientId, String message, NotificationType type) {
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + recipientId));

        Notification notification = new Notification(message, type, recipient);
        return notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(Long recipientId) {
        if (!userRepository.existsById(recipientId)) {
            throw new ResourceNotFoundException("User not found with id: " + recipientId);
        }

        return notificationRepository.findByRecipient_IdOrderByCreatedAtDesc(recipientId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(Long recipientId) {
        if (!userRepository.existsById(recipientId)) {
            throw new ResourceNotFoundException("User not found with id: " + recipientId);
        }

        return notificationRepository.findByRecipient_IdAndReadFalseOrderByCreatedAtDesc(recipientId);
    }

    @Transactional(readOnly = true)
    public long getUnreadNotificationCount(Long recipientId) {
        if (!userRepository.existsById(recipientId)) {
            throw new ResourceNotFoundException("User not found with id: " + recipientId);
        }

        return notificationRepository.countByRecipient_IdAndReadFalse(recipientId);
    }

    @Transactional
    public Notification markAsRead(Long notificationId, Long recipientId) throws IllegalAccessException {
        Notification notification = notificationRepository.findById(notificationId).orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        if (!notification.getRecipient().getId().equals(recipientId)) {
            throw new IllegalAccessException("You cannot access this notification.");
        }

        notification.setRead(true);

        return notificationRepository.save(notification);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void sendUpcomingReservationNotifications() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderTime = now.plusMinutes(30);

        List<Reservation> reservations = reservationRepository.findReservationsForUpcomingNotification(ReservationStatus.CONFIRMED, now, reminderTime);
        List<Role> recipientRoles = List.of(Role.ADMIN, Role.MANAGER, Role.WAITER);
        List<User> recipients = recipientRoles.stream().flatMap(role -> userRepository.findByRole(role).stream()).filter(User::isEnabled).toList();

        if (recipients.isEmpty()) {
            return;
        }

        for (Reservation reservation : reservations) {
            String message = "Upcoming reservation #" + reservation.getId() + " for table #" + reservation.getTable().getTableNumber() + ". Start time: " + reservation.getStartTime() + ".";

            for (User recipient : recipients) {
                createNotification(recipient.getId(), message, NotificationType.UPCOMING_RESERVATION);
            }

            reservation.setUpcomingNotificationSent(true);
        }

        reservationRepository.saveAll(reservations);
    }
}
