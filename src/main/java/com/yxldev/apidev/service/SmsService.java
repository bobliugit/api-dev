package com.yxldev.apidev.service;

import com.yxldev.apidev.helper.ServiceHelper;
import com.yxldev.apidev.mapper.SmsMapper;
import com.yxldev.apidev.model.RequestInfo;
import com.yxldev.apidev.model.SmsApiResponse;
import com.yxldev.apidev.model.SmsInputRecord;
import com.yxldev.apidev.model.api.input.SmsTemplateDto;
import com.yxldev.apidev.model.api.response.CiscoSmsResponse;
import com.yxldev.apidev.service.client.CiscoClient;
import com.yxldev.apidev.validator.SmsDataValidator;

import com.yxldev.apidev.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import org.springframework.stereotype.Service;

import static com.yxldev.apidev.util.AppConstants.QUEUED;
import static com.yxldev.apidev.util.AppConstants.SMS_SERVICE;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsService {

    // Dependencies injected via constructor
    // Dependency Injection - Spring boot
    private final SmsDataValidator smsDataValidator;
    private final SmsMapper smsMapper;
    private final ServiceHelper serviceHelper;
    private final CiscoClient  ciscoClient;

    
    public SmsApiResponse sendMessage(SmsTemplateDto inputRequest){
        SmsTemplateDto sanitizedInput = serviceHelper.sanitizeData(inputRequest);
        final String maskedPhNumber = StringUtil.maskPhoneNumber(sanitizedInput.getRecipientPhoneNumber());
        log.info("** Get SMS request for phone number: {}", maskedPhNumber);

        smsDataValidator.validate(sanitizedInput);
        // SmsTemplateDto decoratedInput = smsDataDecorator.apply(sanitizedInput);

        final RequestInfo requestInfo = serviceHelper.getRequestInfo();
        final String requestId = requestInfo.getRequestId();

        SmsInputRecord smsInputRecord = smsMapper.mapToSmsInputRecord(inputRequest, requestId, maskedPhNumber);
        log.debug(" SMS message to be delivered: {}", smsInputRecord.getSmsMessage());

        CompletableFuture.runAsync(() -> sendSmsToCanadianPhone(smsInputRecord, requestId));
        return SmsApiResponse.of(requestId, QUEUED, null);
    }


    private void sendSmsToCanadianPhone(SmsInputRecord smsInputRecord, String requestId) {

        CiscoSmsResponse smsResponse = ciscoClient.sendCiscoSmsMessage(smsInputRecord, SMS_SERVICE, requestId);
        serviceHelper.validateCiscoResponseCode(smsResponse);
    }

}
