package com.suresh.smarthome.alexa.service;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.handler.IntentHandler;
import com.suresh.smarthome.alexa.speech.SpeechService;
import com.suresh.smarthome.alexa.util.AlexaResponseBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlexaService {

    private final IntentDispatcher dispatcher;
    private final AlexaResponseBuilder responseBuilder;
    private final SpeechService speechService;

    public AlexaResponse handleRequest(AlexaRequest request) {

        String requestName = request.getRequest().getType();

        if ("IntentRequest".equals(requestName)
                && request.getRequest().getIntent() != null) {

            requestName = request.getRequest()
                    .getIntent()
                    .getName();
        }

        IntentHandler handler = dispatcher.getHandler(requestName);

        if (handler == null) {
            log.warn("Received unsupported Alexa request");
            return responseBuilder.tell(
                    speechService.unknownRequest()
            );
        }

        log.debug("Dispatching Alexa request type {}", requestName);
        return handler.handle(request);
    }
}