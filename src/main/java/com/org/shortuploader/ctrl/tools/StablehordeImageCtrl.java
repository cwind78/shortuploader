package com.org.shortuploader.ctrl.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.org.shortuploader.enums.ServiceProvider;
import com.org.shortuploader.util.HttpUtils;
import com.org.shortuploader.util.JsonUtil;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.Map;
import java.util.UUID;

@Component
public class StablehordeImageCtrl implements ImageCtrl {
    ServiceProvider serviceProvider;
    HttpUtils httpUtils;
    JsonUtil jsonUtil;
    public StablehordeImageCtrl(HttpUtils httpUtils, JsonUtil jsonUtil) {
        this.httpUtils = httpUtils;
        this.jsonUtil = jsonUtil;
    }

    @Override
    public File getResponse(String prompt) throws Exception {
        return this.getToImage(this.getTextTo(prompt));
    }

    String getTextTo(String prompt) throws Exception {
        serviceProvider = ServiceProvider.fromString("stablehorde_textto");
        String body = "{\"prompt\":\"" + prompt + "\"" +
                ", \"params\": {" +
                "  \"sampler_name\": \"k_dpmpp_2m\"" +
                ", \"width\": 512" +
                ", \"height\": 768" +
                ", \"steps\": 10" +
                ", \"n\": 1}}";
        //String basePath = System.getProperty("user.dir") + "/src/main/resources/speech";

        ResponseEntity<String> response = (ResponseEntity<String>) httpUtils.callApi(
                HttpMethod.POST,
                serviceProvider.getBaseUrl(),
                serviceProvider.getHeaders(),
                null,
                body,
                String.class
        );

        // 2. JSON 파싱
        JsonNode root = jsonUtil.getMapper().readTree(response.getBody());

        // 3. content 노드 추출 (첫 번째 choice 기준)
        JsonNode contentNode = root
                .path("id");

        // 4. 문자열로 반환
        return contentNode.asText();
    }

    File getToImage(String id) throws Exception {
        String base64Img = "";
        serviceProvider = ServiceProvider.fromString("stablehorde_toimage");
        String basePath = System.getProperty("user.dir") + "/src/main/resources/images";

        for (int i = 0; i < 15; i++) {
            ResponseEntity<Map> response = (ResponseEntity<Map>) httpUtils.callApi(
                    HttpMethod.GET,
                    serviceProvider.getBaseUrl()+id,
                    serviceProvider.getHeaders(),
                    null,
                    null,
                    Map.class
            );

            Map body = response.getBody();
            JsonNode root = jsonUtil.getMapper().convertValue(response.getBody(), JsonNode.class);
            if (root.path("done").asBoolean(false) && body.containsKey("generations") && !((java.util.List)body.get("generations")).isEmpty()) {
                Map gen = (Map)((java.util.List)body.get("generations")).get(0);
                base64Img = (String) gen.get("img"); // Base64 이미지
                break;
            }
            Thread.sleep(2000); // 2초 대기 후 다시 확인
        }

        if (base64Img.isEmpty()) {
            throw new Exception("Image generation failed or timed out.");
        }

        File dir = new File(basePath);
        if (!dir.exists()) {
            dir.mkdirs(); // 디렉터리 없으면 생성
        }

//        byte[] bytes = Base64.getDecoder().decode(base64Img);
        File file = new File(dir, "image1_" + UUID.randomUUID() + ".webp");
//        try (FileOutputStream fos = new FileOutputStream(file)) {
//            fos.write(bytes);
//        }
        try (InputStream in = new URL(base64Img).openStream()) {
            Files.copy(in, file.toPath());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }
}
