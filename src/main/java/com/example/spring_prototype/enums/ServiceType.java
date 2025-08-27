package com.example.spring_prototype.enums;

/**
 * 服务类型枚举，定义了系统支持的不同服务类型
 */
public enum ServiceType {
    // 定义不同的服务类型，每个类型对应一个具体的服务实现
    USER_SERVICE("用户服务", "处理用户相关操作"),
    ORDER_SERVICE("订单服务", "处理订单相关操作"),
    PRODUCT_SERVICE("产品服务", "处理产品相关操作"),
    PAYMENT_SERVICE("支付服务", "处理支付相关操作"),
    LOGISTICS_SERVICE("物流服务", "处理物流相关操作");

    private final String name;    // 服务名称
    private final String description;  // 服务描述

    // 构造方法
    ServiceType(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Getter方法
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    // 根据名称获取枚举值
    public static ServiceType fromName(String name) {
        for (ServiceType type : ServiceType.values()) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        throw new IllegalArgumentException("No enum constant found with name: " + name);
    }
}