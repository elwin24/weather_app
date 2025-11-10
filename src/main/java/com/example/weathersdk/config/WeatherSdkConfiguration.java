package com.example.weathersdk.config;

import com.example.weathersdk.client.OpenWeatherClient;
import com.example.weathersdk.mapper.WeatherMapper;
import com.example.weathersdk.sdk.WeatherSdkFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(WeatherSdkProperties.class)
public class WeatherSdkConfiguration {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Bean(destroyMethod = "shutdown")
    public ThreadPoolTaskScheduler weatherTaskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(4);
        scheduler.setThreadNamePrefix("weather-sdk-");
        scheduler.setRemoveOnCancelPolicy(true);
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(5);
        scheduler.initialize();
        return scheduler;
    }

    @Bean(destroyMethod = "shutdownAll")
    public WeatherSdkFactory weatherSdkFactory(OpenWeatherClient client,
                                               WeatherMapper mapper,
                                               ThreadPoolTaskScheduler scheduler) {
        return new WeatherSdkFactory(client, mapper, scheduler);
    }
}
