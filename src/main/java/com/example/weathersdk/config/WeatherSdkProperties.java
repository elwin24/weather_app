package com.example.weathersdk.config;

import com.example.weathersdk.sdk.WeatherMode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "weather.sdk")
public class WeatherSdkProperties {

    @NotBlank(message = "Base URL must not be blank")
    private String baseUrl;

    @NotBlank(message = "API key must not be blank")
    private String defaultApiKey;

    @NotNull(message = "Mode must not be null")
    private WeatherMode mode = WeatherMode.ON_DEMAND;

    @NotNull(message = "Polling interval must not be null")
    private Duration pollingInterval = Duration.ofMinutes(5);

    @Min(value = 1, message = "Cache size must be at least 1")
    @Max(value = 50, message = "Cache size must not exceed 50")
    private int maxCities = 10;
}
