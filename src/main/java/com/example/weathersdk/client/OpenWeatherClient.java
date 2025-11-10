package com.example.weathersdk.client;

import com.example.weathersdk.config.WeatherSdkProperties;
import com.example.weathersdk.dto.external.OpenWeatherResponse;
import com.example.weathersdk.exception.WeatherSdkException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenWeatherClient {

    private final RestTemplate restTemplate;
    private final WeatherSdkProperties properties;

    public OpenWeatherResponse fetchCurrentWeather(String apiKey, String city) {
        URI uri = UriComponentsBuilder.fromHttpUrl(properties.getBaseUrl())
                .queryParam("q", city)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .build(true)
                .toUri();

        try {
            ResponseEntity<OpenWeatherResponse> response = restTemplate.getForEntity(uri, OpenWeatherResponse.class);
            OpenWeatherResponse body = response.getBody();
            if (body == null) {
                throw new WeatherSdkException("OpenWeather API returned an empty payload");
            }
            return body;
        } catch (HttpClientErrorException.NotFound e) {
            throw new WeatherSdkException("City '" + city + "' was not found by OpenWeather", e);
        } catch (HttpClientErrorException e) {
            throw new WeatherSdkException("OpenWeather API responded with status " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new WeatherSdkException("Failed to communicate with OpenWeather API", e);
        }
    }

    public OpenWeatherResponse fetchCurrentWeatherByCoordinates(String apiKey, double latitude, double longitude) {
        // Validate coordinates
        if (latitude < -90 || latitude > 90) {
            throw new WeatherSdkException("Latitude must be between -90 and 90, got: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new WeatherSdkException("Longitude must be between -180 and 180, got: " + longitude);
        }

        URI uri = UriComponentsBuilder.fromHttpUrl(properties.getBaseUrl())
                .queryParam("lat", latitude)
                .queryParam("lon", longitude)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .build(true)
                .toUri();

        try {
            ResponseEntity<OpenWeatherResponse> response = restTemplate.getForEntity(uri, OpenWeatherResponse.class);
            OpenWeatherResponse body = response.getBody();
            if (body == null) {
                throw new WeatherSdkException("OpenWeather API returned an empty payload");
            }
            return body;
        } catch (HttpClientErrorException e) {
            throw new WeatherSdkException("OpenWeather API responded with status " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new WeatherSdkException("Failed to communicate with OpenWeather API", e);
        }
    }
}
