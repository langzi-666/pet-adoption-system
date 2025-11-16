package com.petadoption.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petadoption.entity.User;

public interface UserService extends IService<User> {
    User findByUsername(String username);
    User login(String username, String password);
    User register(User user);
}
