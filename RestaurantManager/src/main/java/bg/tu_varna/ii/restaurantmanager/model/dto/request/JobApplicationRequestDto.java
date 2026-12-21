package bg.tu_varna.ii.restaurantmanager.model.dto.request;

import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class JobApplicationRequestDto {
    @NotBlank(message = "First name is required.")
    @Size(max = 50, message = "First name must be at most 50 characters.")
    private String firstName;

    @NotBlank(message = "Last name is required.")
    @Size(max = 50, message = "Last name must be at most 50 characters.")
    private String lastName;

    private Role desiredRole;

    @Size(max = 50)
    private String username;

    @Size(min = 8, max = 100)
    private String password;

    @Size(max = 500)
    private String rejectionReason;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Role getDesiredRole() {
        return desiredRole;
    }

    public void setDesiredRole(Role desiredRole) {
        this.desiredRole = desiredRole;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}