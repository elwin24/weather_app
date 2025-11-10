package com.example.weathersdk.sdk;

import com.example.weathersdk.client.OpenWeatherClient;
import com.example.weathersdk.exception.WeatherSdkException;
import com.example.weathersdk.mapper.WeatherMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class WeatherSdkFactory {

    private final Map<String, WeatherSdk> sdkInstances = new ConcurrentHashMap<>();
    private final OpenWeatherClient client;
    private final WeatherMapper mapper;
    private final ThreadPoolTaskScheduler scheduler;

    public WeatherSdkFactory(OpenWeatherClient client,
                             WeatherMapper mapper,
                             ThreadPoolTaskScheduler scheduler) {
        this.client = Objects.requireNonNull(client, "OpenWeather client is required");
        this.mapper = Objects.requireNonNull(mapper, "Weather mapper is required");
        this.scheduler = Objects.requireNonNull(scheduler, "Task scheduler is required");
    }

    public WeatherSdk getOrCreate(String apiKey,
                                  WeatherMode mode,
                                  int maxCities,
                                  Duration pollingInterval) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new WeatherSdkException("API key must not be null or blank");
        }

        return sdkInstances.computeIfAbsent(apiKey, key -> {
            log.info("Creating new WeatherSdk instance for API key: {}", maskApiKey(key));
            return new WeatherSdk(
                    key,
                    Objects.requireNonNullElse(mode, WeatherMode.ON_DEMAND),
                    client,
                    mapper,
                    scheduler,
                    maxCities > 0 ? maxCities : 10,
                    Objects.requireNonNullElse(pollingInterval, Duration.ofMinutes(5))
            );
        });
    }

    public WeatherSdk getOrCreate(String apiKey, WeatherMode mode) {
        return getOrCreate(apiKey, mode, 10, Duration.ofMinutes(5));
    }


    public WeatherSdk get(String apiKey) {
        return sdkInstances.get(apiKey);
    }


    public boolean delete(String apiKey) {
        WeatherSdk sdk = sdkInstances.remove(apiKey);
        if (sdk != null) {
            log.info("Removing WeatherSdk instance for API key: {}", maskApiKey(apiKey));
            sdk.shutdown();
            return true;
        }
        return false;
    }


    public boolean exists(String apiKey) {
        return sdkInstances.containsKey(apiKey);
    }

    public int size() {
        return sdkInstances.size();
    }

    public void shutdownAll() {
        log.info("Shutting down all {} WeatherSdk instances", sdkInstances.size());
        sdkInstances.values().forEach(WeatherSdk::shutdown);
        sdkInstances.clear();
    }

    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 4) {
            return "****";
        }
        return "****" + apiKey.substring(apiKey.length() - 4);
    }
}

