package cn.group15.labborrow.service;

import cn.group15.labborrow.dto.EquipmentRequest;
import cn.group15.labborrow.entity.Equipment;

import java.util.List;

public interface EquipmentService {
    List<Equipment> list(String keyword, Long roomId, String status);
    Equipment detail(Long id);
    void create(EquipmentRequest request);
    void update(Long id, EquipmentRequest request);
    void delete(Long id);
}
