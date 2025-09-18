package com.org.shortuploader.ctrl.tools;

import com.dropbox.core.DbxRequestConfig;
import com.dropbox.core.v2.DbxClientV2;
import com.dropbox.core.v2.files.FileMetadata;
import com.dropbox.core.v2.files.WriteMode;
import com.dropbox.core.v2.sharing.SharedLinkMetadata;
import com.org.shortuploader.enums.ServiceProvider;
import com.org.shortuploader.util.HttpUtils;
import com.org.shortuploader.util.JsonUtil;
import com.org.shortuploader.vo.GroqResponse;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class DropBoxUpload implements StorageUpload {
    ServiceProvider serviceProvider;
    HttpUtils httpUtils;
    JsonUtil jsonUtil;
    public DropBoxUpload(HttpUtils httpUtils, JsonUtil jsonUtil) {
        this.httpUtils = httpUtils;
        this.jsonUtil = jsonUtil;
    }

    @Override
    public List<String> getResponse(GroqResponse groqResponse) throws Exception {
        serviceProvider = ServiceProvider.fromString("dropBox");
        // Dropbox 클라이언트 초기화
        DbxRequestConfig config = DbxRequestConfig.newBuilder("shortupload/1.0").build();
        DbxClientV2 client = new DbxClientV2(config, serviceProvider.getHeaders().get("Authorization"));

        // 업로드할 파일
        List<File> files = Stream.of(groqResponse.getImage1(), groqResponse.getImage2(), groqResponse.getImage3(), groqResponse.getImage4(), groqResponse.getImage5(), groqResponse.getSpeech())
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        List<String> uploadedFileUrl = files.stream()
                .map(file -> {
                    String dropboxPath = "/shortupload/" + file.getName(); // Dropbox 내부 경로

                    try (InputStream in = new FileInputStream(groqResponse.getImage1())) {
                        FileMetadata metadata = client.files().uploadBuilder(dropboxPath)
                                .withMode(WriteMode.OVERWRITE) // 덮어쓰기 허용
                                .uploadAndFinish(in);

                        //System.out.println("Uploaded: " + metadata.getPathLower());


                        // 공유 링크 생성
                        SharedLinkMetadata linkMetadata = client.sharing().createSharedLinkWithSettings(dropboxPath);
                        String url = linkMetadata.getUrl();

                        // 링크를 직접 다운로드 가능하게 수정 (dl=1)
                        String directDownloadUrl = url.replace("dl=0", "dl=1");

                        return directDownloadUrl;
                    } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                    }
                })
                .collect(Collectors.toList());

        return uploadedFileUrl;
    }

}
