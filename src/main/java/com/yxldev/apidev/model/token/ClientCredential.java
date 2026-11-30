package com.yxldev.apidev.model.token;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder(toBuilder = true)
public record ClientCredential(@NotBlank String clientId, @NotBlank String clientSecret) {
}
