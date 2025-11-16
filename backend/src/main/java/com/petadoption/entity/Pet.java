package com.petadoption.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("pets")
public class Pet {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String type;
    
    private String breed;
    
    private Integer age;
    
    private Integer gender;
    
    private String color;
    
    private BigDecimal weight;
    
    private String healthStatus;
    
    private Integer vaccination;
    
    private Integer sterilization;
    
    private String description;
    
    private String photos;
    
    private String location;
    
    private String contactPhone;
    
    private String contactWechat;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Long createdBy;
}
