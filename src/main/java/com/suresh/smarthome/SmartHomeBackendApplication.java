package com.suresh.smarthome;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.suresh.smarthome.security.apikey.ApiKeyProperties;

@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
@EnableConfigurationProperties({
    ApiKeyProperties.class
})
public class SmartHomeBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartHomeBackendApplication.class, args);
	}

}
