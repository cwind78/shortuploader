package com.org.shortuploader.ctrl.tools;

import com.org.shortuploader.vo.GroqResponse;

import java.util.List;


public interface StorageUpload {
    List<String> getResponse(GroqResponse groqResponse) throws Exception;
}
