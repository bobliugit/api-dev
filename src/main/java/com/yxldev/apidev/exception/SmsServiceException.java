package com.yxldev.apidev.exception;

public class SmsServiceException extends RuntimeException{

    public SmsServiceException(String message){
        this(message, null);
    }

    public SmsServiceException(String message, Throwable cause){
        super(message, cause);
    }
}
