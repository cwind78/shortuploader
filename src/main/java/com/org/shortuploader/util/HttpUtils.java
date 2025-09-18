package com.org.shortuploader.util;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class HttpUtils {
    private final RestTemplate restTemplate = new RestTemplate();

    public ResponseEntity<?> callApi(
            HttpMethod method,
            String url,
            Map<String, String> headers,
            Map<String, ?> queryParams,
            String body,
            Class<?> responseType
    ) {
        // 헤더 세팅
        ResponseEntity<?> response;
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null) {
            headers.forEach(httpHeaders::add);
        }

        // Body 세팅
        HttpEntity<String> entity = new HttpEntity<>(body, httpHeaders);

        // URL + 쿼리파라미터
        String finalUrl = url;
        if (queryParams != null && !queryParams.isEmpty()) {
            StringBuilder sb = new StringBuilder(url).append("?");
            queryParams.forEach((k, v) -> sb.append(k).append("=").append(v).append("&"));
            finalUrl = sb.substring(0, sb.length() - 1);
        }

        response = restTemplate.exchange(finalUrl, method, entity, responseType);

        // Redirect 처리
        if (response.getStatusCode().is3xxRedirection()) {
            String redirectUrl = response.getHeaders().getLocation().toString();
            if (redirectUrl.startsWith("http://")) {
                redirectUrl = redirectUrl.replace("http://", "https://"); // 보안 보정
            }

            response = restTemplate.exchange(
                    redirectUrl,
                    method,
                    entity,
                    responseType
            );
        }

        return response;
    }
}
