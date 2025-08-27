package com.example.spring_prototype.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 服务增强注解，用于标记需要进行增强处理的服务方法
 * 可以配置增强的类型和优先级
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ServiceEnhancement {
    
    /**
     * 增强类型，支持多个增强类型
     */
    EnhancementType[] value() default EnhancementType.LOGGING;
    
    /**
     * 优先级，数字越小优先级越高
     */
    int priority() default 100;
    
    /**
     * 增强类型枚举
     */
    enum EnhancementType {
        LOGGING,       // 日志增强
        CACHE,         // 缓存增强
        TRANSACTION,   // 事务增强
        SECURITY,      // 安全增强
        VALIDATION     // 验证增强
    }
}