package com.clothingstore.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.clothingstore.user.entity.UserDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<UserDO> {
}
