package com.example;

public interface WeatherService {
    WeatherInfo getWeather(String city);
    WeatherInfo getWeatherByCoordinates(double latitude, double longitude);
}