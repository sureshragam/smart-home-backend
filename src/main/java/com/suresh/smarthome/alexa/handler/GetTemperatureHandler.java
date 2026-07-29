package com.suresh.smarthome.alexa.handler;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.speech.SpeechService;
import com.suresh.smarthome.alexa.util.AlexaResponseBuilder;
import com.suresh.smarthome.sensor.entity.SensorReading;
import com.suresh.smarthome.sensor.service.SensorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetTemperatureHandler implements IntentHandler {

    private final SensorService sensorService;
    private final AlexaResponseBuilder responseBuilder;
    private final SpeechService speechService;

    @Override
    public String requestName() {
        return "GetTemperatureIntent";
    }

    @Override
    public AlexaResponse handle(AlexaRequest request) {

        return sensorService.getLatestTemperatureReading()
                .map(this::buildResponse)
                .orElseGet(() ->
                        responseBuilder.tell(
                                speechService.noTemperatureReading()
                        ));
    }

    private AlexaResponse buildResponse(SensorReading reading) {

    	return responseBuilder.tell(
    	        speechService.temperature(
    	                reading.getValue()
    	        )
    	);
    }
}