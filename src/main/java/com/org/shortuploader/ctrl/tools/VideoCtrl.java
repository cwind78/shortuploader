package com.org.shortuploader.ctrl.tools;

import com.org.shortuploader.vo.GroqResponse;

import java.io.File;

public interface VideoCtrl {
    File getResponse(GroqResponse groqResponse) throws Exception;
}
