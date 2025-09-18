package com.org.shortuploader.ctrl.tools;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
public class MediaProxyController {
    /**
     * 파일 다운로드 메서드
     * @param type image, video, speech
     * @param filename 파일 이름 (확장자 제외)
     */
    @GetMapping("/proxy/{type}/{filename}")
    public ResponseEntity<Resource> getMedia(
            @PathVariable String type,
            @PathVariable String filename) {

        // 폴더 및 확장자 결정
        String folder;
        MediaType mediaType;
        String ext;

        switch (type.toLowerCase()) {
            case "image":
                folder = "images";
//                ext = ".webp";
                mediaType = MediaType.valueOf("image/webp");
                break;
            case "video":
                folder = "videoes";
//                ext = ".mp4";
                mediaType = MediaType.valueOf("video/mp4");
                break;
            case "speech":
                folder = "speech";
//                ext = ".mp3";
                mediaType = MediaType.valueOf("audio/mpeg");
                break;
            default:
                return ResponseEntity.badRequest().build();
        }

        File file = new File(System.getProperty("user.dir") + "/src/main/resources/" + folder + "/" + filename); // + ext);
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }
}
