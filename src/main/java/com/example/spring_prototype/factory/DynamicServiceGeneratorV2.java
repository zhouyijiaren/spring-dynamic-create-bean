package com.example.spring_prototype.factory;

import com.example.spring_prototype.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * 动态服务生成器V2版本
 * 使用BeanDefinitionRegistryPostProcessor接口实现
 * 提供与V1版本相同的功能，但实现方式不同
 */
@Component
public class DynamicServiceGeneratorV2 implements ApplicationContextAware, BeanDefinitionRegistryPostProcessor {

    // Spring应用上下文
    private ApplicationContext applicationContext;
    
    // 存储动态创建的服务实例
    private final Map<String, AbstractService<?, ?>> dynamicServices = new ConcurrentHashMap<>();
    
    // 存储待注册的Bean定义
    private final Map<String, BeanDefinitionBuilder> pendingBeanDefinitions = new ConcurrentHashMap<>();
    
    private static final Logger logger = LoggerFactory.getLogger(DynamicServiceGeneratorV2.class);
    
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 动态创建一个服务实例
     * 与V1版本相同的接口，方便替换使用
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public AbstractService createService(
            String serviceName, 
            String serviceDescription, 
            Function<Object, Object> executeFunction, 
            Function<Object, Boolean> validateFunction) {
        
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Service name cannot be empty");
        }
        
        if (executeFunction == null) {
            throw new IllegalArgumentException("Execute function cannot be null");
        }
        
        // 创建一个final的本地变量来存储validateFunction的值
        final Function<Object, Boolean> finalValidateFunction;
        if (validateFunction == null) {
            finalValidateFunction = data -> data != null; // 默认验证逻辑
        } else {
            finalValidateFunction = validateFunction;
        }
        
        // 创建一个匿名内部类实现AbstractService
        AbstractService<Object, Object> dynamicService = new AbstractService<Object, Object>(serviceName, serviceDescription) {
            @Override
            protected Object doExecute(Object data) {
                return executeFunction.apply(data);
            }
            
            @Override
            public boolean validate(Object data) {
                return finalValidateFunction.apply(data);
            }
        };
        
        // 将动态服务注册到Spring容器中
        registerServiceInSpringContainer(serviceName, dynamicService);
        
        // 存储创建的服务
        dynamicServices.put(serviceName, dynamicService);
        logger.info("动态创建服务(V2): {}", serviceName);
        
        return dynamicService;
    }
    
    /**
     * 获取所有动态创建的服务
     */
    public Map<String, AbstractService<?, ?>> getDynamicServices() {
        return new ConcurrentHashMap<>(dynamicServices);
    }
    
    /**
     * 根据服务名称获取动态创建的服务
     */
    public AbstractService<?, ?> getDynamicService(String serviceName) {
        return dynamicServices.get(serviceName);
    }
    
    /**
     * 移除动态创建的服务
     */
    public void removeDynamicService(String serviceName) {
        if (serviceName != null) {
            // 从Spring容器中移除服务
            unregisterServiceFromSpringContainer(serviceName);
            
            // 从本地缓存中移除服务
            dynamicServices.remove(serviceName);
            logger.info("移除动态服务(V2): {}", serviceName);
        }
    }
    
    /**
     * 将服务注册到Spring容器中
     * 使用BeanDefinitionRegistryPostProcessor的方式
     */
    private void registerServiceInSpringContainer(String beanName, AbstractService<?, ?> service) {
        if (applicationContext == null) {
            logger.warn("Spring容器未初始化，无法将服务注册到Spring容器中(V2): {}", beanName);
            return;
        }
        
        try {
            DefaultListableBeanFactory beanFactory = (DefaultListableBeanFactory) ((org.springframework.context.support.AbstractApplicationContext) applicationContext).getBeanFactory();
            
            // 如果bean已存在，则先移除
            if (beanFactory.containsBean(beanName)) {
                beanFactory.removeBeanDefinition(beanName);
            }
            
            // 创建bean定义
            BeanDefinitionBuilder builder = BeanDefinitionBuilder.genericBeanDefinition(service.getClass());
            builder.setScope(BeanDefinition.SCOPE_SINGLETON);
            
            // 注册bean定义
            BeanDefinition beanDefinition = builder.getBeanDefinition();
            beanFactory.registerBeanDefinition(beanName, beanDefinition);
            
            // 手动注册实例
            beanFactory.registerSingleton(beanName, service);
            
            // 使用Spring的AutowireCapableBeanFactory处理所有注解
            // 这与V1版本的改进版本相同，但在此V2版本中作为备用机制
            org.springframework.beans.factory.config.AutowireCapableBeanFactory autowireCapableBeanFactory = applicationContext.getAutowireCapableBeanFactory();
            autowireCapableBeanFactory.initializeBean(service, beanName);
            
            logger.info("服务已注册到Spring容器(V2): {}", beanName);
        } catch (Exception e) {
            logger.error("注册服务到Spring容器失败(V2): {}", beanName, e);
        }
    }
    
    /**
     * 从Spring容器中移除服务
     */
    private void unregisterServiceFromSpringContainer(String beanName) {
        if (applicationContext == null) {
            return;
        }
        
        try {
            DefaultListableBeanFactory beanFactory = (DefaultListableBeanFactory) ((org.springframework.context.support.AbstractApplicationContext) applicationContext).getBeanFactory();
            
            if (beanFactory.containsBeanDefinition(beanName)) {
                beanFactory.removeBeanDefinition(beanName);
                logger.info("服务已从Spring容器中移除(V2): {}", beanName);
            }
        } catch (Exception e) {
            logger.error("从Spring容器中移除服务失败(V2): {}", beanName, e);
        }
    }
    
    /**
     * BeanDefinitionRegistryPostProcessor接口方法
     * 在Spring容器初始化期间处理Bean定义
     */
    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
        // 这个方法在Spring容器启动早期调用
        // 这里可以注册一些预定义的Bean定义
        logger.info("开始处理Bean定义注册(V2)");
        
        // 处理之前通过registerServiceDefinition方法添加的待注册Bean定义
        for (Map.Entry<String, BeanDefinitionBuilder> entry : pendingBeanDefinitions.entrySet()) {
            String beanName = entry.getKey();
            BeanDefinitionBuilder builder = entry.getValue();
            
            if (!registry.containsBeanDefinition(beanName)) {
                registry.registerBeanDefinition(beanName, builder.getBeanDefinition());
                logger.info("已注册预定义Bean(V2): {}", beanName);
            }
        }
        
        // 清空待处理队列
        pendingBeanDefinitions.clear();
    }
    
    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        // 可以在这里对BeanFactory进行后处理
        logger.info("开始处理BeanFactory(V2)");
    }
    
    /**
     * 添加一个待注册的Bean定义，将在Spring容器初始化期间处理
     * 这是V2版本特有的功能
     */
    public void registerServiceDefinition(String beanName, BeanDefinitionBuilder beanDefinitionBuilder) {
        pendingBeanDefinitions.put(beanName, beanDefinitionBuilder);
        logger.info("已添加待注册的Bean定义(V2): {}", beanName);
    }
}