package com.org.shortuploader.ctrl.tools;

import com.org.shortuploader.enums.ServiceProvider;
import com.org.shortuploader.util.HttpUtils;
import com.org.shortuploader.util.JsonUtil;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.util.UUID;

@Component
public class ElevenlabsSpeechCtrl implements SpeechCtrl {
    ServiceProvider serviceProvider;
    HttpUtils httpUtils;
    JsonUtil jsonUtil;
    public ElevenlabsSpeechCtrl(HttpUtils httpUtils, JsonUtil jsonUtil) {
        this.httpUtils = httpUtils;
        this.jsonUtil = jsonUtil;
    }

    @Override
    public File getResponse(String prompt) throws Exception {
        serviceProvider = ServiceProvider.fromString("elevenlabs");
        String body = "{\"text\":\"" + prompt + "\"" +
                ", \"model_id\": \"eleven_multilingual_v1\"" +
                ", \"voice_settings\": {" +
                "  \"stability\": 1" +
                ", \"style\": 1" +
                ", \"use_speaker_boost\": true" +
                ", \"similarity_boost\": 1}}";
        String basePath = System.getProperty("user.dir") + "/src/main/resources/speech";

        ResponseEntity<byte[]> response = (ResponseEntity<byte[]>) httpUtils.callApi(
                HttpMethod.POST,
                serviceProvider.getBaseUrl(),
                serviceProvider.getHeaders(),
                null,
                body,
                byte[].class
        );

        File dir = new File(basePath);
        if (!dir.exists()) {
            dir.mkdirs(); // 디렉터리 없으면 생성
        }

        File file = new File(dir, "output_" + UUID.randomUUID() + ".mp3");

        // 6. 바이트 → 파일 저장
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(response.getBody());
        }

        return file;
    }
}
