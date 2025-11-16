package com.petadoption.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("adoption_applications")
public class AdoptionApplication {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private Long petId;
    
    private Long userId;
    
    private String applicantName;
    
    private String applicantPhone;
    
    private String applicantWechat;
    
    private String applicantAddress;
    
    private String experience;
    
    private String reason;
    
    private String livingCondition;
    
    private String familyMembers;
    
    private LocalDateTime applicationTime;
    
    private Integer status;
    
    private String adminRemark;
    
    private LocalDateTime reviewTime;
    
    private Long reviewedBy;
}
