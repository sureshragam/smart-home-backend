package com.suresh.smarthome.security.apikey;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "integration")
public class ApiKeyProperties {

    private String apiKey;

}