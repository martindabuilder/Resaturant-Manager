package bg.tu_varna.ii.restaurantmanager.model.entity;

import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ApplicationStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column(nullable = false, length = 50)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role desiredRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(length = 500)
    private String rejectionReason;

    protected JobApplication() {}

    public JobApplication(String firstName, String lastName, Role desiredRole) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.desiredRole = desiredRole;
        this.status = ApplicationStatus.PENDING;
    }

    @PrePersist
    protected void onCreate() {submittedAt = LocalDateTime.now();}

    public Long getId() {return id;}

    public String getFirstName() {return firstName;}
    public String getLastName() {return lastName;}

    public Role getDesiredRole() {return desiredRole;}

    public ApplicationStatus getStatus() {return status;}

    public void setStatus(ApplicationStatus status) {this.status = status;}
    public LocalDateTime getSubmittedAt() {return submittedAt;}

    public LocalDateTime getReviewedAt() {return reviewedAt;}
    public void setReviewedAt(LocalDateTime reviewedAt) {this.reviewedAt = reviewedAt;}

    public User getReviewedBy() {return reviewedBy;}
    public void setReviewedBy(User reviewedBy) {this.reviewedBy = reviewedBy;}

    public String getRejectionReason() {return rejectionReason;}
    public void setRejectionReason(String rejectionReason) {this.rejectionReason = rejectionReason;}
}
