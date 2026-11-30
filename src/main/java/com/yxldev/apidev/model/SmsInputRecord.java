package com.yxldev.apidev.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

import com.yxldev.apidev.model.api.input.SmsTemplateDto;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class SmsInputRecord {

    private String correlationId;

    private SmsTemplateDto smsTemplateDto;
    private String toPhoneNumber;
    private String smsMessage;
    private String otp;
    private String maskedPhoneNumber;
    private boolean isCanadianPhone;

    private Instant lastModifiedDate;
}