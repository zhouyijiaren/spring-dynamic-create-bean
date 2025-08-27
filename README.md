# Spring Prototype Project

这是一个基于Spring Boot的动态服务原型项目，提供了灵活的动态服务注册和管理功能。

## 项目特点

- **动态服务创建**：支持运行时动态创建服务实例
- **多种注册实现**：提供多种动态服务注册方式（BeanPostProcessor、BeanDefinitionRegistryPostProcessor）
- **定时任务支持**：动态创建的服务自动支持@Scheduled注解的定时任务
- **统一服务管理**：通过ServiceFactory统一管理所有服务（静态和动态）
- **灵活的函数式接口**：支持通过Lambda表达式定义服务的执行逻辑和验证逻辑

## 目录结构

```
src/main/java/com/example/spring_prototype/
├── factory/                # 服务工厂相关类
│   ├── DynamicServiceGenerator.java     # 动态服务生成器（V1版本）
│   ├── DynamicServiceGeneratorV2.java   # 动态服务生成器（V2版本，使用BeanDefinitionRegistryPostProcessor）
│   └── ServiceFactory.java              # 服务工厂，统一管理所有服务
├── service/                # 服务相关接口和抽象类
│   ├── AbstractService.java             # 抽象服务类
│   ├── BaseService.java                 # 基础服务接口
└── enums/                  # 枚举类型
    └── ServiceType.java                 # 服务类型枚举
```

## 核心功能

### 1. 动态服务生成器（DynamicServiceGenerator）

提供运行时动态创建服务实例的能力，主要功能包括：

- 创建动态服务实例
- 管理（获取、移除）动态服务
- 自动处理@Scheduled等注解

使用示例：

```java
// 通过ServiceFactory创建动态服务
baseService = serviceFactory.createDynamicService(
    "dynamicServiceName",
    "这是一个动态创建的服务",
    data -> "处理结果：" + data,  // 执行逻辑
    data -> data != null         // 验证逻辑
);

// 调用动态服务
Object result = baseService.execute("测试数据");
```

### 2. 动态服务生成器V2（DynamicServiceGeneratorV2）

基于BeanDefinitionRegistryPostProcessor接口实现的动态服务生成器，提供与V1版本相同的功能，但实现方式不同。

### 3. 服务工厂（ServiceFactory）

统一管理所有服务（包括静态服务和动态服务），提供以下功能：

- 根据服务类型获取服务实例
- 创建和管理动态服务
- 获取所有可用的服务列表

## 技术栈

- Spring Boot 3.5.5
- Java 21
- Gradle 8.14.3

## 构建和运行

### 构建项目

```bash
./gradlew build
```

### 运行应用

```bash
./gradlew bootRun
```

## 动态服务定时任务支持

本项目中的动态创建服务支持@Scheduled注解的定时任务，通过以下方式实现：

1. 在AbstractService基类中定义定时任务方法
2. 动态创建服务时，通过Spring的AutowireCapableBeanFactory自动处理所有注解
3. 确保在应用主类上添加@EnableScheduling注解

## 版本说明

- V1版本：使用AutowireCapableBeanFactory处理动态Bean的注解
- V2版本：实现BeanDefinitionRegistryPostProcessor接口，提供更符合Spring扩展机制的实现方式

## 注意事项

1. 动态创建的服务需要有唯一的服务名称
2. 执行函数和验证函数不能为空
3. 定时任务的执行依赖于Spring的定时任务调度器
4. 当不再需要动态服务时，应调用removeDynamicService方法移除，以释放资源