package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.exception.DuplicateResourceException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import bg.tu_varna.ii.restaurantmanager.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService service;

    @AfterEach
    void clearSecurityContext() { SecurityContextHolder.clearContext(); }

    private void authenticateAs(String username) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(username, "password"));
    }

    @Test void adminCanCreateNonAdminUser() throws Exception {
        authenticateAs("admin");
        User admin = mock(User.class);

        when(admin.getRole()).thenReturn(Role.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.existsByUsername("waiter")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User created = service.createUser("waiter", "password", "First", "Last", Role.WAITER);
        assertNotNull(created);
        verify(userRepository).save(any(User.class));
    }

    @Test void adminCannotCreateAnotherAdmin() {
        authenticateAs("admin");
        User admin = mock(User.class);

        when(admin.getRole()).thenReturn(Role.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        assertThrows(IllegalAccessException.class, () -> service.createUser("other", "pw", "A", "B", Role.ADMIN));
    }

    @Test void duplicateUsernameIsRejected() {
        authenticateAs("admin");
        User admin = mock(User.class);

        when(admin.getRole()).thenReturn(Role.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.createUser("taken", "pw", "A", "B", Role.WAITER));
    }

    @Test void managerCannotCreateManager() {
        authenticateAs("manager");
        User manager = mock(User.class);
        when(manager.getRole()).thenReturn(Role.MANAGER);
        when(userRepository.findByUsername("manager")).thenReturn(Optional.of(manager));
        assertThrows(IllegalAccessException.class, () -> service.createUser("other", "pw", "A", "B", Role.MANAGER));
    }

    @Test void deactivateUserSetsEnabledFalse() {
        User user = mock(User.class);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        service.deactivateUser(5L);
        verify(user).setEnabled(false);
        verify(userRepository).save(user);
    }

    @Test void getUserByIdThrowsWhenMissing() {
        when(userRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getUserById(5L));
    }
}
