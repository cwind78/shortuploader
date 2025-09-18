package com.org.shortuploader.ctrl.tools;

import com.fasterxml.jackson.core.type.TypeReference;
import com.org.shortuploader.vo.GroqResponse;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@AllArgsConstructor
public class ShortUploader {
    final GroqLLMCtrl groqLLMCtrl;
    final ElevenlabsSpeechCtrl elevenlabsSpeechCtrl;
    final StablehordeImageCtrl stablehordeImageCtrl;
    final Json2VideoCtrl json2VideoCtrl;
    final AirtableClient airtableClient;
    final YoutubeUploadVideo youtubeUploadVideo;
    final DropBoxUpload dropBoxUpload;

    @GetMapping("/shortuploader")
    public void shortuploader() throws Exception {

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath:/prompts/*.pmpt");

        for (Resource res : resources) {
            String content = new BufferedReader(new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8))
                    .lines()
                    .reduce("", (a, b) -> a + "\n" + b);

            //List<GroqResponse> groqResponse = groqLLMCtrl.jsonUtil.getMapper().readValue(groqLLMCtrl.getResponse(getGroqPrompt()), new TypeReference<List<GroqResponse>>() {}); //groq에서 이슈 5가지 받아 groqResponse에 담음(title, description, prompt1~5)
            List<GroqResponse> groqResponse = groqLLMCtrl.jsonUtil.getMapper().readValue(groqLLMCtrl.getResponse(content), new TypeReference<List<GroqResponse>>() {}); //groq에서 이슈 5가지 받아 groqResponse에 담음(title, description, prompt1~5)
            List<GroqResponse> updatedList = groqResponse.stream()
                    .peek(groq -> {
                        try {
                            groq.setSpeech(elevenlabsSpeechCtrl.getResponse(groq.getDescription()));
                            groq.setImage1(stablehordeImageCtrl.getResponse(groq.getPrompt1()));
                            groq.setImage2(stablehordeImageCtrl.getResponse(groq.getPrompt2()));
                            //groq.setImage3(stablehordeImageCtrl.getResponse(groq.getPrompt3()));
                            groq.setFileDownloadUrls(dropBoxUpload.getResponse(groq));
                            groq.setVideo(json2VideoCtrl.getResponse(groq));

                            airtableClient.createRecord(groq);
                            youtubeUploadVideo.uploadVideo(groq);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    })
                    .collect(Collectors.toList()); //elevenlabs에서 음성 받아 groqResponse에 담음
            //이미지 프람프트로 이미지 만듬
        }



    }

    public String getGroqPrompt() {
        return "오늘자 네이버 뉴스등에서 정치, 사회, 경제, 국제 이슈 중 탑 1개 뽑아서 제목과 설명을 주되 200자로 요약하고 요악한 내용을 5단락으로 표현할 수 있는 이미지 생성용 프람프트 5개줘. 설명의 서두는 이어질 내용의 궁금증을 유발해야 하고 결론은 긍정적이되 팩트를 기반으로 하고 아직 진행중인 이슈이면 가능한 해법을 들면서 맺어줘. 따옴표, 쌍따옴표, 특수문자, 한문이 들어가면 안되고 한글만 줘야해. 응답은 다음 json형식으로 해줘" +
                "[{title: '제목', description: '설명', prompt1: '이미지 생성용 프람프트', prompt2: '이미지 생성용 프람프트', prompt3: '이미지 생성용 프람프트', prompt4: '이미지 생성용 프람프트', prompt5: '이미지 생성용 프람프트'},...]";
    }

    @GetMapping("/shortuploader/test")
    public void testShortuploader() throws Exception {
        GroqResponse groqResponse = new GroqResponse();
        groqResponse.setTitle("테스트 제목");
        groqResponse.setDescription("테스트 설명");
        groqResponse.setPrompt1("테스트 프람프트1");
        groqResponse.setPrompt2("테스트 프람프트2");
        groqResponse.setImage1(new File(System.getProperty("user.dir") + "/src/main/resources/images/image1_cb3d361f-e2ef-444c-87ef-c0af40833f3f.webp"));
        groqResponse.setImage2(new File(System.getProperty("user.dir") + "/src/main/resources/images/image1_e049f32d-e788-4a26-9e4f-98a574defe85.webp"));
        groqResponse.setSpeech(new File(System.getProperty("user.dir") + "/src/main/resources/speech/output_0b9a2286-ffc2-49bc-8a65-67b62cfc0bbf.mp3"));
        groqResponse.setVideo(new File(System.getProperty("user.dir") + "/src/main/resources/videoes/output_24f2904e-08da-4135-9c6f-4a7001e887c6.mp4"));
//        groqResponse.setVideo(json2VideoCtrl.getResponse(groqResponse)); //json2video에서 영상 만들어 groqResponse에 담음
//        airtableClient.createRecord(groqResponse); //airtable에 레코드 생성
//        youtubeUploadVideo.uploadVideo(groqResponse); //유튜브에 영상 업로드
        groqResponse.setFileDownloadUrls(dropBoxUpload.getResponse(groqResponse)); //드랍박스에 이미지, 스피치 업로드 후 링크 받아옴
        groqResponse.getFileDownloadUrls().stream().forEach(System.out::println);
    }
}
