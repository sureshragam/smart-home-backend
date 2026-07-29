package com.suresh.smarthome.alexa.handler;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.enums.AlexaIntent;
import com.suresh.smarthome.alexa.util.AlexaResponseBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LaunchHandler implements IntentHandler {

    private final AlexaResponseBuilder responseBuilder;

    @Override
    public AlexaIntent supports() {
        return AlexaIntent.LAUNCH;
    }

    @Override
    public AlexaResponse handle(AlexaRequest request) {

        return responseBuilder.tell(
                "Welcome to SAVI. How can I help you today?"
        );
    }
}