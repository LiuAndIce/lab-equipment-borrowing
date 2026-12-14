package cn.group15.labborrow.mapper;

import cn.group15.labborrow.entity.LabRoom;

import java.util.List;

public interface LabRoomMapper {
    List<LabRoom> findAll();
    LabRoom findById(Long id);
}
