package com.example.ekzamen;
public class HourlyWeather
{
    private String time, temperature;
    public HourlyWeather(String time, String temperature)
    {
        this.time = time;
        this.temperature = temperature;
    }
    public String getTime() { return time; }
    public String getTemperature() { return temperature; }
}