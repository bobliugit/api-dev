package com.yxldev.apidev.model.api.input;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static com.yxldev.apidev.util.AppConstants.Regex.*;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class SmsTemplateDto {

    @Size(max=256, message = "recipientIdentifier [$...] must not exceed 256 characters")
    @Pattern(regexp = BLANKABLE_ALUNM_HYPHEN_UNDERSCORE_PLUS, message = "Invalid recipientIdentifier [$...]")
    @Schema(description = "Recipient Identifier", requiredMode=Schema.RequiredMode.REQUIRED)
    private String recipientIdentifier;

    @NotBlank(message="The recipientPhoneNumber must not be blank")
    @Size(max=23, message = "recipientPhoneNumber [$...] must not exceed 23 characters")
    @Pattern(regexp = BLANKABLE_ALUNM_HYPHEN_UNDERSCORE_PLUS, message = "Invalid recipientPhoneNumber [$...]")
    @Schema(description = "Recipient Phone Number", requiredMode=Schema.RequiredMode.REQUIRED)
    private String recipientPhoneNumber;

    @NotBlank(message="The messagetemplateId must not be blank")
    @Size(max=40, message = "messageTemplateId [$...] must not exceed 40 characters")
    @Pattern(regexp = BLANKABLE_ALUNM_HYPHEN_UNDERSCORE, message = "Invalid messageTemplateId [$...]")
    @Schema(description = "messageTemplateId", requiredMode=Schema.RequiredMode.REQUIRED)
    private String messageTemplateId;

    @NotBlank
    @Size(max=12, message = "otp [$...] must not exceed 12 characters")
    @Pattern(regexp = BLANKABLE_ALUNM_HYPHEN_UNDERSCORE, message = "Invalid messageTemplateId [$...]")
    @Schema(description = "messageTemplateId", requiredMode=Schema.RequiredMode.REQUIRED)
    private String otp;

    @Pattern(regexp = BLANKABLE_COUNTRY_CODE, message = "Invalid messageTemplateId [$...]")
    private String countryCode;
    
    @Pattern(regexp = BLANKABLE_UTC_TIME_PATTERN, message = "Invalid messageTemplateId [$...]")
    private String otpExpireTimeUTC;

    @JsonProperty("additonalData")
    @Schema(description = "Teh personalization information for the recipient", type = "object")
    private Map<String,String> additionalData;

}
