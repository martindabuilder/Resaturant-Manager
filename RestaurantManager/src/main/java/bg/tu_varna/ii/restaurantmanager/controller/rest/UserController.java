package bg.tu_varna.ii.restaurantmanager.controller.rest;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.UserRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.UserResponseDto;

import java.util.List;

@Tag(name = " user")
@RestController
@RequestMapping("/restaurant/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Create user", description = "Roles: ADMIN, MANAGER")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public UserResponseDto createUser(@Valid @RequestBody UserRequestDto request) throws IllegalAccessException {
        User user = userService.createUser(request.getUsername(), request.getPassword(), request.getFirstName(), request.getLastName(), request.getRole());
        return new UserResponseDto(user);
    }

    @Operation(summary = "Get all users", description = "Roles: ADMIN, MANAGER")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<UserResponseDto> getAllUsers() {
        return userService.getAllUsers().stream().map(UserResponseDto::new).toList();
    }

    @Operation(summary = "Get user by id", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public UserResponseDto getUserById(@PathVariable Long id) {
        return new UserResponseDto(userService.getUserById(id));
    }

    @Operation(summary = "Deactivate user", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
    }

    @Operation(summary = "Activate user", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void activateUser(@PathVariable Long id) {
        userService.activateUser(id);
    }

    @Operation(summary = "Search users", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<UserResponseDto> searchUsers(@RequestParam String name) {
        return userService.searchUsersByName(name).stream().map(UserResponseDto::new).toList();
    }

    @Operation(summary = "Get users by role", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/role/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<UserResponseDto> getUsersByRole(@PathVariable Role role) {
        return userService.getUsersByRole(role).stream().map(UserResponseDto::new).toList();
    }

    @Operation(summary = "Get users by status", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<UserResponseDto> getUsersByStatus(@RequestParam boolean enabled) {
        return userService.getUsersByStatus(enabled).stream().map(UserResponseDto::new).toList();
    }
}