package com.example.spring_prototype.service;

/**
 * 基础服务接口，定义所有服务实现需要遵循的方法规范
 */
public interface BaseService {
    
    /**
     * 执行服务的核心业务逻辑
     * @param data 输入数据
     * @return 执行结果
     */
    Object execute(Object data);
    
    /**
     * 获取服务名称
     * @return 服务名称
     */
    String getServiceName();
    
    /**
     * 获取服务描述
     * @return 服务描述
     */
    String getServiceDescription();
    
    /**
     * 验证输入数据是否有效
     * @param data 输入数据
     * @return 是否有效
     */
    boolean validate(Object data);
}