package com.yxldev.apidev.validator;

import java.util.HashMap;

import org.springframework.stereotype.Component;

import com.yxldev.apidev.model.MessageTemplate;
import com.yxldev.apidev.model.api.input.SmsTemplateDto;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SmsDataValidator {

    private final ValidatorUtil validatorUtil;

    public void validate(SmsTemplateDto input){

        validatorUtil.validatePhoneNumber(input.getRecipientPhoneNumber(), input.getCountryCode());

        // MessageTemplate messageTemplate = cacheService.getMessageTemplate(input.getMessageTemplateId());
        MessageTemplate messageTemplate = createMessageTemplateForTesting(input.getMessageTemplateId());
        validatorUtil.validateCustomData(messageTemplate.getValidationRules(), 
                    (input.getAdditionalData() != null ? input.getAdditionalData() : new HashMap<>()));

    }

    private MessageTemplate createMessageTemplateForTesting(String messageTemplateId){
        // This is a placeholder for testing purposes. In a real application, you would retrieve the message template from a database or cache.
        return  MessageTemplate.builder()
        .templateId(messageTemplateId)
        .content("Sample validation rules")
        .build();
    }
}
