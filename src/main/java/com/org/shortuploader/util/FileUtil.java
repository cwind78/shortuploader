package com.org.shortuploader.util;

import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;

@Component
public class FileUtil {
    // 파일 바이트 → File 객체로 저장
    public File saveToFile(byte[] data, String path) {
        try (FileOutputStream fos = new FileOutputStream(path)) {
            fos.write(data);
            return new File(path);
        } catch (Exception e) {
            throw new RuntimeException("파일 저장 실패", e);
        }
    }

    // VO 객체 특정 필드에 파일 저장 경로/파일 자체를 주입
    public <T> T bindFileToVo(byte[] data, String path, T vo, String fieldName) {
        try {
            File file = saveToFile(data, path);

            var field = vo.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);

            if (field.getType().equals(File.class)) {
                field.set(vo, file);
            } else if (field.getType().equals(byte[].class)) {
                field.set(vo, Files.readAllBytes(file.toPath()));
            } else if (field.getType().equals(String.class)) {
                field.set(vo, file.getAbsolutePath());
            } else {
                throw new IllegalArgumentException("지원하지 않는 필드 타입: " + field.getType());
            }
            return vo;
        } catch (Exception e) {
            throw new RuntimeException("VO 필드 바인딩 실패", e);
        }
    }
}
