package com.petadoption.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        logger.error("发生异常:", e);
        
        // 数据库相关异常
        if (e instanceof DataAccessException) {
            return Result.error("数据库操作失败: " + e.getMessage());
        }
        
        // 空指针异常
        if (e instanceof NullPointerException) {
            return Result.error("数据异常，请检查输入参数");
        }
        
        // 其他异常
        return Result.error("服务器内部错误: " + e.getMessage());
    }
}

