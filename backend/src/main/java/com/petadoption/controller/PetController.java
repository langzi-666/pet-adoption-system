package com.petadoption.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petadoption.common.Result;
import com.petadoption.entity.Pet;
import com.petadoption.mapper.PetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pets")
@CrossOrigin
public class PetController {
    
    @Autowired
    private PetMapper petMapper;
    
    @GetMapping("/list")
    public Result<Page<Pet>> list(@RequestParam(defaultValue = "1") Integer current,
                                  @RequestParam(defaultValue = "10") Integer size,
                                  @RequestParam(required = false) String type,
                                  @RequestParam(required = false) String location) {
        try {
            Page<Pet> page = new Page<>(current, size);
            QueryWrapper<Pet> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("status", 1);
            
            if (type != null && !type.isEmpty()) {
                queryWrapper.eq("type", type);
            }
            if (location != null && !location.isEmpty()) {
                queryWrapper.like("location", location);
            }
            
            queryWrapper.orderByDesc("create_time");
            
            Page<Pet> result = petMapper.selectPage(page, queryWrapper);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取宠物列表失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public Result<Pet> getById(@PathVariable Long id) {
        Pet pet = petMapper.selectById(id);
        if (pet == null) {
            return Result.error("宠物不存在");
        }
        return Result.success(pet);
    }
    
    @PostMapping
    public Result<Pet> save(@RequestBody Pet pet) {
        // 验证必填字段
        if (pet.getName() == null || pet.getName().trim().isEmpty()) {
            return Result.error("宠物名字不能为空");
        }
        if (pet.getType() == null || pet.getType().trim().isEmpty()) {
            return Result.error("宠物类型不能为空");
        }
        if (pet.getAge() == null || pet.getAge() < 0) {
            return Result.error("请输入有效的年龄");
        }
        if (pet.getLocation() == null || pet.getLocation().trim().isEmpty()) {
            return Result.error("所在地区不能为空");
        }
        if (pet.getContactPhone() == null || pet.getContactPhone().trim().isEmpty()) {
            return Result.error("联系电话不能为空");
        }
        
        pet.setStatus(1); // 待领养状态
        if (pet.getVaccination() == null) pet.setVaccination(0);
        if (pet.getSterilization() == null) pet.setSterilization(0);
        if (pet.getHealthStatus() == null) pet.setHealthStatus("健康");
        
        int result = petMapper.insert(pet);
        if (result > 0) {
            return Result.success("发布成功", pet);
        }
        return Result.error("发布失败");
    }
    
    @PutMapping("/{id}")
    public Result<Pet> update(@PathVariable Long id, @RequestBody Pet pet) {
        pet.setId(id);
        int result = petMapper.updateById(pet);
        if (result > 0) {
            return Result.success("更新成功", pet);
        }
        return Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        int result = petMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
}
