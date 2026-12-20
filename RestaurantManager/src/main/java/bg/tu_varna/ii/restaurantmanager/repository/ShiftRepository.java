package bg.tu_varna.ii.restaurantmanager.repository;

import bg.tu_varna.ii.restaurantmanager.model.entity.Shift;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {

    @EntityGraph(attributePaths = {"waiters"})
    List<Shift> findAll();

    @EntityGraph(attributePaths = {"waiters"})
    List<Shift> findByWaiters_Id(Long waiterId);

    @Query("""
            SELECT DISTINCT s
            FROM Shift s
            JOIN FETCH s.waiters w
            WHERE w.role = :role
            AND w.enabled = true
            AND s.startTime <= :currentTime
            AND s.endTime > :currentTime
            """)
    List<Shift> findActiveShifts(
            @Param("currentTime") LocalDateTime currentTime,
            @Param("role") Role role
    );
}
