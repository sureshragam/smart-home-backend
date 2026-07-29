package com.suresh.smarthome.alexa.util;

import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import org.springframework.stereotype.Component;

@Component
public class AlexaResponseBuilder {

    public AlexaResponse tell(String speech) {

        return AlexaResponse.builder()
                .version("1.0")
                .response(
                        AlexaResponse.Response.builder()
                                .outputSpeech(
                                        AlexaResponse.OutputSpeech.builder()
                                                .type("PlainText")
                                                .text(speech)
                                                .build()
                                )
                                .shouldEndSession(true)
                                .build()
                )
                .build();
    }
}