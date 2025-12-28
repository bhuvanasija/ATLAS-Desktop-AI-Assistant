package com.genuinecoder.aiassistant.util;

import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;
import javax.net.ssl.HttpsURLConnection;
import java.io.*;

public class WeatherService {

    // Delhi coordinates (default for weather)
    private static final String API_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=28.61&longitude=77.23&current_weather=true&timezone=auto";

    /**
     * 🌦 Fetches weather and current local time.
     */
    public static String getWeatherSummary() {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) response.append(line);
            in.close();

            JSONObject json = new JSONObject(response.toString());
            JSONObject current = json.getJSONObject("current_weather");

            double temp = current.getDouble("temperature");
            double wind = current.getDouble("windspeed");
            String time = current.getString("time"); // ISO format: 2025-10-27T14:30
            String formattedTime = time.replace("T", " ");

            return "🕒 Current time: " + formattedTime +
                    "\n🌡 Temperature: " + temp + "°C" +
                    "\n💨 Wind speed: " + wind + " km/h.";
        } catch (Exception e) {
            return "Failed to fetch weather/time: " + e.getMessage();
        }
    }

    /**
     * 🕓 Fetches current time for a given timezone (e.g., "Asia/Kolkata").
     */
    public static String getTimeForZone() {
        try {
            String urlStr = "https://worldtimeapi.org/api/timezone/" + "Asia/Kolkata";

            URL url = new URL(urlStr);
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "JavaFX-Assistant/1.0");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                return "Failed to fetch time: HTTP error " + responseCode;
            }

            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) response.append(line);

                JSONObject json = new JSONObject(response.toString());
                String datetime = json.getString("datetime");
                String abbreviation = json.optString("abbreviation", "");

                String formattedTime = datetime.substring(0, 19).replace("T", " ");
                return "🕓 Current time in " + " (" + abbreviation + "): " + formattedTime;
            }
        } catch (Exception e) {
            e.printStackTrace();
            String localTime = java.time.LocalDateTime.now().toString().replace("T", " ");
            return  localTime;
        }
    }
}