package com.org.shortuploader.enums;

import com.org.shortuploader.util.ApiKeyManager;
import com.org.shortuploader.util.ApiKeyManagerHolder;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public enum ServiceProvider {

    GROQ("https://api.groq.com/openai/v1/chat/completions", new HashMap<>() {{
        put("Authorization", "{api_key}");
        put("Content-Type", "application/json");
    }}),

    ELEVENLABS("https://api.elevenlabs.io/v1/text-to-speech/EXAVITQu4vr4xnSDxMaL/", new HashMap<>() {{
        put("xi-api-key", "{api_key}");
        put("Accept", "audio/mpeg");
        put("Content-Type", "application/json");
    }}),

    AIRTABLE("https://api.airtable.com/v0/app0832FNjbbvcUUn/Table1", new HashMap<>() {{
        put("Authorization", "{api_key}");
        put("Content-Type", "application/json");
    }}),

    JSON2VIDEO("https://api.json2video.com/v2/movies", new HashMap<>() {{
        put("x-api-key", "{api_key}");
        put("Content-Type", "application/json");
    }}),

    DROPBOX("https://content.dropboxapi.com/2/files", new HashMap<>() {{
        put("Authorization", "{api_key}");
        put("Content-Type", "application/octet-stream");
        // 업로드 시 필요:
        // put("Dropbox-API-Arg", "{\"path\": \"/folder/file.mp3\",\"mode\":\"add\",\"autorename\":true}");
    }}),

    STABLEHORDE_TEXTTO("https://stablehorde.net/api/v2/generate/async", new HashMap<>() {{
        put("apikey", "{api_key}");
        put("Content-Type", "application/json");
    }}),

    STABLEHORDE_TOIMAGE("https://stablehorde.net/api/v2/generate/status/", new HashMap<>() {{
        put("apikey", "{api_key}");
    }});

    private final String baseUrl;
    private final Map<String, String> headers;

    ServiceProvider(String baseUrl, Map<String, String> headers) {
        this.baseUrl = baseUrl;
        this.headers = Collections.unmodifiableMap(headers); // 불변 맵으로 저장
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public Map<String, String> getHeaders() {
        Map<String, String> resolved = new HashMap<>();
        ApiKeyManager manager = ApiKeyManagerHolder.getManager();

        headers.forEach((k, v) -> {
            // {SERVICE_ACCESS_TOKEN} 형태의 플레이스홀더를 실제 키로 치환
            String replaced = v.replaceAll("\\{.+?\\}", manager.getKey(this.name().toLowerCase()));
            resolved.put(k, replaced);
        });

        return resolved;
    }

    public static ServiceProvider fromString(String name) {
        for (ServiceProvider sp : ServiceProvider.values()) {
            if (sp.name().equalsIgnoreCase(name)) {
                return sp;
            }
        }
        throw new IllegalArgumentException("Unknown ServiceProvider: " + name);
    }
}
