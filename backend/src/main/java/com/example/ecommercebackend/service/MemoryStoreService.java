package com.example.ecommercebackend.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Uygulama belleğinde çalışan basit geçici veri deposu.
 * Doğrulama kodları, ziyaretçi sayaçları ve rate limit için kullanılır.
 * Uygulama yeniden başlatılınca veriler sıfırlanır.
 */
@Service
public class MemoryStoreService {

    private record Entry(String value, Instant expiresAt) {
        boolean expired() {
            return expiresAt != null && Instant.now().isAfter(expiresAt);
        }
    }

    private final Map<String, Entry> store = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> sets = new ConcurrentHashMap<>();
    private final Map<String, Instant> setExpiries = new ConcurrentHashMap<>();

    public void saveData(String key, String value, Duration duration) {
        store.put(key, new Entry(value, Instant.now().plus(duration)));
    }

    public Object getData(String key) {
        Entry entry = store.get(key);
        if (entry == null) return null;
        if (entry.expired()) {
            store.remove(key);
            return null;
        }
        return entry.value();
    }

    public void deleteData(String key) {
        store.remove(key);
    }


    private String rateKey(String ip, String method, String endpoint) {
        return String.format("rate:ip:%s:%s:%s", ip, method, endpoint);
    }

    /** true → izin verildi, false → limit aşıldı */
    public boolean isIpRequestAllowed(String ip, String method, String endpoint, int limit, Duration duration) {
        String key = rateKey(ip, method, endpoint);
        Instant now = Instant.now();
        Entry updated = store.compute(key, (k, old) -> {
            if (old == null || old.expired()) {
                return new Entry("1", now.plus(duration));
            }
            return new Entry(String.valueOf(Long.parseLong(old.value()) + 1), old.expiresAt());
        });
        return Long.parseLong(updated.value()) <= limit;
    }

    public Long getCurrentIpRequestCount(String ip, String method, String endpoint) {
        Object value = getData(rateKey(ip, method, endpoint));
        return value == null ? 0L : Long.parseLong((String) value);
    }

    public Long getIpRequestRemainingTime(String ip, String method, String endpoint) {
        Entry entry = store.get(rateKey(ip, method, endpoint));
        if (entry == null || entry.expired()) return -2L;
        return Math.max(0L, Duration.between(Instant.now(), entry.expiresAt()).getSeconds());
    }

    public void resetIpLimit(String ip, String method, String endpoint) {
        store.remove(rateKey(ip, method, endpoint));
    }
}
