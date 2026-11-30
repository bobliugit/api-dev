package com.yxldev.apidev.model.api.input;

import static com.yxldev.apidev.util.AppConstants.Regex.CREDENTIAL_SERVICE_TYPE_REX;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class AuthRequestDto {

        @NotBlank
        @Size(max=15, message = "serviceType [$...] must not exceed 15 characters")
        @Pattern(regexp = CREDENTIAL_SERVICE_TYPE_REX, message = "Invalid serviceType [$...]")
        @Schema(description = "serviceType", requiredMode=Schema.RequiredMode.REQUIRED)
    private String serviceType;
    
}