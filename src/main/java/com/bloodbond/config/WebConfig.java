package com.bloodbond.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(new LoginInterceptor("donorId", "/donor/login"))
                .addPathPatterns("/donor/**")
                .excludePathPatterns("/donor/login", "/donor/register");

        registry.addInterceptor(new LoginInterceptor("receiverId", "/receiver/login"))
                .addPathPatterns("/receiver/**")
                .excludePathPatterns("/receiver/login", "/receiver/register");

        registry.addInterceptor(new LoginInterceptor("adminUser", "/admin/login"))
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login");
    }
}
