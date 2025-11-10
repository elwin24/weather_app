package com.example.weathersdk.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeatherResponse {

    private final Weather weather;
    private final Temperature temperature;
    private final Integer visibility;
    private final Wind wind;
    private final Long datetime;
    private final Sys sys;
    private final Integer timezone;
    private final String name;

    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Weather {
        private final String main;
        private final String description;
    }

    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Temperature {
        private final Double temp;
        @JsonProperty("feels_like")
        private final Double feelsLike;
    }

    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Wind {
        private final Double speed;
    }

    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Sys {
        private final Long sunrise;
        private final Long sunset;
    }
}
