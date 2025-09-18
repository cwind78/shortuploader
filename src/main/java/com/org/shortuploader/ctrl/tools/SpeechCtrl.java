package com.org.shortuploader.ctrl.tools;

import java.io.File;

public interface SpeechCtrl {
    File getResponse(String prompt) throws Exception;
}
