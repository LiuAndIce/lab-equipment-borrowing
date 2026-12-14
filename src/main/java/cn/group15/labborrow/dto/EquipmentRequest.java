package cn.group15.labborrow.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class EquipmentRequest {
    @NotBlank(message = "资产编号不能为空")
    private String assetNo;
    @NotBlank(message = "设备名称不能为空")
    private String name;
    @NotBlank(message = "设备类别不能为空")
    private String category;
    @NotNull(message = "所属实验室不能为空")
    private Long roomId;
    @NotNull(message = "设备总数不能为空")
    @Min(value = 1, message = "设备总数必须大于0")
    private Integer totalQuantity;
    @NotBlank(message = "设备状态不能为空")
    private String status;
    private String description;

    public String getAssetNo() { return assetNo; }
    public void setAssetNo(String assetNo) { this.assetNo = assetNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public Integer getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(Integer totalQuantity) { this.totalQuantity = totalQuantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
