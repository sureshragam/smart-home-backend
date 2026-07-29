package com.suresh.smarthome.alexa.handler;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;

public interface IntentHandler {

    /**
     * Alexa request name.
     *
     * Examples:
     * LaunchRequest
     * GetTemperatureIntent
     * GetHumidityIntent
     */
    String requestName();

    AlexaResponse handle(AlexaRequest request);

}