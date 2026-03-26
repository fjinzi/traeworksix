package com.seckill.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seckill.dto.PageResult;
import com.seckill.dto.UserCreateDTO;
import com.seckill.dto.UserInfoDTO;
import com.seckill.dto.UserLoginDTO;
import com.seckill.dto.UserQueryDTO;
import com.seckill.dto.UserRegisterDTO;
import com.seckill.entity.User;

public interface UserService {
    UserInfoDTO register(UserRegisterDTO dto);
    UserInfoDTO login(UserLoginDTO dto);
    UserInfoDTO getUserInfo(Long userId);
    boolean checkUsernameExists(String username);
    
    PageResult<UserInfoDTO> listUsers(UserQueryDTO query);
    UserInfoDTO createUser(UserCreateDTO dto);
    boolean deleteUser(Long userId);
    User getById(Long userId);
    boolean isAdmin(Long userId);
}
