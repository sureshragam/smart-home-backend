package com.suresh.smarthome.alexa.service;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.util.AlexaResponseBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AlexaService {

    private final AlexaResponseBuilder responseBuilder;

    public AlexaResponse handleRequest(AlexaRequest request) {

        return responseBuilder.tell(
                "The room temperature is 28 degrees Celsius."
        );
    }
}