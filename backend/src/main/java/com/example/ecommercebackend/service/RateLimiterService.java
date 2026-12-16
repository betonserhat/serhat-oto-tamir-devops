package com.example.ecommercebackend.service;

import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimiterService {

    private final MemoryStoreService memoryStoreService;

    public RateLimiterService(MemoryStoreService memoryStoreService) {
        this.memoryStoreService = memoryStoreService;
    }

    /**
     * Rate limit kontrolü yapar.
     * @param ip       Client IP
     * @param method   HTTP Method (GET, POST vs.)
     * @param endpoint URI
     * @param limit    Maksimum istek
     * @param duration Süre (örn: Duration.ofMinutes(1))
     * @return true → izin verildi, false → limit aşıldı
     */
    public boolean isAllowed(String ip, String method, String endpoint, int limit, Duration duration) {
        return memoryStoreService.isIpRequestAllowed(ip, method, endpoint, limit, duration);
    }

    /**
     * Mevcut istek sayısını getirir.
     */
    public long getCurrentCount(String ip, String method, String endpoint) {
        return memoryStoreService.getCurrentIpRequestCount(ip, method, endpoint);
    }

    /**
     * Kalan TTL (Time To Live) süresini getirir (saniye).
     */
    public long getRemainingTime(String ip, String method, String endpoint) {
        return memoryStoreService.getIpRequestRemainingTime(ip, method, endpoint);
    }

    /**
     * Limiti manuel sıfırlar.
     */
    public void resetLimit(String ip, String method, String endpoint) {
        memoryStoreService.resetIpLimit(ip, method, endpoint);
    }

}
