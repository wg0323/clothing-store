package com.clothingstore.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.clothingstore.common.exception.BizException;
import com.clothingstore.common.exception.ErrorCode;
import com.clothingstore.user.entity.UserDO;
import com.clothingstore.user.mapper.UserMapper;
import com.clothingstore.user.service.UserService;
import com.clothingstore.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public UserDO findByUsername(String username) {
        return userMapper.selectOne(Wrappers.<UserDO>lambdaQuery()
                .eq(UserDO::getUsername, username)
                .eq(UserDO::getIsDeleted, 0));
    }

    @Override
    public UserDO requireById(Long id) {
        UserDO user = userMapper.selectById(id);
        if (user == null || Integer.valueOf(1).equals(user.getIsDeleted())
                || Integer.valueOf(0).equals(user.getIsEnabled())) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return user;
    }

    @Override
    public UserVO toVO(UserDO user) {
        return new UserVO(user.getId(), user.getUsername(), user.getNickname(), user.getAvatarUrl());
    }
}
