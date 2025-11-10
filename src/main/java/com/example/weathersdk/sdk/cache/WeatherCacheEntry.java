package com.example.weathersdk.sdk.cache;

import com.example.weathersdk.dto.WeatherResponse;

import java.time.Instant;

public record WeatherCacheEntry(WeatherResponse data, Instant fetchedAt) {
}
