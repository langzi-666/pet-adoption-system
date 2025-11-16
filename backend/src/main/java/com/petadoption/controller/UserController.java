package com.petadoption.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.petadoption.common.Result;
import com.petadoption.entity.User;
import com.petadoption.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@CrossOrigin
public class UserController {
    
    @Autowired
    private UserMapper userMapper;
    
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            // 验证输入参数
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                return Result.error("密码不能为空");
            }
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                return Result.error("邮箱不能为空");
            }
            
            // 检查用户名是否存在
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", user.getUsername());
            User existUser = userMapper.selectOne(queryWrapper);
            if (existUser != null) {
                return Result.error("用户名已存在");
            }
            
            // 检查邮箱是否存在
            queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("email", user.getEmail());
            existUser = userMapper.selectOne(queryWrapper);
            if (existUser != null) {
                return Result.error("邮箱已存在");
            }
            
            // 直接使用明文密码
            user.setStatus(1);
            
            int result = userMapper.insert(user);
            if (result > 0) {
                user.setPassword(null); // 不返回密码
                return Result.success("注册成功", user);
            }
            return Result.error("注册失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("注册失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/login")
    public Result<User> login(@RequestBody User loginUser) {
        try {
            // 验证输入参数
            if (loginUser.getUsername() == null || loginUser.getUsername().trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (loginUser.getPassword() == null || loginUser.getPassword().trim().isEmpty()) {
                return Result.error("密码不能为空");
            }
            
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", loginUser.getUsername());
            User user = userMapper.selectOne(queryWrapper);
            
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 安全地比较密码，处理 null 值
            String inputPassword = loginUser.getPassword();
            String dbPassword = user.getPassword();
            if (inputPassword == null || dbPassword == null || !inputPassword.equals(dbPassword)) {
                return Result.error("密码错误");
            }
            
            if (user.getStatus() == null || user.getStatus() == 0) {
                return Result.error("账户已被禁用");
            }
            
            user.setPassword(null); // 不返回密码
            return Result.success("登录成功", user);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("登录失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null); // 不返回密码
        return Result.success(user);
    }
    
    @PutMapping("/{id}")
    public Result<User> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        // 如果密码为空，则不更新密码
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(null); // 不更新密码
        }
        
        int result = userMapper.updateById(user);
        if (result > 0) {
            user.setPassword(null); // 不返回密码
            return Result.success("更新成功", user);
        }
        return Result.error("更新失败");
    }
}
