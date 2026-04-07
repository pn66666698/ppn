package com.ppn.bishe.security.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. 保留原有资源映射（如 /static/**）
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
        
        // 2. 关键：添加 /file/** 映射到本地 c:/file（结尾必须加 /，避免路径拼接错误）
        registry.addResourceHandler("/file/**")  // HTTP 访问路径（与 Security 放行一致）
                .addResourceLocations("file:c:/file/");  // 本地路径（结尾加 /！）
    }
}