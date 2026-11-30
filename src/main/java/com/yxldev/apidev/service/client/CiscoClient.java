package com.yxldev.apidev.service.client;

import com.yxldev.apidev.config.properties.ApiClientProperties;
import com.yxldev.apidev.config.properties.RetryStrategy;
import com.yxldev.apidev.helper.ServiceHelper;
import com.yxldev.apidev.mapper.CiscoSmsMapper;
import com.yxldev.apidev.mapper.SmsMapper;
import com.yxldev.apidev.model.SmsInputRecord;
import com.yxldev.apidev.model.api.output.CiscoSmsRequest;
import com.yxldev.apidev.model.api.response.CiscoSmsResponse;
import com.yxldev.apidev.model.token.AccessTokenInfo;
import com.yxldev.apidev.service.auth.ApiAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.function.Tuple2;

import static com.yxldev.apidev.util.AppConstants.Authorization.JWT_TOKEN_KEY;
import static com.yxldev.apidev.util.AppConstants.Authorization.PING_FED_TOKEN_KEY;

@Slf4j
@Component
@RequiredArgsConstructor
public class CiscoClient {

    private final CiscoSmsMapper ciscoSmsMapper;
    private final ApiAuthService authService;
    private final WebClient gatewayWebClient;
    private final ServiceHelper serviceHelper;
    private final ApiClientProperties apiClientProperties;
    private final SmsMapper smsMapper;

    public CiscoSmsResponse sendCiscoSmsMessage(SmsInputRecord input, String serviceType, String requestId){

        CiscoSmsRequest ciscoSmsRequest = ciscoSmsMapper.map(input);

        final String ciscoUriPath = apiClientProperties.getCisco().getSmsService().getPath();
        final String maskedPhNumber = input.getMaskedPhoneNumber();

        AccessTokenInfo pingFedTokenInfo = authService.getToken(PING_FED_TOKEN_KEY);
        AccessTokenInfo jwtTokenInfo = authService.getToken(JWT_TOKEN_KEY, serviceType);

        final String description = "send Cisco SMS Message";
        final RetryStrategy retryStrategy = apiClientProperties.getRetry();


        return gatewayWebClient.mutate().build()
                .post()
                .uri(ciscoUriPath)
                .headers(serviceHelper.httpHeadersConsumer(pingFedTokenInfo, jwtTokenInfo))
                .bodyValue(ciscoSmsRequest)
                .retrieve()
                .bodyToMono(CiscoSmsResponse.class)
                .elapsed()
                .doOnNext(tuple -> serviceHelper.logEsapsedTime(description, tuple.getT1()))
                .map(Tuple2::getT2)
                .retryWhen(serviceHelper.retrySpec(retryStrategy, description))
                .doOnSuccess(response -> log.info("** PhoneNumber: {}. RequestId: {}. Cisco response: {}",
                        maskedPhNumber, requestId, smsMapper.writeValueAsString(response)))
                .block();
    }

}
