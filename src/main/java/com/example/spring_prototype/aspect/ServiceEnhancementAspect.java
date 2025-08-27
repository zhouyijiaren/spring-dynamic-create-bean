package com.example.spring_prototype.aspect;

import com.example.spring_prototype.annotation.ServiceEnhancement;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 服务增强切面，用于实现对服务方法的增强处理
 */
@Aspect
@Component
public class ServiceEnhancementAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(ServiceEnhancementAspect.class);
    
    /**
     * 定义切点，匹配所有带有@ServiceEnhancement注解的方法
     */
    @Pointcut("@annotation(com.example.spring_prototype.annotation.ServiceEnhancement)")
    public void serviceEnhancementPointcut() {
        // 切点定义，无需实现
    }
    
    /**
     * 环绕通知，拦截带有@ServiceEnhancement注解的方法
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 方法执行异常
     */
    @Around("serviceEnhancementPointcut()")
    public Object enhanceService(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取ServiceEnhancement注解
        ServiceEnhancement enhancement = method.getAnnotation(ServiceEnhancement.class);
        
        // 获取目标类名和方法名
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = method.getName();
        
        // 获取参数
        Object[] args = joinPoint.getArgs();
        
        logger.info("开始增强服务方法: {}.{}，参数: {}", className, methodName, Arrays.toString(args));
        
        long startTime = System.currentTimeMillis();
        Object result = null;
        
        try {
            // 根据增强类型执行相应的增强逻辑
            for (ServiceEnhancement.EnhancementType type : enhancement.value()) {
                switch (type) {
                    case LOGGING:
                        // 日志增强已经在切面中实现
                        break;
                    case CACHE:
                        // 这里可以实现缓存逻辑
                        logger.debug("执行缓存增强: {}.{}", className, methodName);
                        break;
                    case TRANSACTION:
                        // 这里可以实现事务逻辑
                        logger.debug("执行事务增强: {}.{}", className, methodName);
                        break;
                    case SECURITY:
                        // 这里可以实现安全验证逻辑
                        logger.debug("执行安全增强: {}.{}", className, methodName);
                        break;
                    case VALIDATION:
                        // 这里可以实现参数验证逻辑
                        logger.debug("执行验证增强: {}.{}", className, methodName);
                        break;
                    default:
                        logger.warn("未知的增强类型: {}", type);
                }
            }
            
            // 执行原方法
            result = joinPoint.proceed();
            
            long endTime = System.currentTimeMillis();
            logger.info("服务方法执行完成: {}.{}，耗时: {}ms，结果: {}", 
                    className, methodName, (endTime - startTime), result);
            
            return result;
        } catch (Exception e) {
            logger.error("服务方法执行异常: {}.{}", className, methodName, e);
            throw e;
        }
    }
}