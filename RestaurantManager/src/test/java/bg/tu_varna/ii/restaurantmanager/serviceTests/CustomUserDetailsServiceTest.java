package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import bg.tu_varna.ii.restaurantmanager.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    CustomUserDetailsService service;

    @Test void loadsEnabledUserAndRole() {
        User user = mock(User.class);
        when(userRepository.findByUsername("ana")).thenReturn(Optional.of(user));
        when(user.getUsername()).thenReturn("ana");
        when(user.getPassword()).thenReturn("secret");
        when(user.getRole()).thenReturn(Role.MANAGER);
        when(user.isEnabled()).thenReturn(true);
        var details = service.loadUserByUsername("ana");
        assertEquals("ana", details.getUsername());
        assertEquals("secret", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER")));
    }

    @Test void disabledUserIsReturnedAsDisabled() {
        User user = mock(User.class);
        when(userRepository.findByUsername("ana")).thenReturn(Optional.of(user));
        when(user.getUsername()).thenReturn("ana");
        when(user.getPassword()).thenReturn("secret");
        when(user.getRole()).thenReturn(Role.WAITER);
        when(user.isEnabled()).thenReturn(false);
        assertFalse(service.loadUserByUsername("ana").isEnabled());
    }

    @Test void missingUserThrowsUsernameNotFound() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("missing"));
    }
}
