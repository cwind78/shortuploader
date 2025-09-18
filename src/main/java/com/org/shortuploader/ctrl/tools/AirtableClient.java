package com.org.shortuploader.ctrl.tools;

import com.org.shortuploader.enums.ServiceProvider;
import com.org.shortuploader.util.HttpUtils;
import com.org.shortuploader.util.JsonUtil;
import com.org.shortuploader.vo.GroqResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AirtableClient {
    @Value("${app.internal-proxy-url}")
    String internalProxyUrl;
    ServiceProvider serviceProvider;
    HttpUtils httpUtils;
    JsonUtil jsonUtil;
    public AirtableClient(HttpUtils httpUtils, JsonUtil jsonUtil) {
        this.httpUtils = httpUtils;
        this.jsonUtil = jsonUtil;
    }

    // CREATE
    public String createRecord(GroqResponse groqResponse) throws Exception {
        serviceProvider = ServiceProvider.fromString("airtable");

        Map<String, Object> fields = new HashMap<>();
        fields.put("title", groqResponse.getTitle());
        fields.put("explain", groqResponse.getDescription());
        fields.put("프람프트1", groqResponse.getPrompt1());
        fields.put("프람프트2", groqResponse.getPrompt2());
//        fields.put("프람프트3", groqResponse.getPrompt3());
//        fields.put("프람프트4", groqResponse.getPrompt4());
//        fields.put("프람프트5", groqResponse.getPrompt5());
        fields.put("이미지1", List.of(Map.of("url", internalProxyUrl + "proxy/image/" + groqResponse.getImage1().getName())));
        fields.put("이미지2", List.of(Map.of("url", internalProxyUrl + "proxy/image/" + groqResponse.getImage2().getName())));
//        fields.put("이미지3", internalProxyUrl + "proxy/image/" + groqResponse.getImage3().getName());
//        fields.put("이미지4", internalProxyUrl + "proxy/image/" + groqResponse.getImage4().getName());
//        fields.put("이미지5", internalProxyUrl + "proxy/image/" + groqResponse.getImage5().getName());
        fields.put("영상", List.of(Map.of("url", internalProxyUrl + "proxy/video/" + groqResponse.getVideo().getName())));
        fields.put("음성파일", List.of(Map.of("url", internalProxyUrl + "proxy/speech/" + groqResponse.getSpeech().getName())));

        Map<String, Object> record = new HashMap<>();
        record.put("fields", fields);

        ResponseEntity<String> response = (ResponseEntity<String>) httpUtils.callApi(
                HttpMethod.POST,
                serviceProvider.getBaseUrl(),
                serviceProvider.getHeaders(),
                null,
                jsonUtil.getMapper().writeValueAsString(record),
                String.class
        );

        return response.getBody();
    }
}
