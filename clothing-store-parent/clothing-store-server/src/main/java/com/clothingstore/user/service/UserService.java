package com.clothingstore.user.service;

import com.clothingstore.user.entity.UserDO;
import com.clothingstore.user.vo.UserVO;

public interface UserService {

    UserDO findByUsername(String username);

    UserDO requireById(Long id);

    UserVO toVO(UserDO user);
}
