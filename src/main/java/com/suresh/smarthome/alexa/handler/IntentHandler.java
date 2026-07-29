package com.suresh.smarthome.alexa.handler;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.enums.AlexaIntent;

public interface IntentHandler {

    AlexaIntent supports();

    AlexaResponse handle(AlexaRequest request);
}