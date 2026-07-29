package com.suresh.smarthome.alexa.service;

import com.suresh.smarthome.alexa.enums.AlexaIntent;
import com.suresh.smarthome.alexa.handler.IntentHandler;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class IntentDispatcher {

    private final List<IntentHandler> handlers;

    private final Map<AlexaIntent, IntentHandler> handlerMap =
            new EnumMap<>(AlexaIntent.class);

    @PostConstruct
    public void init() {

        handlers.forEach(handler ->
                handlerMap.put(handler.supports(), handler)
        );
    }

    public IntentHandler getHandler(AlexaIntent intent) {
        return handlerMap.get(intent);
    }
}