package com.example.spring_prototype.factory;

import com.example.spring_prototype.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * 动态服务生成器，用于动态创建服务实例
 * 支持通过函数式接口定义服务的核心业务逻辑
 */
@Component
public class DynamicServiceGenerator implements ApplicationContextAware {

    // Spring应用上下文
    private ApplicationContext applicationContext;
    
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    private static final Logger logger = LoggerFactory.getLogger(DynamicServiceGenerator.class);
    
    // 存储动态创建的服务实例
    private final Map<String, AbstractService<?, ?>> dynamicServices = new ConcurrentHashMap<>();

    /**
     * 动态创建一个服务实例
     * @param serviceName 服务名称
     * @param serviceDescription 服务描述
     * @param executeFunction 服务的核心业务逻辑函数
     * @param validateFunction 数据验证函数
     * @return 创建的服务实例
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
        
        // 将动态服务注册到Spring容器中，使其能够被Spring管理（包括定时任务）
        registerServiceInSpringContainer(serviceName, dynamicService);
        
        // 存储创建的服务
        dynamicServices.put(serviceName, dynamicService);
        logger.info("动态创建服务: {}", serviceName);
        
        return dynamicService;
    }
    
    /**
     * 获取所有动态创建的服务
     * @return 动态服务映射
     */
    public Map<String, AbstractService<?, ?>> getDynamicServices() {
        return new ConcurrentHashMap<>(dynamicServices);
    }
    
    /**
     * 根据服务名称获取动态创建的服务
     * @param serviceName 服务名称
     * @return 服务实例
     */
    public AbstractService<?, ?> getDynamicService(String serviceName) {
        return dynamicServices.get(serviceName);
    }
    
    /**
     * 移除动态创建的服务
     * @param serviceName 服务名称
     */
    public void removeDynamicService(String serviceName) {
        if (serviceName != null) {
            // 从Spring容器中移除服务
            unregisterServiceFromSpringContainer(serviceName);
            
            // 从本地缓存中移除服务
            dynamicServices.remove(serviceName);
            logger.info("移除动态服务: {}", serviceName);
        }
    }
    
    /**
     * 将服务注册到Spring容器中
     * @param beanName bean名称
     * @param service 服务实例
     */
    private void registerServiceInSpringContainer(String beanName, AbstractService<?, ?> service) {
        if (applicationContext == null) {
            logger.warn("Spring容器未初始化，无法将服务注册到Spring容器中: {}", beanName);
            return;
        }
        
        try {
            DefaultListableBeanFactory beanFactory = (DefaultListableBeanFactory) ((org.springframework.context.support.AbstractApplicationContext) applicationContext).getBeanFactory();
            
            // 如果bean已存在，则先移除
            if (beanFactory.containsBean(beanName)) {
                beanFactory.removeBeanDefinition(beanName);
            }
            
            // 创建bean定义并注册
            BeanDefinitionBuilder builder = BeanDefinitionBuilder.genericBeanDefinition(service.getClass());
            
            // 设置作用域为单例
            builder.setScope(BeanDefinition.SCOPE_SINGLETON);
            
            // 获取bean定义
            BeanDefinition beanDefinition = builder.getBeanDefinition();
            
            // 注册bean到Spring容器
            beanFactory.registerBeanDefinition(beanName, beanDefinition);
            
            // 手动将实例放入容器中
            beanFactory.registerSingleton(beanName, service);
            
            // 使用AutowireCapableBeanFactory初始化Bean，这样会自动处理所有注解
            // 包括@Scheduled、@Autowired、@PostConstruct等
            AutowireCapableBeanFactory autowireCapableBeanFactory = applicationContext.getAutowireCapableBeanFactory();
            autowireCapableBeanFactory.initializeBean(service, beanName);
            logger.info("已通过AutowireCapableBeanFactory初始化服务并处理所有注解: {}", beanName);
            
            logger.info("服务已注册到Spring容器: {}", beanName);
        } catch (Exception e) {
            logger.error("注册服务到Spring容器失败: {}", beanName, e);
        }
    }
    
    /**
     * 从Spring容器中移除服务
     * @param beanName bean名称
     */
    private void unregisterServiceFromSpringContainer(String beanName) {
        if (applicationContext == null) {
            return;
        }
        
        try {
            DefaultListableBeanFactory beanFactory = (DefaultListableBeanFactory) ((org.springframework.context.support.AbstractApplicationContext) applicationContext).getBeanFactory();
            
            if (beanFactory.containsBeanDefinition(beanName)) {
                beanFactory.removeBeanDefinition(beanName);
                logger.info("服务已从Spring容器中移除: {}", beanName);
            }
        } catch (Exception e) {
            logger.error("从Spring容器中移除服务失败: {}", beanName, e);
        }
    }
}