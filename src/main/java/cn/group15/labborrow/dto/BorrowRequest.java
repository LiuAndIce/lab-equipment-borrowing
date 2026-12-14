package cn.group15.labborrow.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class BorrowRequest {
    @NotNull(message = "设备不能为空")
    private Long equipmentId;
    @NotNull(message = "借用数量不能为空")
    @Min(value = 1, message = "借用数量必须大于0")
    private Integer quantity;
    @NotNull(message = "归还日期不能为空")
    @FutureOrPresent(message = "归还日期不能早于今天")
    private LocalDate dueDate;
    private String purpose;

    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}
