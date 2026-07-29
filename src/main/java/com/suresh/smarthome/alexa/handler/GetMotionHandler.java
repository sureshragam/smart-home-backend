package com.suresh.smarthome.alexa.handler;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.util.AlexaResponseBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetMotionHandler implements IntentHandler {

    private final AlexaResponseBuilder responseBuilder;

    @Override
    public String requestName() {
        return "GetMotionIntent";
    }

    @Override
    public AlexaResponse handle(AlexaRequest request) {

        return responseBuilder.tell(
                "Motion status is coming soon."
        );
    }
}