package com.example.spring_prototype.controller;

import com.example.spring_prototype.enums.ServiceType;
import com.example.spring_prototype.factory.ServiceFactory;
import com.example.spring_prototype.service.AbstractService;
import com.example.spring_prototype.service.BaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 服务控制器，提供REST API用于调用不同类型的服务
 */
@RestController
@RequestMapping("/api/services")
public class ServiceController {
    
    @Autowired
    private ServiceFactory serviceFactory;
    
    /**
     * 获取所有可用的服务
     * @return 可用服务列表
     */
    @GetMapping("/available")
    public ResponseEntity<List<String>> getAvailableServices() {
        List<String> services = serviceFactory.getAllServiceNames();
        return ResponseEntity.ok(services);
    }
    
    /**
     * 调用指定类型的服务
     * @param serviceType 服务类型名称
     * @param data 输入数据
     * @return 服务执行结果
     */
    @PostMapping("/execute/{serviceType}")
    public ResponseEntity<Map<String, Object>> executeService(
            @PathVariable String serviceType, 
            @RequestBody Object data) {
        
        try {
            // 根据服务类型名称获取枚举值
            ServiceType type = ServiceType.fromName(serviceType);
            
            // 获取对应的服务实现
            BaseService service = serviceFactory.getService(type);
            
            // 执行服务
            Object result = service.execute(data);
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("serviceType", serviceType);
            response.put("result", result);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * 获取服务信息
     * @param serviceType 服务类型名称
     * @return 服务信息
     */
    @GetMapping("/info/{serviceType}")
    public ResponseEntity<Map<String, String>> getServiceInfo(@PathVariable String serviceType) {
        try {
            // 尝试直接通过名称获取服务，支持动态服务
            BaseService service = serviceFactory.getServiceByName(serviceType);
            
            Map<String, String> info = new HashMap<>();
            info.put("name", service.getServiceName());
            info.put("description", service.getServiceDescription());
            
            return ResponseEntity.ok(info);
        } catch (Exception e) {
            // 如果直接通过名称获取失败，尝试通过枚举获取
            try {
                ServiceType type = ServiceType.fromName(serviceType);
                BaseService service = serviceFactory.getService(type);
                
                Map<String, String> info = new HashMap<>();
                info.put("name", service.getServiceName());
                info.put("description", service.getServiceDescription());
                
                return ResponseEntity.ok(info);
            } catch (Exception ex) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", ex.getMessage());
                
                return ResponseEntity.badRequest().body(errorResponse);
            }
        }
    }
    
    /**
     * 创建动态服务
     * @param request 创建服务请求
     * @return 创建结果
     */
    @PostMapping("/dynamic/create")
    public ResponseEntity<Map<String, Object>> createDynamicService(@RequestBody DynamicServiceRequest request) {
        try {
            // 创建动态服务
            BaseService service = serviceFactory.createDynamicService(
                    request.getServiceName(),
                    request.getServiceDescription(),
                    data -> {
                        // 简单实现，实际项目中可能需要更复杂的逻辑
                        return "动态服务[" + request.getServiceName() + "]已处理请求: " + data;
                    },
                    data -> data != null
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "动态服务创建成功");
            response.put("serviceName", service.getServiceName());
            response.put("serviceDescription", service.getServiceDescription());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * 列出所有动态服务
     * @return 动态服务列表
     */
    @GetMapping("/dynamic/list")
    public ResponseEntity<Map<String, Object>> listDynamicServices() {
        try {
            Map<String, AbstractService<?, ?>> dynamicServices = serviceFactory.getDynamicServices();
            Map<String, String> serviceInfoList = new HashMap<>();
            
            for (Map.Entry<String, AbstractService<?, ?>> entry : dynamicServices.entrySet()) {
                AbstractService<?, ?> service = entry.getValue();
                serviceInfoList.put(entry.getKey(), service.getServiceDescription());
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("dynamicServices", serviceInfoList);
            response.put("count", dynamicServices.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * 移除动态服务
     * @param serviceName 服务名称
     * @return 移除结果
     */
    @DeleteMapping("/dynamic/remove/{serviceName}")
    public ResponseEntity<Map<String, Object>> removeDynamicService(@PathVariable String serviceName) {
        try {
            serviceFactory.removeDynamicService(serviceName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "动态服务移除成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * 动态服务请求类，用于接收创建动态服务的参数
     */
    public static class DynamicServiceRequest {
        private String serviceName;
        private String serviceDescription;
        
        public String getServiceName() {
            return serviceName;
        }
        
        public void setServiceName(String serviceName) {
            this.serviceName = serviceName;
        }
        
        public String getServiceDescription() {
            return serviceDescription;
        }
        
        public void setServiceDescription(String serviceDescription) {
            this.serviceDescription = serviceDescription;
        }
    }
}