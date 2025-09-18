package com.org.shortuploader.ctrl.tools;

import com.fasterxml.jackson.core.JsonProcessingException;

public interface LLMCtrl<T> {
    T getResponse(String prompt) throws Exception;
}
