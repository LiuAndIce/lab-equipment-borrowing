package cn.group15.labborrow.mapper;

import cn.group15.labborrow.entity.Equipment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EquipmentMapper {
    List<Equipment> findByCondition(@Param("keyword") String keyword, @Param("roomId") Long roomId,
                                    @Param("status") String status);
    Equipment findDetailById(Long id);
    Equipment findByIdForUpdate(Long id);
    int insert(Equipment equipment);
    int update(Equipment equipment);
    int deleteById(Long id);
    int decreaseAvailable(@Param("id") Long id, @Param("quantity") Integer quantity);
    int increaseAvailable(@Param("id") Long id, @Param("quantity") Integer quantity);
}
