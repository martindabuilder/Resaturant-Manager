package bg.tu_varna.ii.restaurantmanager.model.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class ShiftResponseDto {

    private final Long id;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    private final List<Long> waiterIds;
    private final List<String> waiterUsernames;
    private final List<String> waiterNames;

    private final LocalDateTime createdAt;

    public ShiftResponseDto(
            Long id,
            LocalDateTime startTime,
            LocalDateTime endTime,
            List<Long> waiterIds,
            List<String> waiterUsernames,
            List<String> waiterNames,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.waiterIds = waiterIds;
        this.waiterUsernames = waiterUsernames;
        this.waiterNames = waiterNames;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public List<Long> getWaiterIds() {
        return waiterIds;
    }

    public List<String> getWaiterUsernames() {
        return waiterUsernames;
    }

    public List<String> getWaiterNames() {
        return waiterNames;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
