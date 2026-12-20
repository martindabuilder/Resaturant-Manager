package bg.tu_varna.ii.restaurantmanager.repository;
import bg.tu_varna.ii.restaurantmanager.model.entity.Bill;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByOrder_Id(Long orderId);
    boolean existsByOrder_Id(Long orderId);

    @EntityGraph(attributePaths = {"order", "order.table"})
    @Query("SELECT b FROM Bill b")
    List<Bill> findAllWithOrderAndTable();
}
