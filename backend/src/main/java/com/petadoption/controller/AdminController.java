package com.petadoption.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petadoption.common.Result;
import com.petadoption.entity.AdminUser;
import com.petadoption.entity.User;
import com.petadoption.entity.Pet;
import com.petadoption.entity.AdoptionApplication;
import com.petadoption.mapper.AdminUserMapper;
import com.petadoption.mapper.UserMapper;
import com.petadoption.mapper.PetMapper;
import com.petadoption.mapper.AdoptionApplicationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {
    
    @Autowired
    private AdminUserMapper adminUserMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PetMapper petMapper;
    
    @Autowired
    private AdoptionApplicationMapper adoptionApplicationMapper;
    
    @PostMapping("/login")
    public Result<AdminUser> login(@RequestBody AdminUser loginAdmin) {
        // 验证输入参数
        if (loginAdmin.getUsername() == null || loginAdmin.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (loginAdmin.getPassword() == null || loginAdmin.getPassword().trim().isEmpty()) {
            return Result.error("密码不能为空");
        }
        
        QueryWrapper<AdminUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginAdmin.getUsername());
        AdminUser admin = adminUserMapper.selectOne(queryWrapper);
        
        if (admin == null) {
            return Result.error("管理员不存在");
        }
        
        // 安全地比较密码，处理 null 值
        String inputPassword = loginAdmin.getPassword();
        String dbPassword = admin.getPassword();
        if (inputPassword == null || dbPassword == null || !inputPassword.equals(dbPassword)) {
            return Result.error("密码错误");
        }
        
        if (admin.getStatus() == 0) {
            return Result.error("账户已被禁用");
        }
        
        admin.setPassword(null); // 不返回密码
        return Result.success("登录成功", admin);
    }
    
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // 统计数据
        Long totalUsers = userMapper.selectCount(new QueryWrapper<User>().eq("status", 1));
        Long totalPets = petMapper.selectCount(new QueryWrapper<Pet>());
        Long availablePets = petMapper.selectCount(new QueryWrapper<Pet>().eq("status", 1));
        Long adoptedPets = petMapper.selectCount(new QueryWrapper<Pet>().eq("status", 3));
        Long pendingApplications = adoptionApplicationMapper.selectCount(new QueryWrapper<AdoptionApplication>().eq("status", 0));
        
        dashboard.put("totalUsers", totalUsers);
        dashboard.put("totalPets", totalPets);
        dashboard.put("availablePets", availablePets);
        dashboard.put("adoptedPets", adoptedPets);
        dashboard.put("pendingApplications", pendingApplications);
        
        return Result.success(dashboard);
    }
    
    @GetMapping("/users")
    public Result<Page<User>> getUserList(@RequestParam(defaultValue = "1") Integer current,
                                         @RequestParam(defaultValue = "10") Integer size,
                                         @RequestParam(required = false) String keyword) {
        Page<User> page = new Page<>(current, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper ->
                wrapper.like("username", keyword)
                       .or()
                       .like("real_name", keyword)
                       .or()
                       .like("email", keyword)
            );
        }
        
        queryWrapper.orderByDesc("create_time");
        Page<User> result = userMapper.selectPage(page, queryWrapper);
        
        // 清除密码字段
        result.getRecords().forEach(user -> user.setPassword(null));
        
        return Result.success(result);
    }
    
    @PutMapping("/users/{id}/status")
    public Result<String> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setStatus(status);
        int result = userMapper.updateById(user);
        if (result > 0) {
            String message = status == 1 ? "用户已启用" : "用户已禁用";
            return Result.success(message);
        }
        return Result.error("操作失败");
    }
    
    @GetMapping("/pets")
    public Result<Page<Pet>> getPetList(@RequestParam(defaultValue = "1") Integer current,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer status) {
        Page<Pet> page = new Page<>(current, size);
        QueryWrapper<Pet> queryWrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper ->
                wrapper.like("name", keyword)
                       .or()
                       .like("type", keyword)
                       .or()
                       .like("breed", keyword)
            );
        }
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("create_time");
        Page<Pet> result = petMapper.selectPage(page, queryWrapper);
        
        return Result.success(result);
    }
    
    @PutMapping("/pets/{id}/status")
    public Result<String> updatePetStatus(@PathVariable Long id, @RequestParam Integer status) {
        Pet pet = petMapper.selectById(id);
        if (pet == null) {
            return Result.error("宠物信息不存在");
        }
        
        pet.setStatus(status);
        int result = petMapper.updateById(pet);
        if (result > 0) {
            String message;
            switch (status) {
                case 0: message = "宠物已下架"; break;
                case 1: message = "宠物已上架"; break;
                case 2: message = "宠物已预约"; break;
                case 3: message = "宠物已领养"; break;
                default: message = "状态更新成功";
            }
            return Result.success(message);
        }
        return Result.error("操作失败");
    }
    
    @DeleteMapping("/pets/{id}")
    public Result<String> deletePet(@PathVariable Long id) {
        Pet pet = petMapper.selectById(id);
        if (pet == null) {
            return Result.error("宠物信息不存在");
        }
        
        // 检查是否有相关的申请
        Long count = adoptionApplicationMapper.selectCount(new QueryWrapper<AdoptionApplication>().eq("pet_id", id));
        if (count > 0) {
            return Result.error("该宠物有相关申请记录，不能删除");
        }
        
        int result = petMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
}
