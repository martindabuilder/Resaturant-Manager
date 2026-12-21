package bg.tu_varna.ii.restaurantmanager.model.dto.response;

import bg.tu_varna.ii.restaurantmanager.model.entity.JobApplication;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ApplicationStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;

import java.time.LocalDateTime;

public class JobApplicationResponseDto {
    private final Long id;
    private final String firstName;
    private final String lastName;
    private final Role desiredRole;
    private final ApplicationStatus status;
    private final LocalDateTime submittedAt;
    private final LocalDateTime reviewedAt;
    private final String reviewedBy;
    private final String rejectionReason;

    public JobApplicationResponseDto(JobApplication application) {
        this.id = application.getId();
        this.firstName = application.getFirstName();
        this.lastName = application.getLastName();
        this.desiredRole = application.getDesiredRole();
        this.status = application.getStatus();
        this.submittedAt = application.getSubmittedAt();
        this.reviewedAt = application.getReviewedAt();

        this.reviewedBy = application.getReviewedBy() != null
                ? application.getReviewedBy().getUsername()
                : null;

        this.rejectionReason = application.getRejectionReason();
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Role getDesiredRole() {
        return desiredRole;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }
}
