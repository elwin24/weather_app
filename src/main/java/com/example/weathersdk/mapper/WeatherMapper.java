package com.example.weathersdk.mapper;

import com.example.weathersdk.dto.WeatherResponse;
import com.example.weathersdk.dto.external.OpenWeatherResponse;
import org.springframework.stereotype.Component;

@Component
public class WeatherMapper {
    public WeatherResponse toWeatherResponse(OpenWeatherResponse source) {
        if (source == null) {
            return null;
        }

        // Take the first weather description from the list
        // OpenWeather API returns the first/best matching city, and we use the first weather condition
        OpenWeatherResponse.WeatherDescription weatherDescription = (source.getWeather() != null && !source.getWeather().isEmpty())
                ? source.getWeather().get(0)
                : null;

        WeatherResponse.Weather weather = weatherDescription == null ? null : WeatherResponse.Weather.builder()
                .main(weatherDescription.getMain())
                .description(weatherDescription.getDescription())
                .build();

        OpenWeatherResponse.Temperature temperatureSource = source.getTemperature();
        WeatherResponse.Temperature temperature = temperatureSource == null ? null : WeatherResponse.Temperature.builder()
                .temp(temperatureSource.getTemp())
                .feelsLike(temperatureSource.getFeelsLike())
                .build();

        OpenWeatherResponse.Wind windSource = source.getWind();
        WeatherResponse.Wind wind = windSource == null ? null : WeatherResponse.Wind.builder()
                .speed(windSource.getSpeed())
                .build();

        OpenWeatherResponse.Sys sysSource = source.getSys();
        WeatherResponse.Sys sys = sysSource == null ? null : WeatherResponse.Sys.builder()
                .sunrise(sysSource.getSunrise())
                .sunset(sysSource.getSunset())
                .build();

        return WeatherResponse.builder()
                .weather(weather)
                .temperature(temperature)
                .visibility(source.getVisibility())
                .wind(wind)
                .datetime(source.getTimestamp())
                .sys(sys)
                .timezone(source.getTimezone())
                .name(source.getName())
                .build();
    }
}
