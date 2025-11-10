package com.example.weathersdk.sdk.cache;

import com.example.weathersdk.dto.WeatherResponse;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class WeatherCache {

    private final Duration timeToLive;
    private final Map<String, WeatherCacheEntry> cache;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public WeatherCache(int maxCities, Duration timeToLive) {
        this.timeToLive = timeToLive;
        this.cache = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, WeatherCacheEntry> eldest) {
                return size() > maxCities;
            }
        };
    }

    public Optional<WeatherResponse> getIfFresh(String city) {
        String key = normalize(city);
        WeatherCacheEntry entry;

        lock.readLock().lock();
        try {
            entry = cache.get(key);
        } finally {
            lock.readLock().unlock();
        }

        if (entry == null) {
            return Optional.empty();
        }

        if (isExpired(entry)) {
            lock.writeLock().lock();
            try {
                WeatherCacheEntry latest = cache.get(key);
                if (latest != null && isExpired(latest)) {
                    cache.remove(key);
                }
            } finally {
                lock.writeLock().unlock();
            }
            return Optional.empty();
        }

        return Optional.of(entry.data());
    }

    public void put(String city, WeatherResponse response) {
        String key = normalize(city);
        lock.writeLock().lock();
        try {
            cache.put(key, new WeatherCacheEntry(response, Instant.now()));
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void evict(String city) {
        String key = normalize(city);
        lock.writeLock().lock();
        try {
            cache.remove(key);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Set<String> cachedCities() {
        lock.readLock().lock();
        try {
            return Set.copyOf(cache.keySet());
        } finally {
            lock.readLock().unlock();
        }
    }

    public int size() {
        lock.readLock().lock();
        try {
            return cache.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    private boolean isExpired(WeatherCacheEntry entry) {
        return entry == null || entry.fetchedAt().plus(timeToLive).isBefore(Instant.now());
    }

    private String normalize(String city) {
        return city.trim().toLowerCase();
    }
}
