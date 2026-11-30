package com.yxldev.apidev.mapper;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import com.yxldev.apidev.model.SmsInputRecord;
import com.yxldev.apidev.model.api.input.SmsTemplateDto;
import com.yxldev.apidev.helper.ValidatorHelper;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static com.yxldev.apidev.util.AppConstants.EMPTY;
import static com.yxldev.apidev.util.AppConstants.Letters.HYPHEN;
import static com.yxldev.apidev.util.AppConstants.Letters.PLUS;
import static com.yxldev.apidev.util.AppConstants.NORTH_AMERICA_CODE;
import static com.yxldev.apidev.util.AppConstants.Regex.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class SmsMapper {

    private final JsonMapper objectMapper;
    private final ValidatorHelper validatorHelper;

    @SneakyThrows(JacksonException.class)
    @SuppressWarnings("unchecked")
    public Map<String,Object> readValue(final String value){
        return objectMapper.readValue(value, Map.class);
    }

    @SneakyThrows(JacksonException.class)
    public <T> T readValue(final String value, Class<T> type){
        return objectMapper.readValue(value, type);
    }

    @SneakyThrows(JacksonException.class)
    public String writeValueAsString(final Object value){
        return objectMapper.writeValueAsString(value);
    }

    public SmsInputRecord mapToSmsInputRecord(SmsTemplateDto decoratedRequest, String requestId, String maskedPhNumber){
        String correlationId = getCorrelationId(decoratedRequest, requestId);
        String passedPhNumber = decoratedRequest.getRecipientPhoneNumber();
        boolean isCanadianPhNumber = validatorHelper.isCanadianPhone(passedPhNumber);
        String toPhNumber = cleanPhoneNumber(passedPhNumber);

        log.debug("CorrelationId: {}, passed phoneNumber: {}, converted toPhoneNumber: {}, isCanadianPhNumber:{}",
                correlationId, passedPhNumber, toPhNumber, isCanadianPhNumber);
        // final var context = new Context();
        // context.setVariables(new HashMap<>(MapUtils.emptyIfNull(decoratedRequest.getAdditionalData())));
        String smsMessage = "Test message";

        if(StringUtils.isNotBlank(smsMessage) && smsMessage.length()>160)
            log.warn("SMS Message exceeds 160 chars! CorrectionId: {}", correlationId);

        Instant lastModifiedDate = Instant.ofEpochMilli(System.currentTimeMillis());

        return SmsInputRecord.builder()
                .correlationId(correlationId)
                .smsTemplateDto(decoratedRequest)
                .toPhoneNumber(toPhNumber)
                .otp(decoratedRequest.getOtp())
                .smsMessage(smsMessage)
                .maskedPhoneNumber(maskedPhNumber)
                .isCanadianPhone(isCanadianPhNumber)
                .lastModifiedDate(lastModifiedDate)
                .build();
    }

    private String getCorrelationId(SmsTemplateDto smsTemplateDto, String requestId){
        return (new StringBuilder())
                .append(smsTemplateDto.getMessageTemplateId())
                .append(HYPHEN)
                .append(requestId)
                .append(HYPHEN)
                .append(System.currentTimeMillis())
                .toString();
    }

    private String cleanPhoneNumber(String input){
        if(validatorHelper.isNorthAmericanPhoneNumber(input) && !input.startsWith("1") && !input.startsWith("+1"))
            input = NORTH_AMERICA_CODE + input;

        if(input.startsWith(PLUS))
            input = input.substring(1);

        input = input.replaceAll(ZEROS_FOLLOWING_PLUS, EMPTY);
        input = input.replaceAll(NON_DIGIT, EMPTY);
        return PLUS + input;
    }


}
