package com.example.spring_prototype.factory;

import com.example.spring_prototype.enums.ServiceType;
import com.example.spring_prototype.service.AbstractService;
import com.example.spring_prototype.service.BaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 服务工厂类，负责根据服务类型枚举获取对应的服务实现
 */
@Component
public class ServiceFactory {
    
    private List<BaseService> services;
    
    // 注入动态服务生成器
    @Autowired
    private DynamicServiceGenerator dynamicServiceGenerator;

    @Autowired
    private DynamicServiceGeneratorV2 dynamicServiceGenerator2;
    
    // 存储服务名称到服务实现的映射
    private final Map<String, BaseService> serviceMap = new HashMap<>();
    
    /**
     * 初始化方法，在Spring容器启动后执行
     * 将所有服务实现注册到serviceMap中
     */
    @PostConstruct
    public void init() {
        createDynamicService(
                    "test",
                    "test",
                    data -> {
                        // 简单实现，实际项目中可能需要更复杂的逻辑
                        return "动态服务[" + "test" + "]已处理请求: " + data;
                    },
                    data -> data != null
            );
        dynamicServiceGenerator2.createService(
                    "test2",
                    "test2",
                    data -> {
                        // 简单实现，实际项目中可能需要更复杂的逻辑
                        return "动态服务[" + "test2" + "]已处理请求: " + data;
                    },
                    data -> data != null
            );
    }
    
    /**
     * 根据服务类型获取对应的服务实现
     * @param serviceType 服务类型枚举
     * @return 对应的服务实现
     * @throws IllegalArgumentException 当找不到对应的服务实现时抛出异常
     */
    public BaseService getService(ServiceType serviceType) {
        if (serviceType == null) {
            throw new IllegalArgumentException("ServiceType cannot be null");
        }
        
        return getServiceByName(serviceType.getName());
    }
    
    /**
     * 根据服务名称获取对应的服务实现
     * 优先检查动态服务，然后检查常规服务
     * @param serviceName 服务名称
     * @return 对应的服务实现
     * @throws IllegalArgumentException 当找不到对应的服务实现时抛出异常
     */
    public BaseService getServiceByName(String serviceName) {
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Service name cannot be empty");
        }
        
        // 优先检查动态服务
        AbstractService<?, ?> dynamicService = dynamicServiceGenerator.getDynamicService(serviceName);
        if (dynamicService != null) {
            return dynamicService;
        }
        
        // 然后检查常规服务
        BaseService service = serviceMap.get(serviceName);
        if (service == null) {
            throw new IllegalArgumentException("No service found with name: " + serviceName);
        }
        
        return service;
    }
    
    /**
     * 获取所有可用的服务名称
     * @return 所有服务名称的列表
     */
    public List<String> getAllServiceNames() {
        // 合并常规服务和动态服务的名称
        return Stream.concat(
                serviceMap.keySet().stream(),
                dynamicServiceGenerator.getDynamicServices().keySet().stream()
        ).collect(Collectors.toList());
    }
    
    /**
     * 获取服务数量
     * @return 服务数量
     */
    public int getServiceCount() {
        return serviceMap.size() + dynamicServiceGenerator.getDynamicServices().size();
    }
    
    /**
     * 动态创建一个服务并注册到工厂中
     * @param serviceName 服务名称
     * @param serviceDescription 服务描述
     * @param executeFunction 服务的核心业务逻辑函数
     * @return 创建的服务实例
     */
    public BaseService createDynamicService(
            String serviceName,
            String serviceDescription,
            Function<Object, Object> executeFunction) {
        
        // 使用默认的验证函数
        return createDynamicService(serviceName, serviceDescription, executeFunction, data -> data != null);
    }
    
    /**
     * 动态创建一个服务并注册到工厂中
     * @param serviceName 服务名称
     * @param serviceDescription 服务描述
     * @param executeFunction 服务的核心业务逻辑函数
     * @param validateFunction 数据验证函数
     * @return 创建的服务实例
     */
    public BaseService createDynamicService(
            String serviceName,
            String serviceDescription,
            Function<Object, Object> executeFunction,
            Function<Object, Boolean> validateFunction) {
        
        return dynamicServiceGenerator.createService(
                serviceName,
                serviceDescription,
                executeFunction,
                validateFunction
        );
    }
    
    /**
     * 移除动态创建的服务
     * @param serviceName 服务名称
     */
    public void removeDynamicService(String serviceName) {
        dynamicServiceGenerator.removeDynamicService(serviceName);
    }
    
    /**
     * 获取所有动态创建的服务
     * @return 动态服务映射
     */
    public Map<String, AbstractService<?, ?>> getDynamicServices() {
        return dynamicServiceGenerator.getDynamicServices();
    }
}