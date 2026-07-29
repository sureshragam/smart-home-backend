package com.suresh.smarthome.alexa.handler;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.speech.SpeechService;
import com.suresh.smarthome.alexa.util.AlexaResponseBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LaunchHandler implements IntentHandler {

    private final AlexaResponseBuilder responseBuilder;
    private final SpeechService speechService;
    @Override
    public String requestName() {
        return "LaunchRequest";
    }

    @Override
    public AlexaResponse handle(AlexaRequest request) {

    	return responseBuilder.tell(
    	        speechService.welcome()
    	);
    }
}