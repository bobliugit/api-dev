package com.yxldev.apidev.helper;

import com.yxldev.apidev.config.properties.RetryStrategy;
import com.yxldev.apidev.exception.HttpStatusAwareException;
import com.yxldev.apidev.mapper.SmsMapper;
import com.yxldev.apidev.model.RequestInfo;
import com.yxldev.apidev.model.api.response.CiscoSmsResponse;
import com.yxldev.apidev.model.token.AccessTokenInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringEscapeUtils;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.apache.commons.lang3.ObjectUtils;
import reactor.util.retry.Retry;
import reactor.util.retry.RetryBackoffSpec;

import java.util.Optional;
import java.util.function.Consumer;

import static com.yxldev.apidev.util.AppConstants.*;
import static com.yxldev.apidev.util.AppConstants.HttpHeaderVars.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class ServiceHelper {

    private final SmsMapper smsMapper;
    private final Environment environment;

    @SuppressWarnings("unchecked")
    public <T> T sanitizeData(T t){
        String sanitizedData = Jsoup.clean(StringEscapeUtils.escapeHtml4(smsMapper.writeValueAsString(t)), Safelist.basic());
        return (T) smsMapper.readValue(sanitizedData, t.getClass());
    }

    public Consumer<HttpHeaders> httpHeadersConsumer(final AccessTokenInfo pingFedToken, final AccessTokenInfo apiTokenInfo){
        return headers -> {
            headers.setBearerAuth(pingFedToken.getAccessToken());
            Optional.ofNullable(apiTokenInfo).ifPresent(token -> headers.set(AUTH_TOKEN, token.getAccessToken()));
        };
    }

    public Consumer<HttpHeaders> httpHeaders(final AccessTokenInfo pingFedToken, final String profileKey){
        return headers -> {
            headers.setBearerAuth(pingFedToken.getAccessToken());
            headers.set(PROFILE_KEY, profileKey);
        };
    }

    public String getRequestId(){
        RequestInfo requestInfo = getRequestInfo();
        return requestInfo != null ? requestInfo.getRequestId() : null;
    }

    public String getRequestAppCode(){
        RequestInfo requestInfo = getRequestInfo();
        return requestInfo != null ? requestInfo.getAppCode() : null;
    }

    public RequestInfo getRequestInfo(){
        RequestInfo requestInfo = null;
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();

        if(requestAttributes!=null)
            requestInfo = (RequestInfo) requestAttributes.getAttribute(REQUEST_INFO, RequestAttributes.SCOPE_REQUEST);

        return getRequestInfo(requestInfo);
    }

    private RequestInfo getRequestInfo(RequestInfo requestInfo){
        String requestId = EMPTY;
        String appCode = EMPTY;
        if(requestInfo!=null){
            requestId = requestInfo.getRequestId();
            appCode = requestInfo.getAppCode();
        }
        return RequestInfo.builder()
                .requestId(requestId)
                .appCode(appCode)
                .build();
    }


    public boolean isNotProduction(){
        return !environment.acceptsProfiles(Profiles.of(PRODUCTION));
    }

    public RetryBackoffSpec retrySpec(RetryStrategy retry, String description){
        return Retry.backoff(retry.getMaxAttempt(), retry.getMinInterval())
                .jitter(retry.getJitterFactor())
                .doAfterRetry(signal -> logRetryCount(description, signal, retry))
                .filter(ApiExceptionHelper::isRetryable)
                .onRetryExhaustedThrow(((retryBackoffSpec, retrySignal)
                        -> retrySignal.failure()));
    }

    public void logRetryCount(String description, Retry.RetrySignal signal, RetryStrategy retry){
        log.debug("** {} - Retry Count: {}/{}", description, signal.totalRetries() + 1, retry.getMaxAttempt());
    }

    public void validateCiscoResponseCode(CiscoSmsResponse response){
        if(ObjectUtils.isEmpty(response.getResponse()))
            throw new HttpStatusAwareException(HttpStatus.INTERNAL_SERVER_ERROR, "Cisco Otp Response is null.");

        CiscoSmsResponse sanitizedResp = sanitizeData(response);
        String code = String.valueOf(sanitizedResp.getResponse().get(0).get("code"));
        if(!code.equals("1002")) {
            HttpStatus httpStatus = (code.equals("7000") || code.equals("7027")) ?
                    HttpStatus.BAD_REQUEST : HttpStatus.INTERNAL_SERVER_ERROR;
            throw new HttpStatusAwareException(httpStatus, smsMapper.writeValueAsString(sanitizedResp));
        }
    }

    public void logEsapsedTime(String decription, Long milliseconds){
        log.debug("** {} Elapsed Time: {}ms", decription, milliseconds);
    }
}
