package com.suresh.smarthome.alexa.service;

import com.suresh.smarthome.alexa.handler.IntentHandler;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class IntentDispatcher {

    private final List<IntentHandler> handlers;

    private final Map<String, IntentHandler> handlerMap = new HashMap<>();

    @PostConstruct
    public void init() {

        handlers.forEach(handler ->
                handlerMap.put(handler.requestName(), handler)
        );
    }

    public IntentHandler getHandler(String requestName) {
        return handlerMap.get(requestName);
    }
}