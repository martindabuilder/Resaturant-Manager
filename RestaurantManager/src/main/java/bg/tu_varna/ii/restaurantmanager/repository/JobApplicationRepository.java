package bg.tu_varna.ii.restaurantmanager.repository;

import bg.tu_varna.ii.restaurantmanager.model.entity.JobApplication;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findAllByOrderBySubmittedAtDesc();
    List<JobApplication> findByStatusOrderBySubmittedAtDesc(ApplicationStatus status);
    long countByStatus(ApplicationStatus status);
}
