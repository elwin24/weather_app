package com.example.weathersdk.examples;

import com.example.weathersdk.client.OpenWeatherClient;
import com.example.weathersdk.dto.WeatherResponse;
import com.example.weathersdk.mapper.WeatherMapper;
import com.example.weathersdk.sdk.WeatherMode;
import com.example.weathersdk.sdk.WeatherSdk;
import com.example.weathersdk.sdk.WeatherSdkException;
import com.example.weathersdk.sdk.WeatherSdkFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Basic usage example demonstrating how to use the Weather SDK.
 */
@Component
public class BasicUsageExample implements CommandLineRunner {

    @Autowired
    private WeatherSdkFactory sdkFactory;

    @Override
    public void run(String... args) {
        System.out.println("=== Weather SDK Basic Usage Example ===\n");

        // Example 1: Using the factory (recommended)
        example1_UsingFactory();

        // Example 2: On-demand mode
        example2_OnDemandMode();

        // Example 3: Polling mode
        example3_PollingMode();

        // Example 4: Error handling
        example4_ErrorHandling();

        // Example 5: Multiple cities
        example5_MultipleCities();
    }

    private void example1_UsingFactory() {
        System.out.println("Example 1: Using the Factory");
        System.out.println("----------------------------");

        String apiKey = "your-api-key-here";

        // Create or get SDK instance
        WeatherSdk sdk = sdkFactory.getOrCreate(apiKey, WeatherMode.ON_DEMAND);

        try {
            WeatherResponse weather = sdk.getCurrentWeather("London");
            System.out.println("Weather in " + weather.getName() + ":");
            System.out.println("  Temperature: " + weather.getTemperature().getTemp() + "°C");
            System.out.println("  Condition: " + weather.getWeather().getDescription());
            System.out.println("  Wind Speed: " + weather.getWind().getSpeed() + " m/s");
        } catch (WeatherSdkException e) {
            System.err.println("Error: " + e.getMessage());
        }

        System.out.println();
    }

    private void example2_OnDemandMode() {
        System.out.println("Example 2: On-Demand Mode");
        System.out.println("-------------------------");

        String apiKey = "your-api-key-here";
        WeatherSdk sdk = sdkFactory.getOrCreate(apiKey, WeatherMode.ON_DEMAND);

        try {
            // First request - fetches from API
            System.out.println("First request for Paris:");
            WeatherResponse weather1 = sdk.getCurrentWeather("Paris");
            System.out.println("  Fetched at: " + new java.util.Date(weather1.getDatetime() * 1000));

            // Second request within 10 minutes - returns cached data
            System.out.println("\nSecond request for Paris (within 10 minutes):");
            WeatherResponse weather2 = sdk.getCurrentWeather("Paris");
            System.out.println("  Fetched at: " + new java.util.Date(weather2.getDatetime() * 1000));
            System.out.println("  (Same data from cache)");
        } catch (WeatherSdkException e) {
            System.err.println("Error: " + e.getMessage());
        }

        System.out.println();
    }

    private void example3_PollingMode() {
        System.out.println("Example 3: Polling Mode");
        System.out.println("-----------------------");

        String apiKey = "your-api-key-here";
        WeatherSdk sdk = sdkFactory.getOrCreate(
                apiKey,
                WeatherMode.POLLING,
                10,  // max cities
                Duration.ofMinutes(5)  // refresh every 5 minutes
        );

        try {
            // Add cities to cache
            sdk.getCurrentWeather("Tokyo");
            sdk.getCurrentWeather("New York");
            sdk.getCurrentWeather("Berlin");

            System.out.println("Added 3 cities to cache.");
            System.out.println("SDK will automatically refresh weather data every 5 minutes.");
            System.out.println("Subsequent requests will return cached data with zero latency.");

            // Wait a bit to see polling in action
            Thread.sleep(2000);

            // Get weather - returns cached data
            WeatherResponse weather = sdk.getCurrentWeather("Tokyo");
            System.out.println("\nWeather in Tokyo (from cache):");
            System.out.println("  Temperature: " + weather.getTemperature().getTemp() + "°C");
        } catch (WeatherSdkException | InterruptedException e) {
            System.err.println("Error: " + e.getMessage());
        }

        System.out.println();
    }

    private void example4_ErrorHandling() {
        System.out.println("Example 4: Error Handling");
        System.out.println("-------------------------");

        String apiKey = "your-api-key-here";
        WeatherSdk sdk = sdkFactory.getOrCreate(apiKey, WeatherMode.ON_DEMAND);

        // Example: Invalid city name
        try {
            sdk.getCurrentWeather("NonExistentCity12345");
        } catch (WeatherSdkException e) {
            System.out.println("Caught exception for invalid city:");
            System.out.println("  " + e.getMessage());
        }

        // Example: Empty city name
        try {
            sdk.getCurrentWeather("");
        } catch (WeatherSdkException e) {
            System.out.println("\nCaught exception for empty city name:");
            System.out.println("  " + e.getMessage());
        }

        System.out.println();
    }

    private void example5_MultipleCities() {
        System.out.println("Example 5: Multiple Cities");
        System.out.println("-------------------------");

        String apiKey = "your-api-key-here";
        WeatherSdk sdk = sdkFactory.getOrCreate(apiKey, WeatherMode.ON_DEMAND);

        String[] cities = {"London", "Paris", "Tokyo", "New York", "Berlin"};

        System.out.println("Fetching weather for multiple cities:");
        for (String city : cities) {
            try {
                WeatherResponse weather = sdk.getCurrentWeather(city);
                System.out.println(String.format("  %-15s: %.1f°C, %s",
                        weather.getName(),
                        weather.getTemperature().getTemp(),
                        weather.getWeather().getDescription()));
            } catch (WeatherSdkException e) {
                System.err.println("  " + city + ": Error - " + e.getMessage());
            }
        }

        System.out.println();
    }
}

