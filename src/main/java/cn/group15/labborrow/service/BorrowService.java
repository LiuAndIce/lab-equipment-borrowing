package cn.group15.labborrow.service;

import cn.group15.labborrow.dto.BorrowRequest;
import cn.group15.labborrow.entity.BorrowRecord;

import java.util.List;

public interface BorrowService {
    void borrow(Long borrowerId, BorrowRequest request);
    void returnEquipment(Long recordId, Long operatorId);
    List<BorrowRecord> list(String status, Long borrowerId);
}
