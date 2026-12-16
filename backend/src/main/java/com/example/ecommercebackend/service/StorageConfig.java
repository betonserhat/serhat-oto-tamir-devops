package com.example.ecommercebackend.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StorageConfig {
    @Bean
    public IStorageStrategy localStorageStrategy() {
        return new LocalStorageStrategy();
    }
}
