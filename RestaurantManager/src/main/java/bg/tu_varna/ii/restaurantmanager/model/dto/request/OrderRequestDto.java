package bg.tu_varna.ii.restaurantmanager.model.dto.request;

import jakarta.validation.constraints.NotNull;

public class OrderRequestDto {
    @NotNull(message = "Table ID is required.")
    private Long tableId;

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }
}

