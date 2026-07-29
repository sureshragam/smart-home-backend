package com.suresh.smarthome.alexa.service;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.enums.AlexaIntent;
import com.suresh.smarthome.alexa.handler.IntentHandler;
import com.suresh.smarthome.alexa.util.AlexaResponseBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AlexaService {

    private final IntentDispatcher dispatcher;
    private final AlexaResponseBuilder responseBuilder;

    public AlexaResponse handleRequest(AlexaRequest request) {

        AlexaIntent intent = resolveIntent(request);

        IntentHandler handler = dispatcher.getHandler(intent);

        if (handler == null) {
            return responseBuilder.tell(
                    "Sorry, I don't know how to handle that request yet."
            );
        }

        return handler.handle(request);
    }

    private AlexaIntent resolveIntent(AlexaRequest request) {

        if ("LaunchRequest".equals(request.getRequest().getType())) {
            return AlexaIntent.LAUNCH;
        }

        if (request.getRequest().getIntent() == null) {
            return AlexaIntent.UNKNOWN;
        }

        return switch (request.getRequest().getIntent().getName()) {

            case "GetTemperatureIntent" -> AlexaIntent.GET_TEMPERATURE;

            case "GetHumidityIntent" -> AlexaIntent.GET_HUMIDITY;

            case "GetMotionIntent" -> AlexaIntent.GET_MOTION;

            default -> AlexaIntent.UNKNOWN;
        };
    }
}