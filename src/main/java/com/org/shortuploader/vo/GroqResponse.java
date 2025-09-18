package com.org.shortuploader.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.File;
import java.util.List;

@Getter
@Setter
@ToString
public class GroqResponse {
    private String title;
    private String description;
    private String prompt1;
    private File image1;
    private String prompt5;
    private File image5;
    private String prompt2;
    private File image2;
    private String prompt3;
    private File image3;
    private String prompt4;
    private File image4;
    private File video;
    private File speech;
    private boolean shortUploadYn;
    private List<String> fileDownloadUrls;
}
