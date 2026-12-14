package cn.group15.labborrow.mapper;

import cn.group15.labborrow.entity.BorrowRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BorrowRecordMapper {
    int insert(BorrowRecord record);
    List<BorrowRecord> findByCondition(@Param("status") String status, @Param("borrowerId") Long borrowerId);
    BorrowRecord findById(Long id);
    int markReturned(@Param("id") Long id);
}
