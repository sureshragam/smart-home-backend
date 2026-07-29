package com.suresh.smarthome.alexa.controller;

import com.suresh.smarthome.alexa.dto.request.AlexaRequest;
import com.suresh.smarthome.alexa.dto.response.AlexaResponse;
import com.suresh.smarthome.alexa.service.AlexaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alexa")
@RequiredArgsConstructor
public class AlexaController {

    private final AlexaService alexaService;

    @PostMapping
    public AlexaResponse handleAlexaRequest(
            @RequestBody AlexaRequest request
    ) {

        return alexaService.handleRequest(request);
    }
}	