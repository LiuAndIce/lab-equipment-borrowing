package cn.group15.labborrow.service.impl;

import cn.group15.labborrow.dto.BorrowRequest;
import cn.group15.labborrow.entity.BorrowRecord;
import cn.group15.labborrow.entity.Equipment;
import cn.group15.labborrow.exception.BusinessException;
import cn.group15.labborrow.mapper.BorrowRecordMapper;
import cn.group15.labborrow.mapper.EquipmentMapper;
import cn.group15.labborrow.mapper.UserMapper;
import cn.group15.labborrow.service.BorrowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowServiceImpl implements BorrowService {
    private final BorrowRecordMapper borrowRecordMapper;
    private final EquipmentMapper equipmentMapper;
    private final UserMapper userMapper;

    public BorrowServiceImpl(BorrowRecordMapper borrowRecordMapper, EquipmentMapper equipmentMapper, UserMapper userMapper) {
        this.borrowRecordMapper = borrowRecordMapper;
        this.equipmentMapper = equipmentMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public void borrow(Long borrowerId, BorrowRequest request) {
        if (userMapper.findById(borrowerId) == null) throw new BusinessException("借用人不存在");
        Equipment equipment = equipmentMapper.findByIdForUpdate(request.getEquipmentId());
        if (equipment == null) throw new BusinessException("设备不存在");
        if (!"AVAILABLE".equals(equipment.getStatus())) throw new BusinessException("设备当前不可借用");
        if (equipment.getAvailableQuantity() < request.getQuantity()) throw new BusinessException("可借数量不足");
        BorrowRecord record = new BorrowRecord();
        record.setEquipmentId(request.getEquipmentId());
        record.setBorrowerId(borrowerId);
        record.setQuantity(request.getQuantity());
        record.setDueDate(request.getDueDate());
        record.setPurpose(request.getPurpose());
        record.setStatus("BORROWED");
        borrowRecordMapper.insert(record);
        if (equipmentMapper.decreaseAvailable(request.getEquipmentId(), request.getQuantity()) != 1) {
            throw new BusinessException("更新库存失败，请重试");
        }
    }

    @Override
    @Transactional
    public void returnEquipment(Long recordId, Long operatorId) {
        BorrowRecord record = borrowRecordMapper.findById(recordId);
        if (record == null) throw new BusinessException("借用记录不存在");
        if (!"BORROWED".equals(record.getStatus())) throw new BusinessException("该记录已经归还");
        if (!operatorId.equals(record.getBorrowerId()) && !"ADMIN".equals(userMapper.findById(operatorId).getRole())) {
            throw new BusinessException("只有借用人或管理员可以归还");
        }
        if (borrowRecordMapper.markReturned(recordId) != 1) throw new BusinessException("更新借用记录失败");
        if (equipmentMapper.increaseAvailable(record.getEquipmentId(), record.getQuantity()) != 1) {
            throw new BusinessException("恢复库存失败，请联系管理员");
        }
    }

    @Override
    public List<BorrowRecord> list(String status, Long borrowerId) {
        return borrowRecordMapper.findByCondition(status, borrowerId);
    }
}
