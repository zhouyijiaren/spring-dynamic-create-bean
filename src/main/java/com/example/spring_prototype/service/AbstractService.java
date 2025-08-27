package com.example.spring_prototype.service;

import com.example.spring_prototype.annotation.ServiceEnhancement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * 抽象服务实现类，提供基础服务接口的通用实现
 * 使用泛型增强灵活性，支持不同类型的输入和输出数据
 * 
 * @param <I> 输入数据类型
 * @param <O> 输出数据类型
 */
public abstract class AbstractService<I, O> implements BaseService {
    
    // 日志记录器
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    // 服务名称
    private final String serviceName;
    
    // 服务描述
    private final String serviceDescription;

    @Scheduled(fixedRate = 10000)
    public void scheduleTask() {
        logger.info("Scheduled task is running");
    }
    
    /**
     * 构造方法
     * @param serviceName 服务名称
     * @param serviceDescription 服务描述
     */
    protected AbstractService(String serviceName, String serviceDescription) {
        this.serviceName = serviceName;
        this.serviceDescription = serviceDescription;
    }
    
    /**
     * 通用的execute方法实现，处理异常捕获和日志记录
     * @param data 输入数据
     * @return 执行结果
     */
    @Override
    @SuppressWarnings("unchecked")
    @ServiceEnhancement({ServiceEnhancement.EnhancementType.LOGGING, ServiceEnhancement.EnhancementType.TRANSACTION})
    public Object execute(Object data) {
        logger.info("开始执行服务: {}", serviceName);
        
        try {
            // 验证输入数据
            if (!validate(data)) {
                logger.error("输入数据验证失败: {}", data);
                throw new IllegalArgumentException("Invalid data: " + data);
            }
            
            // 执行具体的业务逻辑
            O result = doExecute((I) data);
            
            logger.info("服务执行成功: {}, 结果: {}", serviceName, result);
            return result;
        } catch (Exception e) {
            logger.error("服务执行失败: {}", serviceName, e);
            throw new RuntimeException("Service execution failed: " + serviceName, e);
        }
    }
    
    /**
     * 由具体子类实现的业务逻辑方法
     * @param data 输入数据
     * @return 执行结果
     */
    protected abstract O doExecute(I data);
    
    /**
     * 获取服务名称
     * @return 服务名称
     */
    @Override
    public String getServiceName() {
        return serviceName;
    }
    
    /**
     * 获取服务描述
     * @return 服务描述
     */
    @Override
    public String getServiceDescription() {
        return serviceDescription;
    }
    
    /**
     * 通用的验证方法实现，检查数据是否为null
     * 子类可以根据需要重写此方法
     * @param data 输入数据
     * @return 是否有效
     */
    @Override
    public boolean validate(Object data) {
        return data != null;
    }
}