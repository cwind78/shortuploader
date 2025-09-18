package com.org.shortuploader.ctrl.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.org.shortuploader.enums.ServiceProvider;
import com.org.shortuploader.util.HttpUtils;
import com.org.shortuploader.util.JsonUtil;
import com.org.shortuploader.vo.GroqRequest;
import com.org.shortuploader.vo.Message;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GroqLLMCtrl implements LLMCtrl<String> {
    ServiceProvider serviceProvider;
    HttpUtils httpUtils;
    JsonUtil jsonUtil;
    public GroqLLMCtrl(HttpUtils httpUtils, JsonUtil jsonUtil) {
        this.httpUtils = httpUtils;
        this.jsonUtil = jsonUtil;
    }

    @Override
    public String getResponse(String prompt) throws Exception {
        serviceProvider = ServiceProvider.fromString("groq");
        Message message = new Message("user", prompt);
        GroqRequest groqRequest = GroqRequest.builder()
                .model("llama-3.3-70b-versatile")
                .messages(List.of(message))
                .build();

        ResponseEntity<String> response = (ResponseEntity<String>) httpUtils.callApi(
                        HttpMethod.POST,
                        serviceProvider.getBaseUrl(),
                        serviceProvider.getHeaders(),
                        null,
                        jsonUtil.toJson(groqRequest),
                        String.class
                );

        // 2. JSON 파싱
        JsonNode root = jsonUtil.getMapper().readTree(response.getBody());

        // 3. content 노드 추출 (첫 번째 choice 기준)
        JsonNode contentNode = root
                .path("choices")
                .get(0)
                .path("message")
                .path("content");

        // 4. 문자열로 반환
        return contentNode.asText();
    }
}
