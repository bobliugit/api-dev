package com.yxldev.apidev.config.properties;


import com.yxldev.apidev.model.token.ClientCredential;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

@Validated
@AllArgsConstructor
@Getter
public class JwtProperties {

    @NotBlank
    private final String algorithm;

    @NotBlank
    private final String type;

    @NotEmpty
    private final Map<String, ClientCredential> credentialMap;

    @NotBlank
    private final Integer duration;
}
