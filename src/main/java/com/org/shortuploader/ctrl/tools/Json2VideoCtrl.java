package com.org.shortuploader.ctrl.tools;

import com.org.shortuploader.enums.ServiceProvider;
import com.org.shortuploader.util.HttpUtils;
import com.org.shortuploader.util.JsonUtil;
import com.org.shortuploader.vo.GroqResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.*;

@Slf4j
@Component
public class Json2VideoCtrl implements VideoCtrl {
    @Value("${app.internal-proxy-url}")
    String internalProxyUrl;
    ServiceProvider serviceProvider;
    HttpUtils httpUtils;
    JsonUtil jsonUtil;
    public Json2VideoCtrl(HttpUtils httpUtils, JsonUtil jsonUtil) {
        this.httpUtils = httpUtils;
        this.jsonUtil = jsonUtil;
    }

    @Override
    public File getResponse(GroqResponse groqResponse) throws Exception {
        serviceProvider = ServiceProvider.fromString("json2video");
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", UUID.randomUUID().toString());
        payload.put("comment", groqResponse.getTitle());
        payload.put("resolution", "instagram-story"); // 1080x1920
        payload.put("quality", "high");
        payload.put("width", 1080);
        payload.put("height", 1920);

        // ===== Scene 구성 =====
        Map<String, Object> scene = new HashMap<>();
        scene.put("id", UUID.randomUUID().toString());
        scene.put("comment", "Main Scene");

        List<Map<String, Object>> elements = new ArrayList<>();

        File value;
        String prompt;
        for (int i = 0; i < 5; i++) {
            value = (File) GroqResponse.class.getMethod("getImage" + (i + 1)).invoke(groqResponse);
            if (value == null) {
                continue;
            }

            Map<String, Object> imgElement = new HashMap<>();
            imgElement.put("id", UUID.randomUUID().toString());
            imgElement.put("type", "image");
            imgElement.put("src", internalProxyUrl+"proxy/image/"+value.getName()); //n그록으로 로컬에 업로드 되어 있는 파일의 링크를 보낼때 프록시를 이용해서 다운로드 할 수 있도록 했지만 n그록 주소가 변경 되면 프로퍼티를 계속 변경해야 하기 때문에 dropbox로 변경
//            imgElement.put("src", groqResponse.getFileDownloadUrls().get(i)); //json2video가 이 url을 인지 못함
            imgElement.put("duration", 5); // 이미지별 3초
            imgElement.put("start", i*5);
            imgElement.put("position", "center-center");
            imgElement.put("comment", "이미지"+(i + 1));
            elements.add(imgElement);
        }

        // 오디오 추가
        Map<String, Object> audio = new HashMap<>();
        audio.put("id", UUID.randomUUID().toString());
        audio.put("type", "audio");
        audio.put("src", internalProxyUrl+"proxy/speech/"+groqResponse.getSpeech().getName());
        //audio.put("src", groqResponse.getFileDownloadUrls().get(groqResponse.getFileDownloadUrls().size() - 1)); //json2video가 이 url을 인지 못함
        audio.put("start", 0);
        elements.add(audio);

        // 자막(설명 텍스트)
//        prompt = (String) GroqResponse.class.getMethod("getPrompt" + (i + 1)).invoke(groqResponse);
        Map<String, Object> subtitle = new HashMap<>();
        subtitle.put("id", UUID.randomUUID().toString());
        subtitle.put("type", "subtitles");
        subtitle.put("language", "ko");
//        subtitle.put("duration", 5); // 이미지별 3초
//        subtitle.put("start", i*5);
        subtitle.put("settings", Map.of(
                "style", "boxed-line",
                "font-family", "Korean Bold",
                "font-size", 100,
                "position", "bottom-center",
                "all-caps", false
        ));
        subtitle.put("comment", groqResponse.getDescription());
        elements.add(subtitle);

        scene.put("elements", elements);
        scene.put("duration", 10);

        payload.put("scenes", List.of(scene));

        System.out.println(jsonUtil.getMapper().writeValueAsString(payload));

        // ===== API 호출 =====
        ResponseEntity<Map> response = (ResponseEntity<Map>) httpUtils.callApi(
                HttpMethod.POST,
                serviceProvider.getBaseUrl(),
                serviceProvider.getHeaders(),
                null,
                jsonUtil.getMapper().writeValueAsString(payload),
                Map.class
        );

        Map renderBody = response.getBody();
        if (renderBody == null || !renderBody.containsKey("project")) {
            throw new RuntimeException("렌더 요청 실패: project ID 없음");
        }
        String projectId = (String) renderBody.get("project");
//        System.out.println("렌더 요청 성공, projectId = " + projectId);

        File outputFile = null;
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < 600000) { // 최대 30초 대기
            ResponseEntity<String> statusResp = (ResponseEntity<String>) httpUtils.callApi(
                    HttpMethod.GET,
                    serviceProvider.getBaseUrl()+"?project="+projectId,
                    serviceProvider.getHeaders(),
                    null,
                    null,
                    String.class
            );

            String statusBody = statusResp.getBody();
            Map<String, Object> statusMap = jsonUtil.getMapper().readValue(statusBody, Map.class);
            Map<String, Object> movieMap = (Map<String, Object>) statusMap.get("movie");
            String status = movieMap != null ? (String) movieMap.get("status") : null;
            if ("done".equals(status)) {
                // 최종 비디오 URL 추출
                String videoUrl = (String) movieMap.get("url");

                outputFile = new File(System.getProperty("user.dir") + "/src/main/resources/videoes/output_" + UUID.randomUUID() + ".mp4");
                URL url = new URL(videoUrl);
                try (ReadableByteChannel rbc = Channels.newChannel(url.openStream());
                    FileOutputStream fos = new FileOutputStream(outputFile)) {
                    fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
                }
                break;
            } else if ("error".equals(status)) {
                throw new RuntimeException("렌더링 실패: " + statusBody);
            }

            Thread.sleep(2000); // 2초 간격으로 재시도
        }

        if (outputFile == null) {
            throw new RuntimeException("타임아웃: 10분 내에 동영상 생성이 완료되지 않았습니다.");
        }

        return outputFile;
    }
}
