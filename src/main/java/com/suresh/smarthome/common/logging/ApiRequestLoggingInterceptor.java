package com.suresh.smarthome.common.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class ApiRequestLoggingInterceptor implements HandlerInterceptor, WebMvcConfigurer {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiRequestLoggingInterceptor.class);
    private static final String START_TIME_ATTRIBUTE =
            ApiRequestLoggingInterceptor.class.getName() + ".startTime";
    private static final String HEALTH_PATH = "/api/health";
    private static final String SENSOR_READING_PATH = "/api/sensor-readings";
    private static final String DEVICE_HEARTBEAT_PATH = "/api/devices/heartbeat";
    private static final String MOTION_EVENT_PATH = "/api/activities/motion";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/**");
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {
        request.setAttribute(START_TIME_ATTRIBUTE, System.nanoTime());
        return true;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception) {
        Object startTime = request.getAttribute(START_TIME_ATTRIBUTE);
        if (!(startTime instanceof Long startedAt)) {
            return;
        }

        long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
        int status = response.getStatus();
        String method = request.getMethod();
        String path = request.getRequestURI();

        if (status >= HttpServletResponse.SC_INTERNAL_SERVER_ERROR) {
            logger.error("API request {} {} completed with status {} in {} ms",
                    method, path, status, durationMs);
        } else if (status >= HttpServletResponse.SC_BAD_REQUEST) {
            logger.warn("API request {} {} completed with status {} in {} ms",
                    method, path, status, durationMs);
        } else if (isHighVolumeRequest(path)) {
            logger.debug("API request {} {} completed with status {} in {} ms",
                    method, path, status, durationMs);
        } else if (HEALTH_PATH.equals(path)) {
            logger.debug("Health request completed with status {} in {} ms",
                    status, durationMs);
        } else {
            logger.info("API request {} {} completed with status {} in {} ms",
                    method, path, status, durationMs);
        }
    }

    private boolean isHighVolumeRequest(String path) {
        return SENSOR_READING_PATH.equals(path)
                || DEVICE_HEARTBEAT_PATH.equals(path)
                || MOTION_EVENT_PATH.equals(path);
    }
}
