package bg.tu_varna.ii.restaurantmanager.service;

import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Notification;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.NotificationType;
import bg.tu_varna.ii.restaurantmanager.repository.NotificationRepository;
import bg.tu_varna.ii.restaurantmanager.repository.ReservationRepository;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    NotificationRepository notificationRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    NotificationService service;

    @Test void createNotificationSuccessfully() {
        User recipient = mock(User.class);
        when(userRepository.findById(4L)).thenReturn(Optional.of(recipient));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));
        Notification result = service.createNotification(4L, "Hello", NotificationType.UPCOMING_RESERVATION);
        assertNotNull(result);
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test void createNotificationThrowsForMissingUser() {
        when(userRepository.findById(4L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.createNotification(4L, "Hello", NotificationType.UPCOMING_RESERVATION));
    }

    @Test void unreadCountReturnsRepositoryValue() {
        when(userRepository.existsById(4L)).thenReturn(true);
        when(notificationRepository.countByRecipient_IdAndReadFalse(4L)).thenReturn(3L);
        assertEquals(3L, service.getUnreadNotificationCount(4L));
    }

    @Test void unreadCountThrowsForMissingUser() {
        when(userRepository.existsById(4L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.getUnreadNotificationCount(4L));
    }
}
