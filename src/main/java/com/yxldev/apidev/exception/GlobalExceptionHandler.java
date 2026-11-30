package com.yxldev.apidev.exception;

import com.yxldev.apidev.helper.ApiExceptionHelper;
import com.yxldev.apidev.model.SmsApiResponse;
import com.yxldev.apidev.helper.ServiceHelper;
import com.yxldev.apidev.util.StringUtil;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.List;
import java.util.Optional;

import static com.yxldev.apidev.util.AppConstants.Letters.SEMI_COLON;
import static org.springframework.http.HttpStatus.*;
import static com.yxldev.apidev.util.AppConstants.ERROR;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final ServiceHelper serviceHelper;

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<SmsApiResponse> handleConstraintViolationError(ConstraintViolationException e){
        final SmsApiResponse body = buildBody(ERROR, e);
        return ResponseEntity.status(BAD_REQUEST).body(body);
    }

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<SmsApiResponse> handleInvalidInputException(InvalidInputException e){
        final SmsApiResponse body = buildBody(ERROR, e);
        return ResponseEntity.status(BAD_REQUEST).body(body);
    }

    @ExceptionHandler(HttpStatusAwareException.class)
    public ResponseEntity<SmsApiResponse> handleHttpStatusAwareException(HttpStatusAwareException e){
        final SmsApiResponse body = buildBody(ERROR, e);
        return ResponseEntity.status(e.getHttpStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<SmsApiResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException e){
        final List<String> inputErrors = e.getBindingResult().getFieldErrors().stream()
                .map(x -> "Error at [" + x.getField() + "]: " + x.getDefaultMessage())
                .toList();
        final String requestId = serviceHelper.getRequestId();
        final String errResponse = String.join(SEMI_COLON, inputErrors);
        log.error("Invalid input exception: requestId:[{}], errorMessage:[{}]", requestId, errResponse);
        return ResponseEntity.status(BAD_REQUEST).body(SmsApiResponse.ofError(requestId, ERROR, errResponse));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<SmsApiResponse> handleMissingRequestHeader(MissingRequestHeaderException e){
        final String inputError = "Exception at [" + e.getHeaderName() + "]: " + e.getLocalizedMessage();
        final String requestId = serviceHelper.getRequestId();
        log.error("MissingRequestHeader exception requestId:[{}], errorMessage:[{}]", requestId, inputError);
        return ResponseEntity.status(BAD_REQUEST).body(SmsApiResponse.ofError(requestId, ERROR, inputError));
    }

    @ExceptionHandler(SmsServiceException.class)
    public ResponseEntity<SmsApiResponse> handleSmsServiceException(SmsServiceException e){
        final SmsApiResponse body = buildBody(ERROR, e);
        final HttpStatus httpStatus = ApiExceptionHelper.getHttpStatus(e).orElse(INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(httpStatus).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<SmsApiResponse> handleException(Exception e){
        final SmsApiResponse body = buildBody(ERROR, e);
        final HttpStatus httpStatus = ApiExceptionHelper.getHttpStatus(e).orElse(BAD_REQUEST);
        return ResponseEntity.status(httpStatus).body(body);
    }

    @ExceptionHandler(UndeclaredThrowableException.class)
    public ResponseEntity<SmsApiResponse> handleUndeclaredThrowable(UndeclaredThrowableException e){
        final SmsApiResponse body = buildBodyUundeclaredError(ERROR, e);
        final HttpStatus httpStatus = ApiExceptionHelper.getHttpStatus(e).orElse(BAD_REQUEST);
        return ResponseEntity.status(httpStatus).body(body);
    }

    private SmsApiResponse buildBodyUundeclaredError(String status, Throwable e){
        final String errorMessage = Optional.ofNullable(e.getMessage())
                .orElse(Optional.ofNullable(ExceptionUtils.getRootCauseMessage(e))
                        .orElse(ExceptionUtils.getMessage(e)));
        final String simpleMessage = StringUtil.simplifyUndeclaredErrorMessage(errorMessage);
        return buildBody(simpleMessage, status, e);
    }

    private SmsApiResponse buildBody(String status, final Throwable e){
        final String errorMessage = Optional.ofNullable(e.getMessage()).orElse(ExceptionUtils.getMessage(e));
        final String simpleMessage = StringUtil.removeBefore(StringUtil.removeAfter(errorMessage, "nested exception"), "Exception at [");
        return buildBody(simpleMessage, status ,e);
    }

    private SmsApiResponse buildBody(final String errorMessage, String status, final Throwable e){
        String response = StringUtil.toErrorMapStr(StringUtil.removeJsonUrlMessage(errorMessage));

        if(serviceHelper.isNotProduction()){
            log.debug(ExceptionUtils.getStackTrace(e));
        }

        String requestId = serviceHelper.getRequestId();
        log.error("Error of requestId: [{}], errMsg: [{}], root cause: [{}]", requestId, errorMessage,
                ExceptionUtils.getRootCauseMessage(e));
        return SmsApiResponse.ofError(requestId, status, response);
    }
}
