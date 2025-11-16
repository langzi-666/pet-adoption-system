package com.petadoption.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petadoption.common.Result;
import com.petadoption.entity.AdoptionApplication;
import com.petadoption.entity.Pet;
import com.petadoption.mapper.AdoptionApplicationMapper;
import com.petadoption.mapper.PetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/adoption")
@CrossOrigin
public class AdoptionApplicationController {
    
    @Autowired
    private AdoptionApplicationMapper adoptionApplicationMapper;
    
    @Autowired
    private PetMapper petMapper;
    
    @PostMapping("/apply")
    public Result<AdoptionApplication> apply(@RequestBody AdoptionApplication application) {
        // 检查宠物是否存在且可领养
        Pet pet = petMapper.selectById(application.getPetId());
        if (pet == null) {
            return Result.error("宠物不存在");
        }
        if (pet.getStatus() != 1) {
            return Result.error("该宠物不可领养");
        }
        
        // 检查用户是否已经申请过该宠物
        QueryWrapper<AdoptionApplication> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("pet_id", application.getPetId())
                   .eq("user_id", application.getUserId())
                   .ne("status", 2); // 不是被拒绝的状态
        
        AdoptionApplication existApplication = adoptionApplicationMapper.selectOne(queryWrapper);
        if (existApplication != null) {
            return Result.error("您已经申请过该宠物的领养");
        }
        
        // 设置申请信息
        application.setApplicationTime(LocalDateTime.now());
        application.setStatus(0); // 待审核
        
        int result = adoptionApplicationMapper.insert(application);
        if (result > 0) {
            // 更新宠物状态为已预约
            pet.setStatus(2);
            petMapper.updateById(pet);
            
            return Result.success("申请提交成功，请等待审核", application);
        }
        return Result.error("申请提交失败");
    }
    
    @GetMapping("/my/{userId}")
    public Result<Page<AdoptionApplication>> getMyApplications(@PathVariable Long userId,
                                                             @RequestParam(defaultValue = "1") Integer current,
                                                             @RequestParam(defaultValue = "10") Integer size) {
        Page<AdoptionApplication> page = new Page<>(current, size);
        QueryWrapper<AdoptionApplication> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("application_time");
        
        Page<AdoptionApplication> result = adoptionApplicationMapper.selectPage(page, queryWrapper);
        return Result.success(result);
    }
    
    @GetMapping("/list")
    public Result<Page<AdoptionApplication>> getApplicationList(@RequestParam(defaultValue = "1") Integer current,
                                                              @RequestParam(defaultValue = "10") Integer size,
                                                              @RequestParam(required = false) Integer status) {
        Page<AdoptionApplication> page = new Page<>(current, size);
        QueryWrapper<AdoptionApplication> queryWrapper = new QueryWrapper<>();
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("application_time");
        
        Page<AdoptionApplication> result = adoptionApplicationMapper.selectPage(page, queryWrapper);
        return Result.success(result);
    }
    
    @PutMapping("/review/{id}")
    public Result<AdoptionApplication> reviewApplication(@PathVariable Long id, 
                                                       @RequestParam Integer status,
                                                       @RequestParam(required = false) String remark,
                                                       @RequestParam Long reviewerId) {
        AdoptionApplication application = adoptionApplicationMapper.selectById(id);
        if (application == null) {
            return Result.error("申请不存在");
        }
        
        if (application.getStatus() != 0) {
            return Result.error("该申请已经审核过了");
        }
        
        // 更新申请状态
        application.setStatus(status);
        application.setAdminRemark(remark);
        application.setReviewTime(LocalDateTime.now());
        application.setReviewedBy(reviewerId);
        
        int result = adoptionApplicationMapper.updateById(application);
        if (result > 0) {
            // 更新宠物状态
            Pet pet = petMapper.selectById(application.getPetId());
            if (pet != null) {
                if (status == 1) {
                    // 审核通过，标记为已领养
                    pet.setStatus(3);
                } else if (status == 2) {
                    // 审核拒绝，恢复为待领养状态
                    pet.setStatus(1);
                }
                petMapper.updateById(pet);
            }
            
            String message = status == 1 ? "审核通过" : "审核拒绝";
            return Result.success(message, application);
        }
        return Result.error("审核失败");
    }
    
    @GetMapping("/{id}")
    public Result<AdoptionApplication> getApplicationDetail(@PathVariable Long id) {
        AdoptionApplication application = adoptionApplicationMapper.selectById(id);
        if (application == null) {
            return Result.error("申请不存在");
        }
        return Result.success(application);
    }
    
    @DeleteMapping("/{id}")
    public Result<String> cancelApplication(@PathVariable Long id, @RequestParam Long userId) {
        AdoptionApplication application = adoptionApplicationMapper.selectById(id);
        if (application == null) {
            return Result.error("申请不存在");
        }
        
        if (!application.getUserId().equals(userId)) {
            return Result.error("无权取消此申请");
        }
        
        if (application.getStatus() != 0) {
            return Result.error("只能取消待审核的申请");
        }
        
        int result = adoptionApplicationMapper.deleteById(id);
        if (result > 0) {
            // 恢复宠物状态
            Pet pet = petMapper.selectById(application.getPetId());
            if (pet != null && pet.getStatus() == 2) {
                pet.setStatus(1); // 恢复为待领养
                petMapper.updateById(pet);
            }
            
            return Result.success("申请已取消");
        }
        return Result.error("取消失败");
    }
}
