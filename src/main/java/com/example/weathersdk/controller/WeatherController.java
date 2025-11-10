package com.example.weathersdk.controller;

import com.example.weathersdk.dto.WeatherResponse;
import com.example.weathersdk.sdk.WeatherMode;
import com.example.weathersdk.sdk.WeatherSdk;
import com.example.weathersdk.exception.WeatherSdkException;
import com.example.weathersdk.config.WeatherSdkProperties;
import com.example.weathersdk.sdk.WeatherSdkFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST API controller for testing the Weather SDK.
 * Provides endpoints to query weather data via HTTP requests.
 */
@Slf4j
@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherSdkFactory sdkFactory;
    private final WeatherSdkProperties properties;

    @GetMapping("/city")
    public ResponseEntity<?> getWeatherByCity(
            @RequestParam String name,
            @RequestParam(required = false) String apiKey) {
        
        try {
            if (name == null || name.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("City name is required"));
            }

            // Use provided API key or default from config
            String key = (apiKey != null && !apiKey.isBlank()) 
                    ? apiKey 
                    : getDefaultApiKey();

            WeatherSdk sdk = sdkFactory.getOrCreate(key, WeatherMode.ON_DEMAND);
            WeatherResponse weather = sdk.getCurrentWeather(name.trim());

            return ResponseEntity.ok(weather);
        } catch (WeatherSdkException e) {
            log.error("Error fetching weather for city {}: {}", name, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error fetching weather for city {}: {}", name, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    @GetMapping("/coordinates")
    public ResponseEntity<?> getWeatherByCoordinates(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(required = false) String apiKey) {
        
        try {
            // Validate coordinates
            if (lat < -90 || lat > 90) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("Latitude must be between -90 and 90"));
            }
            if (lon < -180 || lon > 180) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("Longitude must be between -180 and 180"));
            }

            String key = (apiKey != null && !apiKey.isBlank()) 
                    ? apiKey 
                    : getDefaultApiKey();

            WeatherSdk sdk = sdkFactory.getOrCreate(key, WeatherMode.ON_DEMAND);
            WeatherResponse weather = sdk.getCurrentWeatherByCoordinates(lat, lon);

            return ResponseEntity.ok(weather);
        } catch (WeatherSdkException e) {
            log.error("Error fetching weather for coordinates ({}, {}): {}", lat, lon, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error fetching weather for coordinates ({}, {}): {}", lat, lon, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    private String getDefaultApiKey() {
        // Try to get from environment variable first
        String envKey = System.getenv("OPENWEATHER_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey;
        }
        // Otherwise, use the default from application properties
        String defaultKey = properties.getDefaultApiKey();
        if (defaultKey != null && !defaultKey.isBlank() && !defaultKey.contains("your-openweather")) {
            return defaultKey;
        }
        // If no valid key found, throw exception
        throw new WeatherSdkException("API key is required. Provide it via 'apiKey' parameter or set OPENWEATHER_API_KEY environment variable.");
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("error", true);
        error.put("message", message);
        return error;
    }
}

