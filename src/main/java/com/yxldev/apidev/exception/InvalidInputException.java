package com.yxldev.apidev.exception;

public class InvalidInputException extends SmsServiceException{

    public InvalidInputException(String message){
        super(message);
    }

    public InvalidInputException(String message, Throwable cause){
        super(message, cause);
    }
}
