package com.genuinecoder.aiassistant.util;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;

public class CommandProcessor {

    // 🔹 Map to store app names and their executable paths
    private static final Map<String, String> apps = new HashMap<>();

    static {
        // 📝 Default Windows Apps
        apps.put("notepad", "notepad");
        apps.put("calculator", "calc");
        apps.put("paint", "mspaint");
        apps.put("command prompt", "cmd /c start cmd");
        apps.put("file explorer", "explorer");

        // 🌐 Browsers
        apps.put("chrome", "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe");
        apps.put("firefox", "C:\\Program Files\\Mozilla Firefox\\firefox.exe");
        apps.put("edge", "C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe");
        apps.put("brave", "C:\\Program Files\\BraveSoftware\\Brave-Browser\\Application\\brave.exe");

        // 💻 Developer Tools
        apps.put("vs code", "C:\\Users\\YourUserName\\AppData\\Local\\Programs\\Microsoft VS Code\\Code.exe");
        apps.put("visual studio", "C:\\Program Files\\Microsoft Visual Studio\\2022\\Community\\Common7\\IDE\\devenv.exe");
        apps.put("intellij", "C:\\Program Files\\JetBrains\\IntelliJ IDEA 2023.2\\bin\\idea64.exe");
        apps.put("eclipse", "C:\\Program Files\\eclipse\\eclipse.exe");
        apps.put("pycharm", "C:\\Program Files\\JetBrains\\PyCharm 2023.2\\bin\\pycharm64.exe");

        // 🎵 Media Apps
        apps.put("vlc", "C:\\Program Files\\VideoLAN\\VLC\\vlc.exe");
        apps.put("spotify", "C:\\Users\\YourUserName\\AppData\\Roaming\\Spotify\\Spotify.exe");
        apps.put("windows media player", "C:\\Program Files\\Windows Media Player\\wmplayer.exe");

        // 📦 Office Apps
        apps.put("word", "C:\\Program Files\\Microsoft Office\\root\\Office16\\WINWORD.EXE");
        apps.put("excel", "C:\\Program Files\\Microsoft Office\\root\\Office16\\EXCEL.EXE");
        apps.put("powerpoint", "C:\\Program Files\\Microsoft Office\\root\\Office16\\POWERPNT.EXE");
        apps.put("onenote", "C:\\Program Files\\Microsoft Office\\root\\Office16\\ONENOTE.EXE");

        // 💬 Communication
        apps.put("whatsapp", "C:\\Users\\lenovo\\AppData\\Local\\WhatsApp\\WhatsApp.exe");
        apps.put("telegram", "C:\\Users\\lenovo\\AppData\\Roaming\\Telegram Desktop\\Telegram.exe");
        apps.put("discord", "C:\\Users\\lenovo\\AppData\\Local\\Discord\\Update.exe --processStart Discord.exe");

        // 📁 System Tools
        apps.put("control panel", "control");
        apps.put("task manager", "taskmgr");
        apps.put("settings", "cmd /c start ms-settings:");
    }

    /**
     * Execute a user command (like "open notepad" or "what's the weather")
     * Returns a response message for the assistant to speak/display.
     */
    public static String executeCommand(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }

        input = input.toLowerCase().trim();

        try {
            // 🌦 Handle weather queries
            // 🌦 Handle weather queries
            if (input.contains("weather") || input.contains("temperature")) {
                try {
                    String weather = WeatherService.getWeatherSummary();

                    // Ensure clean UI formatting
                    return "🌦 Weather Update:\n" + weather;

                } catch (Exception e) {
                    return "⚠ Unable to fetch weather: " + e.getMessage();
                }
            }
            if (input.contains("time") || input.contains("current time")) {
                try {
                    String time= WeatherService.getTimeForZone();

                    // Ensure clean UI formatting
                    return "🌦 time Update:\n" + time ;

                } catch (Exception e) {
                    return "⚠ Unable to fetch time: " + e.getMessage();
                }
            }

            // 🌐 Handle open website commands
            if (input.startsWith("open website") || input.startsWith("open link")) {
                String[] parts = input.split(" ");
                if (parts.length > 2) {
                    String site = parts[2].replace("www.", "");
                    if (!site.contains(".")) site += ".com";
                    Desktop.getDesktop().browse(new URI("https://www." + site));
                    return "Opening website: " + site;
                }
            }

            // 💻 Handle open app commands
            for (String appName : apps.keySet()) {
                if (input.contains("open " + appName)) {
                    Runtime.getRuntime().exec(apps.get(appName));
                    return "Opening " + appName + "...";
                }
            }

            // ❌ If not recognized
            return null;

        } catch (IOException | URISyntaxException e) {
            e.printStackTrace();
            return "⚠ Error executing command: " + e.getMessage();
        }
    }

    // 🧠 Example test
    public static void main(String[] args) {
        System.out.println(executeCommand("open chrome"));
        System.out.println(executeCommand("what's the weather"));
        System.out.println(executeCommand("open notepad"));
    }
}