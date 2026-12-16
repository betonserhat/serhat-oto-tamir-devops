package com.example.ecommercebackend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebHandler implements WebMvcConfigurer {
    @Value("${upload.file.dir}")
    private String uploadFileDir;
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/api/v1/upload/**")
                .addResourceLocations(Paths.get(uploadFileDir).toAbsolutePath().normalize().toUri().toString())
                .setCachePeriod(3600)
                .resourceChain(true);
    }
}
