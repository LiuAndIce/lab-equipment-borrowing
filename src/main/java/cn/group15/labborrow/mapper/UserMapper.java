package cn.group15.labborrow.mapper;

import cn.group15.labborrow.entity.User;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {
    User findByLogin(@Param("username") String username);
    User findById(@Param("id") Long id);
}
