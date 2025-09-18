package com.org.shortuploader.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class ApiKeyManager {
    @Autowired
    JsonUtil jsonUtil;
    private Map<String, String> API_KEYS;

    public void getApiKeys() {
        try {
            String json = System.getenv("APP_API_KEYS");
            API_KEYS = jsonUtil.getMapper().readValue(json, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("API 키 로드 실패", e);
        }
    }

    public String getKey(String service) {
        if (this.API_KEYS == null) {
            getApiKeys();
        }
        return API_KEYS.get(service);
    }
}
