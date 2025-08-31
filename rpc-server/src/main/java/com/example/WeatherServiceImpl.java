package com.example;

import java.util.Random;

public class WeatherServiceImpl implements WeatherService {
    private Random random = new Random();

    @Override
    public WeatherInfo getWeather(String city) {
        double temperature = 15 + random.nextDouble() * 20;
        String[] descriptions = {"Sunny", "Cloudy", "Rainy", "Snowy", "Partly Cloudy"};
        String description = descriptions[random.nextInt(descriptions.length)];
        double humidity = 30 + random.nextDouble() * 70;
        double windSpeed = random.nextDouble() * 15;

        return new WeatherInfo(city, temperature, description, humidity, windSpeed);
    }

    @Override
    public WeatherInfo getWeatherByCoordinates(double latitude, double longitude) {
        String city = "Location(" + latitude + ", " + longitude + ")";
        return getWeather(city);
    }
}