package com.example;

public class ClientApp {
    public static void main(String[] args) {
        WeatherService weatherService = RpcClientProxy.create(
                WeatherService.class, 
                "localhost", 
                8080, 
                "WeatherService"
        );

        try {
            WeatherInfo beijing = weatherService.getWeather("Beijing");
            System.out.println("Weather in Beijing: " + beijing);

            WeatherInfo shanghai = weatherService.getWeather("Shanghai");
            System.out.println("Weather in Shanghai: " + shanghai);

            WeatherInfo location = weatherService.getWeatherByCoordinates(39.9042, 116.4074);
            System.out.println("Weather by coordinates: " + location);

        } catch (Exception e) {
            System.err.println("Failed to get weather information: " + e.getMessage());
            e.printStackTrace();
        }
    }
}