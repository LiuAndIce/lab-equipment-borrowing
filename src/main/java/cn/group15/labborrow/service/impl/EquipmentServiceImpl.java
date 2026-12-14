package cn.group15.labborrow.service.impl;

import cn.group15.labborrow.dto.EquipmentRequest;
import cn.group15.labborrow.entity.Equipment;
import cn.group15.labborrow.exception.BusinessException;
import cn.group15.labborrow.mapper.EquipmentMapper;
import cn.group15.labborrow.mapper.LabRoomMapper;
import cn.group15.labborrow.service.EquipmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {
    private final EquipmentMapper equipmentMapper;
    private final LabRoomMapper labRoomMapper;

    public EquipmentServiceImpl(EquipmentMapper equipmentMapper, LabRoomMapper labRoomMapper) {
        this.equipmentMapper = equipmentMapper;
        this.labRoomMapper = labRoomMapper;
    }

    @Override
    public List<Equipment> list(String keyword, Long roomId, String status) {
        return equipmentMapper.findByCondition(keyword, roomId, status);
    }

    @Override
    public Equipment detail(Long id) {
        Equipment equipment = equipmentMapper.findDetailById(id);
        if (equipment == null) throw new BusinessException("设备不存在");
        return equipment;
    }

    @Override
    @Transactional
    public void create(EquipmentRequest request) {
        if (labRoomMapper.findById(request.getRoomId()) == null) throw new BusinessException("实验室不存在");
        Equipment equipment = new Equipment();
        copy(request, equipment);
        equipment.setAvailableQuantity(request.getTotalQuantity());
        equipmentMapper.insert(equipment);
    }

    @Override
    @Transactional
    public void update(Long id, EquipmentRequest request) {
        Equipment old = equipmentMapper.findByIdForUpdate(id);
        if (old == null) throw new BusinessException("设备不存在");
        if (labRoomMapper.findById(request.getRoomId()) == null) throw new BusinessException("实验室不存在");
        int borrowed = old.getTotalQuantity() - old.getAvailableQuantity();
        if (request.getTotalQuantity() < borrowed) throw new BusinessException("设备总数不能少于已借出数量");
        Equipment equipment = new Equipment();
        copy(request, equipment);
        equipment.setId(id);
        equipment.setAvailableQuantity(request.getTotalQuantity() - borrowed);
        equipmentMapper.update(equipment);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Equipment equipment = equipmentMapper.findByIdForUpdate(id);
        if (equipment == null) throw new BusinessException("设备不存在");
        if (!equipment.getAvailableQuantity().equals(equipment.getTotalQuantity())) {
            throw new BusinessException("设备存在未归还借用记录，不能删除");
        }
        equipmentMapper.deleteById(id);
    }

    private void copy(EquipmentRequest request, Equipment equipment) {
        equipment.setAssetNo(request.getAssetNo());
        equipment.setName(request.getName());
        equipment.setCategory(request.getCategory());
        equipment.setRoomId(request.getRoomId());
        equipment.setTotalQuantity(request.getTotalQuantity());
        equipment.setStatus(request.getStatus());
        equipment.setDescription(request.getDescription());
    }
}
