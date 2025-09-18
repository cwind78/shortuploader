package com.org.shortuploader.ctrl.tools;

import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.FileContent;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.model.Video;
import com.google.api.services.youtube.model.VideoSnippet;
import com.google.api.services.youtube.model.VideoStatus;
import com.org.shortuploader.vo.GroqResponse;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.StringReader;
import java.util.Collections;

@Component
public class YoutubeUploadVideo implements UploadVideo {
    private static final String TOKENS_DIRECTORY_PATH = "tokens";
    private static final GsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    @Override
    public String uploadVideo(GroqResponse groqResponse) throws Exception {
        YouTube youtubeService = getService();
        Video videoObjectDefiningMetadata = new Video();
        VideoStatus status = new VideoStatus();
        status.setPrivacyStatus("private"); // 공개/비공개/미리보기 가능
        videoObjectDefiningMetadata.setStatus(status);

        VideoSnippet snippet = new VideoSnippet();
        snippet.setTitle(groqResponse.getTitle());
        snippet.setDescription(groqResponse.getDescription());
        snippet.setTags(Collections.singletonList("shorts"));
        snippet.setCategoryId("22"); // People & Blogs
        videoObjectDefiningMetadata.setSnippet(snippet);

        // 업로드
        File mediaFile = groqResponse.getVideo();
        FileContent mediaContent = new FileContent("video/*", mediaFile);

        YouTube.Videos.Insert videoInsert = youtubeService.videos()
                .insert("snippet,status", videoObjectDefiningMetadata, mediaContent);

        Video returnedVideo = videoInsert.execute();
        return returnedVideo.getId();
    }

    private static YouTube getService() throws Exception {
        String json = System.getenv("GOOGLE_CLIENT_SECRET_JSON");
        if (json == null) {
//            System.out.println("환경변수가 설정되지 않았습니다.");
        } else {
//            System.out.println("환경변수 길이: " + json.length());
//            System.out.println("시작 부분: " + json.substring(0, Math.min(20, json.length())));
        }
        var httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(
                JSON_FACTORY, new StringReader(json)
        );

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                httpTransport,
                JSON_FACTORY,
                clientSecrets,
                Collections.singleton("https://www.googleapis.com/auth/youtube.upload")
        ).setDataStoreFactory(new FileDataStoreFactory(new File(TOKENS_DIRECTORY_PATH)))
                .setAccessType("offline")
                .build();

        LocalServerReceiver receiver = new LocalServerReceiver.Builder()
                .setHost("localhost")
                .setPort(8989)
                .setCallbackPath("/Callback") // redirect_uri를 "/"로 설정
                .build();

        var credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");

        return new YouTube.Builder(httpTransport, JSON_FACTORY, credential)
                .setApplicationName("YouTube Shorts Uploader")
                .build();
    }
}
