package com.suresh.smarthome.security.apikey;

import java.util.Collections;

import org.springframework.security.authentication.AbstractAuthenticationToken;

public class ApiKeyAuthenticationToken
        extends AbstractAuthenticationToken {

    private static final long serialVersionUID = 1L;
	private final String apiKey;

    public ApiKeyAuthenticationToken(String apiKey) {

        super(Collections.emptyList());

        this.apiKey = apiKey;

        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return apiKey;
    }

    @Override
    public Object getPrincipal() {
        return "SAVI";
    }

}