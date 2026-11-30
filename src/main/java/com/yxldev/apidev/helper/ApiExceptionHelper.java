package com.yxldev.apidev.helper;

import com.yxldev.apidev.exception.HttpStatusAwareException;
import com.yxldev.apidev.util.StringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.FileNotFoundException;
import java.util.Optional;

import static com.yxldev.apidev.util.AppConstants.Regex.SERVER_RESPONSE_HTTP_STATUS;
import static org.apache.commons.lang3.StringUtils.stripToEmpty;

@NoArgsConstructor(access= AccessLevel.PRIVATE)
public class ApiExceptionHelper {

    public static Optional<HttpStatus> getHttpStatus(Throwable e){
        if(e instanceof HttpStatusAwareException)
            return Optional.of(((HttpStatusAwareException) e).getHttpStatus());

        if(e instanceof WebClientResponseException)
            return Optional.of(HttpStatus.valueOf(((WebClientResponseException) e).getStatusCode().value()));

        return StringUtil.extract(ExceptionUtils.getRootCauseMessage(e), SERVER_RESPONSE_HTTP_STATUS)
                .map(httpStatusCode -> HttpStatus.valueOf(Integer.parseInt(httpStatusCode)));
    }

    public static boolean isRetryable(Throwable e){
        return getHttpStatus(e)
                .map(ApiExceptionHelper::isRetryable)
                .orElse(false);
    }

    public static boolean isRetryable(HttpStatus statusCode){
        return statusCode.is5xxServerError();
    }

    public static boolean isUrlNotFound(Throwable e){
        final Throwable rootCause = ExceptionUtils.getRootCause(e);
        return rootCause instanceof FileNotFoundException
                && StringUtils.upperCase(stripToEmpty(rootCause.getMessage())).startsWith("HTTP");
    }
}
