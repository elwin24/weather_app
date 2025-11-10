package com.example.weathersdk.sdk;

import com.example.weathersdk.client.OpenWeatherClient;
import com.example.weathersdk.dto.WeatherResponse;
import com.example.weathersdk.dto.external.OpenWeatherResponse;
import com.example.weathersdk.exception.WeatherSdkException;
import com.example.weathersdk.mapper.WeatherMapper;
import com.example.weathersdk.sdk.cache.WeatherCache;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Getter
public class WeatherSdk {

    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final String apiKey;
    private final WeatherMode mode;
    private final OpenWeatherClient client;
    private final WeatherMapper mapper;
    private final WeatherCache cache;
    private final ThreadPoolTaskScheduler scheduler;
    private final Duration pollingInterval;

    private final AtomicBoolean pollingStarted = new AtomicBoolean(false);
    private volatile ScheduledFuture<?> pollingFuture;

    public WeatherSdk(String apiKey,
                      WeatherMode mode,
                      OpenWeatherClient client,
                      WeatherMapper mapper,
                      ThreadPoolTaskScheduler scheduler,
                      int maxCities,
                      Duration pollingInterval) {
        this.apiKey = Objects.requireNonNull(apiKey, "API key is required");
        this.mode = Objects.requireNonNull(mode, "Mode is required");
        this.client = Objects.requireNonNull(client, "OpenWeather client is required");
        this.mapper = Objects.requireNonNull(mapper, "Weather mapper is required");
        this.scheduler = Objects.requireNonNull(scheduler, "Task scheduler is required");
        this.pollingInterval = Objects.requireNonNullElse(pollingInterval, Duration.ofMinutes(5));
        this.cache = new WeatherCache(maxCities, CACHE_TTL);
    }

    public WeatherResponse getCurrentWeather(String city) {
        if (!StringUtils.hasText(city)) {
            throw new WeatherSdkException("City name must not be blank");
        }
        String normalizedCity = city.trim();

        WeatherResponse cached = cache.getIfFresh(normalizedCity).orElse(null);
        if (cached != null) {
            return cached;
        }

        WeatherResponse response = fetchWeather(normalizedCity);
        cache.put(normalizedCity, response);
        startPollingIfNeeded();
        return response;
    }

    public WeatherResponse getCurrentWeatherByCoordinates(double latitude, double longitude) {
        try {
            OpenWeatherResponse apiResponse = client.fetchCurrentWeatherByCoordinates(apiKey, latitude, longitude);
            WeatherResponse mapped = mapper.toWeatherResponse(apiResponse);
            if (mapped == null) {
                throw new WeatherSdkException("Failed to map weather response for coordinates (" + latitude + ", " + longitude + ")");
            }
            return mapped;
        } catch (WeatherSdkException e) {
            throw e;
        } catch (Exception e) {
            throw new WeatherSdkException("Unexpected error while fetching weather for coordinates (" + latitude + ", " + longitude + ")", e);
        }
    }

    private WeatherResponse fetchWeather(String city) {
        try {
            OpenWeatherResponse apiResponse = client.fetchCurrentWeather(apiKey, city);
            WeatherResponse mapped = mapper.toWeatherResponse(apiResponse);
            if (mapped == null) {
                throw new WeatherSdkException("Failed to map weather response for city " + city);
            }
            return mapped;
        } catch (WeatherSdkException e) {
            throw e;
        } catch (Exception e) {
            throw new WeatherSdkException("Unexpected error while fetching weather for city " + city, e);
        }
    }

    private void startPollingIfNeeded() {
        if (mode != WeatherMode.POLLING) {
            return;
        }

        if (pollingStarted.compareAndSet(false, true)) {
            pollingFuture = scheduler.scheduleAtFixedRate(this::refreshAllCachedCities, pollingInterval);
            log.info("Started polling for API key {} with interval {}", maskApiKey(), pollingInterval);
        }
    }

    private void refreshAllCachedCities() {
        try {
            Set<String> cities = cache.cachedCities();
            for (String city : cities) {
                try {
                    WeatherResponse refreshed = fetchWeather(city);
                    cache.put(city, refreshed);
                } catch (WeatherSdkException ex) {
                    log.warn("Failed to refresh weather for city {}: {}", city, ex.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Unexpected error during polling refresh", e);
        }
    }

    public void shutdown() {
        if (pollingFuture != null) {
            pollingFuture.cancel(true);
        }
        pollingStarted.set(false);
    }

    private String maskApiKey() {
        if (apiKey.length() <= 4) {
            return "****";
        }
        return "****" + apiKey.substring(apiKey.length() - 4);
    }
}
