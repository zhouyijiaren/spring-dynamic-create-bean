package com.example.spring_prototype.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * AOP配置类，用于启用Spring的AOP功能
 */
@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
    // 启用AspectJ自动代理，允许Spring处理带有@Aspect注解的切面类
    // 此配置会自动代理带有注解的bean，使其能够被切面拦截
}