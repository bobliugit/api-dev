package com.yxldev.apidev.mapper;

import com.yxldev.apidev.config.properties.ApiClientProperties;
import com.yxldev.apidev.exception.InvalidInputException;
import com.yxldev.apidev.model.SmsInputRecord;
import com.yxldev.apidev.model.api.output.CiscoSmsRequest;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

import static com.yxldev.apidev.util.AppConstants.Letters.EUR_SYMBOL;

@Component
@RequiredArgsConstructor
public class CiscoSmsMapper {

    private final ApiClientProperties apiClientProperties;

    public CiscoSmsRequest map(SmsInputRecord input){
        if(ObjectUtils.isEmpty(input))
            throw new InvalidInputException("Input request is empty.");

        return CiscoSmsRequest.builder()
                .channel("sms")
                .from(apiClientProperties.getCisco().getSmsService().getFromNumber())
                .to(List.of(smsTo(input)))
                .content(smsContent(input))
                .build();
    }

    private CiscoSmsRequest.SmsTo smsTo(SmsInputRecord input){
        return CiscoSmsRequest.SmsTo.builder()
                .msisdn(Set.of(input.getToPhoneNumber()))
                .correlationId(input.getCorrelationId())
                .build();
    }

    private CiscoSmsRequest.SmsContent smsContent(SmsInputRecord input){
        String txtType = input.getSmsMessage().contains(EUR_SYMBOL) ? "unicode" : "text";

        return CiscoSmsRequest.SmsContent.builder()
                .type(txtType)
                .text(input.getSmsMessage())
                .build();
    }
}
