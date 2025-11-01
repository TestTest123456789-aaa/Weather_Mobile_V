package com.example.ekzamen;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import java.util.ArrayList;
public class MainActivity extends AppCompatActivity
{
    Weather weather = new Weather();
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        new GetWeather().execute();
    }
    class GetWeather extends AsyncTask<Void, Void, Void>
    {
        String body;
        @Override
        protected Void doInBackground(Void... params)
        {
            try
            {
                body = Jsoup.connect("https://api.weather.yandex.ru/v2/forecast?lat=58.0154381&lon=56.2622852")
                        .header("X-Yandex-API-Key", "demo_yandex_weather_api_key_ca6d09349ba0")
                        .ignoreContentType(true).get().text();
                JSONObject jsonObject = new JSONObject(body);
                JSONArray forecasts = jsonObject.getJSONArray("forecasts");
                for (ArrayList<HourlyWeather> weatherList : weather.hourlyWeatherData) { weatherList.clear(); };
                for (int i = 0; i < forecasts.length(); i++)
                {
                    JSONObject dailyForecast = forecasts.getJSONObject(i);
                    JSONArray hours = dailyForecast.getJSONArray("hours");
                    int sumTemp = 0, count = 0;
                    for (int j = 0; j < hours.length(); j++)
                    {
                        JSONObject hour = hours.getJSONObject(j);
                        sumTemp += hour.getInt("temp");
                        count++;
                        weather.hourlyWeatherData.get(i).add(
                                new HourlyWeather(hour.getString("hour") + ":00", hour.getInt("temp") + "°C"));
                    }
                    if (i == 1) weather.mondayAvgTemp = (sumTemp / count) + "°C";
                    else if (i == 2) weather.tuesdayAvgTemp = (sumTemp / count) + "°C";
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            return null;
        }
        @Override
        protected void onPostExecute(Void result)
        {
            try
            {
                JSONObject jsonObject = new JSONObject(body);
                ((TextView) findViewById(R.id.textView)).setText(jsonObject.getJSONObject("fact").getString("temp") + "°C");
                ((TextView) findViewById(R.id.pog)).setText(jsonObject.getJSONObject("fact").getString("condition"));

                ((TextView) findViewById(R.id.monday_avg_temp)).setText(weather.mondayAvgTemp);
                ((TextView) findViewById(R.id.tuesday_avg_temp)).setText(weather.tuesdayAvgTemp);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    }
    public void setWeather(View view)
    {
        setContentView(R.layout.weatherhous);
        addspiner();
        addHourlyWeather(0);
    }
    public void addspiner()
    {
        Spinner spinner = findViewById(R.id.spinner);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"}));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener()
        {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
            {
                addHourlyWeather(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent)
            {
                Log.d("Spinner", "No item selected");
            }
        });
    }
    public void addHourlyWeather(int dayIndex)
    {
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerView.setAdapter(new HourlyWeatherAdapter(weather.hourlyWeatherData.get(dayIndex)));
    }
    public void Back(View view)
    {
        setContentView(R.layout.activity_main);
        new GetWeather().execute();
    }
}