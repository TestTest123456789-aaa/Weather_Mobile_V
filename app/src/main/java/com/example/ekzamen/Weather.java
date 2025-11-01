package com.example.ekzamen;
import java.util.ArrayList;
public class Weather
{
    String temp, could, mondayAvgTemp, tuesdayAvgTemp;
    ArrayList<ArrayList<HourlyWeather>> hourlyWeatherData = new ArrayList<>();
    public Weather()
    {
        for (int i = 0; i < 7; i++) hourlyWeatherData.add(new ArrayList<>());
    }
}