package com.org.shortuploader.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyManagerHolder {
    private static ApiKeyManager apiKeyManager;

    @Autowired
    public ApiKeyManagerHolder(ApiKeyManager apiKeyManager) {
        ApiKeyManagerHolder.apiKeyManager = apiKeyManager;
    }

    public static ApiKeyManager getManager() {
        return apiKeyManager;
    }
}
