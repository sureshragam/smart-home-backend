package com.suresh.smarthome.alexa.speech;

import org.springframework.stereotype.Service;

@Service
public class SpeechService {

    public String welcome() {

        return "Welcome to SAVI. How can I help you today?";
    }

    public String temperature(double temperature) {

        if (temperature >= 35) {
            return String.format(
                    "Warning. The current temperature is %.1f degrees Celsius.",
                    temperature
            );
        }

        if (temperature >= 30) {
            return String.format(
                    "The room is a little warm. The current temperature is %.1f degrees Celsius.",
                    temperature
            );
        }

        return String.format(
                "The current temperature is %.1f degrees Celsius.",
                temperature
        );
    }

    public String noTemperatureReading() {

        return "Sorry, I couldn't find any temperature readings.";
    }

    public String featureComingSoon(String feature) {

        return String.format(
                "%s support is coming soon.",
                feature
        );
    }

    public String unknownRequest() {

        return "Sorry, I don't know how to handle that request yet.";
    }
}