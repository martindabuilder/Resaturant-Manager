package bg.tu_varna.ii.restaurantmanager.model.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class TableRequestDto {
    @NotNull(message = "Table number is required.")
    @Positive(message = "Table number must be greater than 0.")
    private Integer tableNumber;

    @NotNull(message = "Capacity is required.")
    @Positive(message = "Capacity must be greater than 0.")
    private Integer capacity;

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
}
