package com.suresh.smarthome.alexa.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AlexaResponse {

    private String version;

    private Response response;

    @Getter
    @Setter
    @Builder
    public static class Response {

        private OutputSpeech outputSpeech;

        private boolean shouldEndSession;
    }

    @Getter
    @Setter
    @Builder
    public static class OutputSpeech {

        private String type;

        private String text;
    }
}